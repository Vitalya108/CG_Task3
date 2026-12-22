package cgvsu.objreader;

import cgvsu.math.Vector3f;
import cgvsu.model.Model;
import cgvsu.utils.ModelPrinter;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

class ObjReaderTest {

    private static final String OBJ_DIR = "src/test/resources/";

    // Номер строки для тестов, где конкретное значение не важно
    private static final int LINE = 6;

    // Количество вершин, текстурных вершин и нормалей для тестов parseFaceWord
    private static final int VERTEX_COUNT = 10;
    private static final int TEXTURE_COUNT = 11;
    private static final int NORMAL_COUNT = 12;

    // ==================== checkIndices ====================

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
        final Vector3f result = vectorParser().parseNormal(words("1.01", "1.02", "1.03"));

        assertVectorEquals(new Vector3f(1.01f, 1.02f, 1.03f), result);
    }

    @Test
    public void testParseVertex01() {
        final Vector3f result = vectorParser().parseVertex(words("1.01", "1.02", "1.03"));

        assertVectorEquals(new Vector3f(1.01f, 1.02f, 1.03f), result);
    }

    @Test
    public void testParseVertex02() {
        assertParseError(LINE, "Failed to parse float value.",
                () -> vectorParser().parseVertex(words("ab", "o", "ba")));
    }

    @Test
    public void testParseVertex03() {
        assertParseError(LINE, "Too few vertex arguments.",
                () -> vectorParser().parseVertex(words("1.0", "2.0")));
    }

    @Test
    public void testParseVertexTooManyArgs() {
        assertParseError(LINE, "Too many vertex arguments.",
                () -> vectorParser().parseVertex(words("1.01", "1.02", "1.03", "22")));
    }

    @Test
    public void testParseTextureVertexTooFewArgs() {
        assertParseError(LINE, "Too few texture vertex arguments.",
                () -> vectorParser().parseTextureVertex(words("1.01")));
    }

    // ==================== parseFaceWord ====================

    @Test
    public void testParseFaceWord() {
        final FaceParser face = parseFace("5/2/9");

        assertFace(face, List.of(4), List.of(1), List.of(8));
    }

    @Test
    public void testParseFaceEmptyTexture() {
        final FaceParser face = parseFace("5//9");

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
        final FaceParser face = parseFace("-10/2/-2");

        assertFace(face, List.of(0), List.of(1), List.of(10));
    }

    // ==================== normalizeIndex ====================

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
        readAndPrint("objs/valide_cube.OBJ");
    }

    @Test
    public void testRelativeIndices() {
        readAndPrint("objs/relative_indices.obj");
    }

    @Test
    public void testFaceBeforeVertices() {
        readAndPrint("objs/face_before_vertices.obj");
    }

    @Test
    public void testRussian() {
        Assertions.assertDoesNotThrow(() -> ObjReader.readFromFile("src/test/resources/русс/кубик.OBJ"));
    }

    // ==================== Чтение файлов: с ошибками ====================

    @Test
    public void testFaceVertexOutOfRange() {
        assertFileError("objs/face_vertex_out_of_range.obj", 4, "Polygon vertex out of range.");
    }

    @Test
    public void testRelativeIndexOutOfBounds() {
        assertFileError("objs/relative_index_out_of_bounds.obj", 4, "vertex negative index out of bounds.");
    }

    @Test
    public void testZeroIndex() {
        assertFileError("objs/zero_index.obj", 4, "vertex index 0 is invalid, indices start from 1.");
    }

    @Test
    public void testNaNIndex() {
        assertFileError("objs/not_a_number_index.obj", 4, "Failed to parse int value.");
    }

    @Test
    public void testFaceTooFewVert() {
        assertFileError("objs/face_too_few_vertices.obj", 4, "Polygon must have at least 3 vertices.");
    }

    @Test
    public void testMissingTextVert() {
        assertFileError("objs/missing_texture_index.obj", 5, "texture vertex index is missing.");
    }

    @Test
    public void testMixedTextures() {
        assertFileError("objs/mixed_textures.obj", 8, "Some polygons have texture vertices and some do not.");
    }

    @Test
    public void testVertexTooManyArgs() {
        assertFileError("objs/vertex_too_many_args.obj", 1, "Too many vertex arguments.");
    }

    @Test
    public void testNoVertices() {
        assertFileError("objs/no_vertices.obj", 0, "The OBJ file contains 0 vertices/polygon");
    }

    @Test
    public void testNoPolygons() {
        assertFileError("objs/no_polygons.obj", 0, "The OBJ file contains 0 vertices/polygon");
    }


    // =================== Тесты с гита ===========================

    @Test
    public void testAllValidFilesRead() throws IOException {
        final Path dir = Path.of("src/test/resources/valid_vuz_objs");
        final List<String> errors = new ArrayList<>();
        int checked = 0;

        try (Stream<Path> files = Files.walk(dir)) {
            for (Path file : files.filter(p -> p.toString().toLowerCase().endsWith(".obj")).toList()) {
                checked++;
                try {
                    ObjReader.readFromFile(file.toString());
                } catch (ObjReaderException e) {
                    errors.add(file.getFileName() + ": " + e.getMessage());
                }
            }
        }

        Assertions.assertTrue(checked > 0, "В папке нет .obj файлов");
        Assertions.assertTrue(errors.isEmpty(), "Не удалось прочитать:\n" + String.join("\n", errors));
    }

    @Test
    public void testLoading() {
        Assertions.assertDoesNotThrow(() -> {readModel("vuz_objs/LoadingTest.obj");});
    }

    @Test
    public void testNonManifold() {
        Assertions.assertDoesNotThrow(() -> {readModel("vuz_objs/NonManifold.obj");});
    }

    @Test
    public void testNonManifold2() {
        Assertions.assertDoesNotThrow(() -> {readModel("vuz_objs/NonManifold2.obj");});
    }

    @Test
    public void testTeapotCorr() {
        Assertions.assertDoesNotThrow(() -> {readModel("vuz_objs/Teapot.obj");});
    }

    @Test
    public void testTeapotCorr01() {
        Assertions.assertDoesNotThrow(() -> {readModel("vuz_objs/Teapot01.obj");});
    }

    @Test
    public void testTeapotCorr02() {
        Assertions.assertDoesNotThrow(() -> {readModel("vuz_objs/Teapot02.obj");});
    }

    @Test
    public void testTeapotCorrHoudini() {
        Assertions.assertDoesNotThrow(() -> {readModel("vuz_objs/TeapotHoudini.obj");});
    }

    @Test
    public void testTeapotCorrInvVertCnt() {
        assertFileError("vuz_objs/TeapotInvalidVertexCount.obj", 3859,
                "Polygon vertex out of range.");
    }

    @Test
    public void testTeapotCorrMater() {
        Assertions.assertDoesNotThrow(() -> {readModel("vuz_objs/TeapotMaterials.obj");});
    }

    @Test
    public void testTeapotNoUV() {
        Assertions.assertDoesNotThrow(() -> {readModel("vuz_objs/TeapotNoUV.obj");});
    }

    @Test
    public void testTeapotNoUVWithTexVertices() {
        Assertions.assertDoesNotThrow(() -> {readModel("vuz_objs/TeapotNoUVWithTexVertices.obj");});
    }

    @Test
    public void testTeapotPolygroups() {
        Assertions.assertDoesNotThrow(() -> {readModel("vuz_objs/TeapotPolygroups.obj");});
    }

    @Test
    public void testTeapotWithUniqueUVs() {
        Assertions.assertDoesNotThrow(() -> {readModel("vuz_objs/TeapotWithUniqueUVs.obj");});
    }

    @Test
    public void test02() {
        Assertions.assertDoesNotThrow(() -> {readModel("vuz_objs/test02.obj");});
    }

    @Test
    public void test03() {
        Assertions.assertDoesNotThrow(() -> {readModel("vuz_objs/test03.obj");});
    }

    @Test
    public void test04() {
        Assertions.assertDoesNotThrow(() -> {readModel("vuz_objs/test04.obj");});
    }

    @Test
    public void test05() {
        Assertions.assertDoesNotThrow(() -> {readModel("vuz_objs/test05.obj");});
    }

    @Test
    public void test06() {
        Assertions.assertDoesNotThrow(() -> {readModel("vuz_objs/test06.obj");});
    }

    @Test
    public void test07() {
        Assertions.assertDoesNotThrow(() -> {readModel("vuz_objs/test07.obj");});
    }

    @Test
    public void testTorus() {
        Assertions.assertDoesNotThrow(() -> {readModel("vuz_objs/Torus.obj");});
    }

    @Test
    public void testTorus01() {
        Assertions.assertDoesNotThrow(() -> {readModel("vuz_objs/Torus01.obj");});
    }

    @Test
    public void testTorus02() {
        Assertions.assertDoesNotThrow(() -> {readModel("vuz_objs/Torus02.obj");});
    }

    @Test
    public void testTorus03() {
        Assertions.assertDoesNotThrow(() -> {readModel("vuz_objs/Torus03.obj");});
    }

    @Test
    public void testTriangle() {
        Assertions.assertDoesNotThrow(() -> {readModel("vuz_objs/Triangle.obj");});
    }

    @Test
    public void testRussianTest() {
        Assertions.assertDoesNotThrow(() -> {readModel("vuz_objs/ТестНаРусском.obj");});
    }



    // ==================== Вспомогательные методы ====================

    private static ArrayList<String> words(String... words) {
        return new ArrayList<>(Arrays.asList(words));
    }

    private static VectorParser vectorParser() {
        return new VectorParser(LINE);
    }

    private static FaceParser faceParser() {
        return new FaceParser(LINE, VERTEX_COUNT, TEXTURE_COUNT, NORMAL_COUNT);
    }

    private static void checkVertexIndices(int amount) {
        new ModelValidator().checkIndices(List.of(1, 6, 4, 2, 9, 5, 5, 11), amount, "vertex", LINE);
    }

    private static FaceParser parseFace(String word) {
        final FaceParser parser = faceParser();
        parser.parseWord(word);
        return parser;
    }

    private static int normalizeNormalIndex(String index) {
        return faceParser().normalizeIndex(index, NORMAL_COUNT, "normal");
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

    private static void assertFace(FaceParser face, List<Integer> vertices,
                                   List<Integer> textureVertices, List<Integer> normals) {
        Assertions.assertEquals(vertices, face.getVertexIndices());
        Assertions.assertEquals(textureVertices, face.getTextureIndices());
        Assertions.assertEquals(normals, face.getNormalIndices());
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