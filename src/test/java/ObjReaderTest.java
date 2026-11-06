import cgvsu.math.Vector3f;
import cgvsu.model.Model;
import cgvsu.model.Polygon;
import cgvsu.objreader.ObjReader;
import cgvsu.objreader.ObjReaderException;
import cgvsu.utils.ModelPrinter;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;

class ObjReaderTest {

    @Test
    public void testTryParseInVectorCorrectParse() { // Vector vec, ArrayList<String> wordsInLine, int vecDim, int lineInd, String errName
        final Vector3f v3 = new Vector3f();
        final ArrayList<String> wordsInLineWithoutToken = new ArrayList<>(Arrays.asList("1.01", "1.02", "1.03"));
        final int vecDim = 3;
        final int lineInd = 6;
        final String errName = "vertex";

        final Vector3f v3_actual = new Vector3f(Float.parseFloat("1.01"),
                                                Float.parseFloat("1.02"),
                                                Float.parseFloat("1.03"));

        ObjReader.tryToParseInVector(v3, wordsInLineWithoutToken, vecDim, lineInd, errName);

        Assertions.assertTrue(v3.equals(v3_actual), "Векторы к сожалению н равны (((");
    }

    @Test
    public void testTryParseInVectorThrowsFloatParseEx() {
        final Vector3f v3 = new Vector3f();
        final ArrayList<String> wordsInLineWithoutToken = new ArrayList<>(Arrays.asList("1.01", "ahmat", "sila"));
        final int vecDim = 3;
        final int lineInd = 6;
        final String errName = "texture";

        ObjReaderException ex = Assertions.assertThrows(ObjReaderException.class,
                () -> ObjReader.tryToParseInVector(v3, wordsInLineWithoutToken, vecDim, lineInd, errName));
        Assertions.assertEquals("Error parsing OBJ file on line: 6. Failed to parse float value.", ex.getMessage());
    }

    @Test
    public void testTryParseInVectorThrowsTooManyArgsEx() {
        final Vector3f v3 = new Vector3f();
        final ArrayList<String> wordsInLineWithoutToken = new ArrayList<>(Arrays.asList("1.01", "1.02", "1.03", "22"));
        final int vecDim = 3;
        final int lineInd = 6;
        final String errName = "texture";

        ObjReaderException ex = Assertions.assertThrows(ObjReaderException.class,
                () -> ObjReader.tryToParseInVector(v3, wordsInLineWithoutToken, vecDim, lineInd, errName));
        Assertions.assertEquals("Error parsing OBJ file on line: 6. Too many texture arguments.", ex.getMessage());
    }

    @Test
    public void testTryParseInVectorThrowsTooFewArgsEx() {
        final Vector3f v3 = new Vector3f();
        final ArrayList<String> wordsInLineWithoutToken = new ArrayList<>(Arrays.asList("1.01", "1.02"));
        final int vecDim = 3;
        final int lineInd = 6;
        final String errName = "texture";

        ObjReaderException ex = Assertions.assertThrows(ObjReaderException.class,
                () -> ObjReader.tryToParseInVector(v3, wordsInLineWithoutToken, vecDim, lineInd, errName));
        Assertions.assertEquals("Error parsing OBJ file on line: 6. Too few texture arguments.", ex.getMessage());
    }

    @Test
    public void testCheckIndicesInListAndThrow() { //ArrayList<Integer> list, int amount, String errorName, int lineInd
        final ArrayList<Integer> indices = new ArrayList<>(Arrays.asList(1, 6, 4, 2, 9, 5, 5, 11));
        final int amount = 10;
        final String errName = "vertex";
        final int lineInd = 5;

        ObjReaderException ex = Assertions.assertThrows(ObjReaderException.class,
                () -> ObjReader.checkIndicesInListAndThrow(indices, amount, errName, lineInd));

        Assertions.assertEquals("Error parsing OBJ file on line: 5. Polygon vertex out of range.", ex.getMessage());
    }

    @Test
    public void testCheckIndicesInListAndThrowCorrect() { //ArrayList<Integer> list, int amount, String errorName, int lineInd
        final ArrayList<Integer> indices = new ArrayList<>(Arrays.asList(1, 6, 4, 2, 9, 5, 5, 11));
        final int amount = 12;
        final String errName = "vertex";
        final int lineInd = 5;

        Assertions.assertDoesNotThrow(() -> {
            ObjReader.checkIndicesInListAndThrow(indices, amount, errName, lineInd);
        });
    }

    @Test
    public void testParseNormal() {
        final ArrayList<String> wordsInLineWithoutToken = new ArrayList<>(Arrays.asList("1.01", "1.02", "1.03"));
        final Vector3f result = ObjReader.parseNormal(wordsInLineWithoutToken, 5);
        final Vector3f expectedResult = new Vector3f(1.01f, 1.02f, 1.03f);
        Assertions.assertTrue(result.equals(expectedResult));
    }

    @Test
    public void testParseVertex01() {
        final ArrayList<String> wordsInLineWithoutToken = new ArrayList<>(Arrays.asList("1.01", "1.02", "1.03"));
        final Vector3f result = ObjReader.parseVertex(wordsInLineWithoutToken, 5);
        final Vector3f expectedResult = new Vector3f(1.01f, 1.02f, 1.03f);
        Assertions.assertTrue(result.equals(expectedResult));
    }

    @Test
    public void testParseVertex02() {
        final ArrayList<String> wordsInLineWithoutToken = new ArrayList<>(Arrays.asList("ab", "o", "ba"));
        try {
            ObjReader.parseVertex(wordsInLineWithoutToken, 10);
            Assertions.fail();

        } catch (ObjReaderException exception) {
            String expectedError = "Error parsing OBJ file on line: 10. Failed to parse float value.";
            Assertions.assertEquals(expectedError, exception.getMessage());
        }
    }

    @Test
    public void testParseVertex03() {
        final ArrayList<String> wordsInLineWithoutToken = new ArrayList<>(Arrays.asList("1.0", "2.0"));
        try {
            ObjReader.parseVertex(wordsInLineWithoutToken, 10);
            Assertions.fail();

        } catch (ObjReaderException exception) {
            String expectedError = "Error parsing OBJ file on line: 10. Too few vertex arguments.";
            Assertions.assertEquals(expectedError, exception.getMessage());
        }
    }

    @Test
    public void testParseFaceWord() { // String wordInLine, ArrayList<Integer> onePolygonVertexIndices,
        // ArrayList<Integer> onePolygonTextureVertexIndices, ArrayList<Integer> onePolygonNormalIndices, int lineInd
        final String line = "5/2/9";
        ArrayList<Integer> onePolygonVertexIndices = new ArrayList<>();
        ArrayList<Integer> onePolygonTextureVertexIndices = new ArrayList<>();
        ArrayList<Integer> onePolygonNormalIndices = new ArrayList<>();
        int lineInd = 6;

        ObjReader.parseFaceWord(line, onePolygonVertexIndices, onePolygonTextureVertexIndices, onePolygonNormalIndices,
                lineInd, 10, 11, 12);
    }

    @Test
    public void testParseFaceEmptyTexture() { // String wordInLine, ArrayList<Integer> onePolygonVertexIndices,
        // ArrayList<Integer> onePolygonTextureVertexIndices, ArrayList<Integer> onePolygonNormalIndices, int lineInd
        final String line = "5//9";
        ArrayList<Integer> onePolygonVertexIndices = new ArrayList<>();
        ArrayList<Integer> onePolygonTextureVertexIndices = new ArrayList<>();
        ArrayList<Integer> onePolygonNormalIndices = new ArrayList<>();
        int lineInd = 6;

        Assertions.assertTrue(onePolygonTextureVertexIndices.isEmpty());
    }

    @Test
    public void testParseFaceThrowsEmptyTexture() { // String wordInLine, ArrayList<Integer> onePolygonVertexIndices,
        // ArrayList<Integer> onePolygonTextureVertexIndices, ArrayList<Integer> onePolygonNormalIndices, int lineInd
        final String line = "5/";
        ArrayList<Integer> onePolygonVertexIndices = new ArrayList<>();
        ArrayList<Integer> onePolygonTextureVertexIndices = new ArrayList<>();
        ArrayList<Integer> onePolygonNormalIndices = new ArrayList<>();
        int lineInd = 6;

        ObjReaderException ex = Assertions.assertThrows(ObjReaderException.class,
                () -> ObjReader.parseFaceWord(line, onePolygonVertexIndices, onePolygonTextureVertexIndices, onePolygonNormalIndices,
                        lineInd, 10, 11, 12));
        Assertions.assertEquals("Error parsing OBJ file on line: 6. texture vertex index is missing.", ex.getMessage());

    }


    @Test
    public void testParseFaceThrowsFewArgs() { // String wordInLine, ArrayList<Integer> onePolygonVertexIndices,
        // ArrayList<Integer> onePolygonTextureVertexIndices, ArrayList<Integer> onePolygonNormalIndices, int lineInd
        final String line = "5//";
        ArrayList<Integer> onePolygonVertexIndices = new ArrayList<>();
        ArrayList<Integer> onePolygonTextureVertexIndices = new ArrayList<>();
        ArrayList<Integer> onePolygonNormalIndices = new ArrayList<>();
        int lineInd = 6;

        ObjReaderException ex = Assertions.assertThrows(ObjReaderException.class,
                () -> ObjReader.parseFaceWord(line, onePolygonVertexIndices, onePolygonTextureVertexIndices, onePolygonNormalIndices,
                        lineInd, 10, 11, 12));
        Assertions.assertEquals("Error parsing OBJ file on line: 6. normal index is missing.", ex.getMessage());
    }

    @Test
    public void testParseFaceCorrWithNegInd() { // String wordInLine, ArrayList<Integer> onePolygonVertexIndices,
        // ArrayList<Integer> onePolygonTextureVertexIndices, ArrayList<Integer> onePolygonNormalIndices, int lineInd
        final String line = "-10/2/-2";
        ArrayList<Integer> onePolygonVertexIndices = new ArrayList<>();
        ArrayList<Integer> onePolygonTextureVertexIndices = new ArrayList<>();
        ArrayList<Integer> onePolygonNormalIndices = new ArrayList<>();
        int lineInd = 6;
        ObjReader.parseFaceWord(line, onePolygonVertexIndices, onePolygonTextureVertexIndices, onePolygonNormalIndices,
                lineInd, 10, 11, 12);
        ArrayList<Integer> expInd = new ArrayList<>(Arrays.asList(0, 1, 10));
        ArrayList<Integer> realInd = new ArrayList<>(Arrays.asList(
                onePolygonVertexIndices.getFirst(),
                onePolygonTextureVertexIndices.getFirst(),
                onePolygonNormalIndices.getFirst()
        ));
        Assertions.assertEquals(expInd, realInd);
    }

    @Test
    public void normalizeIndexIfNegCorrInd() { //int amount, String indexStr, int lineInd, String errName
        final int amount = 12;
        final String indexStr = "-2";
        final int lineInd = 3;
        final String errName = "normal";
        int normInd = ObjReader.normalizeStringIndexIfNeg(amount, indexStr, lineInd, errName);

        final int expectedInd = 11;

        Assertions.assertEquals(expectedInd, normInd);
    }

    @Test
    public void normalizeIndexIfNegPosInd() { //int amount, String indexStr, int lineInd, String errName
        final int amount = 12;
        final String indexStr = "2";
        final int lineInd = 3;
        final String errName = "normal";
        int normInd = ObjReader.normalizeStringIndexIfNeg(amount, indexStr, lineInd, errName);

        final int expectedInd = 2;

        Assertions.assertEquals(expectedInd, normInd);
    }

    @Test
    public void normalizeIndexIfNegZerIndex() { //int amount, String indexStr, int lineInd, String errName
        final int amount = 12;
        final String indexStr = "0";
        final int lineInd = 3;
        final String errName = "normal";

        ObjReaderException e = Assertions.assertThrows(ObjReaderException.class,
                () -> ObjReader.normalizeStringIndexIfNeg(amount, indexStr, lineInd, errName));

        Assertions.assertEquals("Error parsing OBJ file on line: 3. normal index 0 is invalid, indices start from 1.", e.getMessage());
    }

    @Test
    public void normalizeIndexIfNegThrowsFailParse() { //int amount, String indexStr, int lineInd, String errName
        final int amount = 12;
        final String indexStr = "bob";
        final int lineInd = 3;
        final String errName = "normal";



        ObjReaderException e = Assertions.assertThrows(ObjReaderException.class,
                () -> ObjReader.normalizeStringIndexIfNeg(amount, indexStr, lineInd, errName));
        Assertions.assertEquals("Error parsing OBJ file on line: 3. Failed to parse int value.", e.getMessage());
    }

    @Test
    public void normalizeIndexIfNegThrowsOutOfBounds() { //int amount, String indexStr, int lineInd, String errName
        final int amount = 12;
        final String indexStr = "-13";
        final int lineInd = 3;
        final String errName = "normal";



        ObjReaderException e = Assertions.assertThrows(ObjReaderException.class,
                () -> ObjReader.normalizeStringIndexIfNeg(amount, indexStr, lineInd, errName));
        Assertions.assertEquals("Error parsing OBJ file on line: 3. normal negative index out of bounds.", e.getMessage());
    }

    @Test
    public void testValidCube() {
        Model m = ObjReader.readFromFile("src/test/resources/objs/valide_cube.OBJ");
        ModelPrinter mp = new ModelPrinter(m);
        System.out.println("vertices:");
        mp.printVertices();
        System.out.println("texture vertices:");
        mp.printTextVertices();
        System.out.println("normals:");
        mp.printNormals();
        System.out.println("polygons:");
        mp.printPolygons();
    }

    @Test
    public void testRelativeIndices() {
        Model m = ObjReader.readFromFile("src/test/resources/objs/relative_indices.obj");
        ModelPrinter mp = new ModelPrinter(m);
        System.out.println("vertices:");
        mp.printVertices();
        System.out.println("texture vertices:");
        mp.printTextVertices();
        System.out.println("normals:");
        mp.printNormals();
        System.out.println("polygons:");
        mp.printPolygons();
    }

    @Test
    public void testFaceBeforeVertices() {
        Model m = ObjReader.readFromFile("src/test/resources/objs/face_before_vertices.obj");
        ModelPrinter mp = new ModelPrinter(m);
        System.out.println("vertices:");
        mp.printVertices();
        System.out.println("texture vertices:");
        mp.printTextVertices();
        System.out.println("normals:");
        mp.printNormals();
        System.out.println("polygons:");
        mp.printPolygons();
    }

    @Test
    public void testFaceVertexOutOfRange() {
        ObjReaderException e = Assertions.assertThrows(ObjReaderException.class,
                () -> ObjReader.readFromFile("src/test/resources/objs/face_vertex_out_of_range.obj"));
        Assertions.assertEquals("Error parsing OBJ file on line: 4. Polygon vertex out of range.", e.getMessage());
    }

    @Test
    public void testRelativeIndexOutOfBounds() {
        ObjReaderException e = Assertions.assertThrows(ObjReaderException.class,
                () -> ObjReader.readFromFile("src/test/resources/objs/relative_index_out_of_bounds.obj"));
        Assertions.assertEquals("Error parsing OBJ file on line: 4. vertex negative index out of bounds.", e.getMessage());
    }

    @Test
    public void testZeroIndex() {
        ObjReaderException e = Assertions.assertThrows(ObjReaderException.class,
                () -> ObjReader.readFromFile("src/test/resources/objs/zero_index.obj"));
        Assertions.assertEquals("Error parsing OBJ file on line: 4. vertex index 0 is invalid, indices start from 1.", e.getMessage());
    }

    @Test
    public void testNaNIndex() {
        ObjReaderException e = Assertions.assertThrows(ObjReaderException.class,
                () -> ObjReader.readFromFile("src/test/resources/objs/not_a_number_index.obj"));
        Assertions.assertEquals("Error parsing OBJ file on line: 4. Failed to parse int value.", e.getMessage());
    }

    @Test
    public void testFaceTooFewVert() {
        ObjReaderException e = Assertions.assertThrows(ObjReaderException.class,
                () -> ObjReader.readFromFile("src/test/resources/objs/face_too_few_vertices.obj"));
        Assertions.assertEquals("Error parsing OBJ file on line: 4. Polygon must have at least 3 vertices.", e.getMessage());
    }

    @Test
    public void testMissingTextVert() {
        ObjReaderException e = Assertions.assertThrows(ObjReaderException.class,
                () -> ObjReader.readFromFile("src/test/resources/objs/missing_texture_index.obj"));
        Assertions.assertEquals("Error parsing OBJ file on line: 5. texture vertex index is missing.", e.getMessage());
    }

    @Test
    public void testMixedTextures() {
        ObjReaderException e = Assertions.assertThrows(ObjReaderException.class,
                () -> ObjReader.readFromFile("src/test/resources/objs/mixed_textures.obj"));
        Assertions.assertEquals("Error parsing OBJ file on line: 8. Some polygons have texture vertices and some do not.", e.getMessage());
    }

    @Test
    public void testVertexTooManyArgs() {
        ObjReaderException e = Assertions.assertThrows(ObjReaderException.class,
                () -> ObjReader.readFromFile("src/test/resources/objs/vertex_too_many_args.obj"));
        Assertions.assertEquals("Error parsing OBJ file on line: 1. Too many vertex arguments.", e.getMessage());
    }

    @Test
    public void testNoVertices() {
        ObjReaderException e = Assertions.assertThrows(ObjReaderException.class,
                () -> ObjReader.readFromFile("src/test/resources/objs/no_vertices.obj"));
        Assertions.assertEquals("Error parsing OBJ file on line: 0. The OBJ file contains 0 vertices/polygon", e.getMessage());
    }

    @Test
    public void testNoPolygons() {
        ObjReaderException e = Assertions.assertThrows(ObjReaderException.class,
                () -> ObjReader.readFromFile("src/test/resources/objs/no_polygons.obj"));
        Assertions.assertEquals("Error parsing OBJ file on line: 0. The OBJ file contains 0 vertices/polygon", e.getMessage());
    }

    @Test
    public void testRussian() {
        Assertions.assertDoesNotThrow(() -> ObjReader.readFromFile("src/test/resources/русс/кубик.OBJ"));
    }
}