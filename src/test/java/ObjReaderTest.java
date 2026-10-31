import cgvsu.math.Vector3f;
import cgvsu.objreader.ObjReader;
import cgvsu.objreader.ObjReaderException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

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
    public void testParseVertex04() {
        // АГААА! Вот тест, который говорит, что у метода нет проверки на более, чем 3 числа
        // А такой случай лучше не игнорировать, а сообщать пользователю, что у него что-то не так
        ArrayList<String> wordsInLineWithoutToken = new ArrayList<>(Arrays.asList("1.0", "2.0", "3.0", "4.0"));
        try {
            ObjReader.parseVertex(wordsInLineWithoutToken, 10);
            Assertions.fail();

        } catch (ObjReaderException exception) {
            String expectedError = "";
            Assertions.assertEquals(expectedError, exception.getMessage());
        }
    }
}