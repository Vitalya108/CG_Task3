import cgvsu.math.Vector3f;
import cgvsu.model.Model;
import cgvsu.objreader.ObjReader;
import cgvsu.objreader.ObjReaderException;
import cgvsu.utils.ModelPrinter;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class ObjReaderTest {

    private static final String OBJ_DIR = "src/test/resources/objs/";

    // Номер строки для тестов, где конкретное значение не важно
    private static final int LINE = 6;

    // Количество вершин, текстурных вершин и нормалей для тестов parseFaceWord
    private static final int VERTEX_COUNT = 10;
    private static final int TEXTURE_COUNT = 11;
    private static final int NORMAL_COUNT = 12;

    // ==================== tryToParseInVector ====================

    @Test
    public void testTryParseInVectorCorrectParse() {
        final Vector3f actual = new Vector3f();

        parseInVector(actual, words("1.01", "1.02", "1.03"), "vertex");

        assertVectorEquals(new Vector3f(1.01f, 1.02f, 1.03f), actual);
    }

    @Test
    public void testTryParseInVectorThrowsFloatParseEx() {
        assertParseError(LINE, "Failed to parse float value.",
                () -> parseInVector(new Vector3f(), words("1.01", "ahmat", "sila"), "texture"));
    }

    @Test
    public void testTryParseInVectorThrowsTooManyArgsEx() {
        assertParseError(LINE, "Too many texture arguments.",
                () -> parseInVector(new Vector3f(), words("1.01", "1.02", "1.03", "22"), "texture"));
    }

    @Test
    public void testTryParseInVectorThrowsTooFewArgsEx() {
        assertParseError(LINE, "Too few texture arguments.",
                () -> parseInVector(new Vector3f(), words("1.01", "1.02"), "texture"));
    }

    // ==================== checkIndicesInListAndThrow ====================

    @Test
    public void testCheckIndicesInListAndThrow() {
        assertParseError(LINE, "Polygon vertex out of range.",
                () -> checkVertexIndices(10));
    }

    @Test
    public void testCheckIndicesInListAndThrowCorrect() {
        Assertions.assertDoesNotThrow(() -> checkVertexIndices(12));
    }

    // ==================== parseVertex / parseNormal ====================

    @Test
    public void testParseNormal() {
        final Vector3f result = ObjReader.parseNormal(words("1.01", "1.02", "1.03"), LINE);

        assertVectorEquals(new Vector3f(1.01f, 1.02f, 1.03f), result);
    }

    @Test
    public void testParseVertex01() {
        final Vector3f result = ObjReader.parseVertex(words("1.01", "1.02", "1.03"), LINE);

        assertVectorEquals(new Vector3f(1.01f, 1.02f, 1.03f), result);
    }

    @Test
    public void testParseVertex02() {
        assertParseError(LINE, "Failed to parse float value.",
                () -> ObjReader.parseVertex(words("ab", "o", "ba"), LINE));
    }

    @Test
    public void testParseVertex03() {
        assertParseError(LINE, "Too few vertex arguments.",
                () -> ObjReader.parseVertex(words("1.0", "2.0"), LINE));
    }

    // ==================== parseFaceWord ====================

    @Test
    public void testParseFaceWord() {
        final FaceIndices face = parseFace("5/2/9");

        assertFace(face, List.of(4), List.of(1), List.of(8));
    }

    @Test
    public void testParseFaceEmptyTexture() {
        final FaceIndices face = parseFace("5//9");

        assertFace(face, List.of(4), List.of(), List.of(8));
    }

    @Test
    public void testParseFaceThrowsEmptyTexture() {
        assertParseError(LINE, "texture vertex index is missing.",
                () -> parseFace("5/"));
    }

    @Test
    public void testParseFaceThrowsFewArgs() {
        assertParseError(LINE, "normal index is missing.",
                () -> parseFace("5//"));
    }

    @Test
    public void testParseFaceCorrWithNegInd() {
        final FaceIndices face = parseFace("-10/2/-2");

        assertFace(face, List.of(0), List.of(1), List.of(10));
    }

    // ==================== normalizeStringIndexIfNeg ====================

    @Test
    public void normalizeIndexIfNegCorrInd() {
        Assertions.assertEquals(11, normalizeNormalIndex("-2"));
    }

    @Test
    public void normalizeIndexIfNegPosInd() {
        Assertions.assertEquals(2, normalizeNormalIndex("2"));
    }

    @Test
    public void normalizeIndexIfNegZerIndex() {
        assertParseError(LINE, "normal index 0 is invalid, indices start from 1.",
                () -> normalizeNormalIndex("0"));
    }

    @Test
    public void normalizeIndexIfNegThrowsFailParse() {
        assertParseError(LINE, "Failed to parse int value.",
                () -> normalizeNormalIndex("bob"));
    }

    @Test
    public void normalizeIndexIfNegThrowsOutOfBounds() {
        assertParseError(LINE, "normal negative index out of bounds.",
                () -> normalizeNormalIndex("-13"));
    }

    // ==================== Чтение файлов: корректные ====================

    @Test
    public void testValidCube() {
        readAndPrint("valide_cube.OBJ");
    }

    @Test
    public void testRelativeIndices() {
        readAndPrint("relative_indices.obj");
    }

    @Test
    public void testFaceBeforeVertices() {
        readAndPrint("face_before_vertices.obj");
    }

    @Test
    public void testRussian() {
        Assertions.assertDoesNotThrow(() -> ObjReader.readFromFile("src/test/resources/русс/кубик.OBJ"));
    }

    // ==================== Чтение файлов: с ошибками ====================

    @Test
    public void testFaceVertexOutOfRange() {
        assertFileError("face_vertex_out_of_range.obj", 4, "Polygon vertex out of range.");
    }

    @Test
    public void testRelativeIndexOutOfBounds() {
        assertFileError("relative_index_out_of_bounds.obj", 4, "vertex negative index out of bounds.");
    }

    @Test
    public void testZeroIndex() {
        assertFileError("zero_index.obj", 4, "vertex index 0 is invalid, indices start from 1.");
    }

    @Test
    public void testNaNIndex() {
        assertFileError("not_a_number_index.obj", 4, "Failed to parse int value.");
    }

    @Test
    public void testFaceTooFewVert() {
        assertFileError("face_too_few_vertices.obj", 4, "Polygon must have at least 3 vertices.");
    }

    @Test
    public void testMissingTextVert() {
        assertFileError("missing_texture_index.obj", 5, "texture vertex index is missing.");
    }

    @Test
    public void testMixedTextures() {
        assertFileError("mixed_textures.obj", 8, "Some polygons have texture vertices and some do not.");
    }

    @Test
    public void testVertexTooManyArgs() {
        assertFileError("vertex_too_many_args.obj", 1, "Too many vertex arguments.");
    }

    @Test
    public void testNoVertices() {
        assertFileError("no_vertices.obj", 0, "The OBJ file contains 0 vertices/polygon");
    }

    @Test
    public void testNoPolygons() {
        assertFileError("no_polygons.obj", 0, "The OBJ file contains 0 vertices/polygon");
    }

    // ==================== Вспомогательные методы ====================

    private record FaceIndices(ArrayList<Integer> vertices,
                               ArrayList<Integer> textureVertices,
                               ArrayList<Integer> normals) {
    }

    private static ArrayList<String> words(String... words) {
        return new ArrayList<>(Arrays.asList(words));
    }

    private static void parseInVector(Vector3f vector, ArrayList<String> words, String errorName) {
        ObjReader.tryToParseInVector(vector, words, 3, LINE, errorName);
    }

    private static void checkVertexIndices(int amount) {
        final ArrayList<Integer> indices = new ArrayList<>(Arrays.asList(1, 6, 4, 2, 9, 5, 5, 11));
        ObjReader.checkIndicesInListAndThrow(indices, amount, "vertex", LINE);
    }

    private static FaceIndices parseFace(String word) {
        final FaceIndices face = new FaceIndices(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        ObjReader.parseFaceWord(word, face.vertices(), face.textureVertices(), face.normals(),
                LINE, VERTEX_COUNT, TEXTURE_COUNT, NORMAL_COUNT);
        return face;
    }

    private static int normalizeNormalIndex(String index) {
        return ObjReader.normalizeStringIndexIfNeg(NORMAL_COUNT, index, LINE, "normal");
    }

    private static Model readModel(String fileName) {
        return ObjReader.readFromFile(OBJ_DIR + fileName);
    }

    private static void readAndPrint(String fileName) {
        final ModelPrinter printer = new ModelPrinter(readModel(fileName));
        System.out.println("vertices:");
        printer.printVertices();
        System.out.println("texture vertices:");
        printer.printTextVertices();
        System.out.println("normals:");
        printer.printNormals();
        System.out.println("polygons:");
        printer.printPolygons();
    }

    private static void assertVectorEquals(Vector3f expected, Vector3f actual) {
        Assertions.assertTrue(actual.equals(expected), "Векторы не равны");
    }

    private static void assertFace(FaceIndices face, List<Integer> vertices,
                                   List<Integer> textureVertices, List<Integer> normals) {
        Assertions.assertEquals(vertices, face.vertices());
        Assertions.assertEquals(textureVertices, face.textureVertices());
        Assertions.assertEquals(normals, face.normals());
    }

    private static void assertParseError(int line, String message, Executable action) {
        final ObjReaderException exception = Assertions.assertThrows(ObjReaderException.class, action);
        Assertions.assertEquals("Error parsing OBJ file on line: " + line + ". " + message,
                exception.getMessage());
    }

    private static void assertFileError(String fileName, int line, String message) {
        assertParseError(line, message, () -> readModel(fileName));
    }
}