package cgvsu.objreader;

import cgvsu.math.Vector;
import cgvsu.math.Vector2f;
import cgvsu.math.Vector3f;
import cgvsu.model.Model;
import cgvsu.model.Polygon;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;

public class ObjReader {

	private static final String OBJ_VERTEX_TOKEN = "v";
	private static final String OBJ_TEXTURE_TOKEN = "vt";
	private static final String OBJ_NORMAL_TOKEN = "vn";
	private static final String OBJ_FACE_TOKEN = "f";

	public static Model read(String fileContent) {
		Model result = new Model();

        ArrayList<Integer> polygonLineIndices = new ArrayList<>();
		int lineInd = 0;
		Scanner scanner = new Scanner(fileContent);
		while (scanner.hasNextLine()) {
			final String line = scanner.nextLine();
			ArrayList<String> wordsInLine = new ArrayList<String>(Arrays.asList(line.split("\\s+")));

			if (wordsInLine.isEmpty()) {
				continue;
			}
			final String token = wordsInLine.get(0);
			wordsInLine.remove(0);

			++lineInd;
			switch (token) {
				case OBJ_VERTEX_TOKEN -> result.vertices.add(parseVertex(wordsInLine, lineInd));
				case OBJ_TEXTURE_TOKEN -> result.textureVertices.add(parseTextureVertex(wordsInLine, lineInd));
				case OBJ_NORMAL_TOKEN -> result.normals.add(parseNormal(wordsInLine, lineInd));
				case OBJ_FACE_TOKEN -> {
                    result.polygons.add(parseFace(wordsInLine, lineInd,
                            result.vertices.size(), result.textureVertices.size(), result.normals.size()));
                    polygonLineIndices.add(lineInd);
                }
				default -> throw new ObjReaderException("Wrong OBJ token detected", lineInd);
			}
		}
        if (result.vertices.isEmpty() || result.polygons.isEmpty()) {
            throw new ObjReaderException("The OBJ file contains 0 vertices/polygon", 0);
        }
        checkPolygonIndices(result.vertices.size(),
                result.textureVertices.size(),
                result.normals.size(),
                polygonLineIndices,
                result.polygons);

		return result;
	}

    private static void checkPolygonIndices(int verticesAmount,
                              int textVerticesAmount,
                              int normalsAmount,
                              ArrayList<Integer> polygonLineIndices,
                              ArrayList<Polygon> polygons)
    {
        for (int i = 0; i < polygons.size(); i++) {
            Polygon polygon = polygons.get(i);
            checkIndicesInListAndThrow(polygon.getVertexIndices(),
                    verticesAmount,
                    "vertex",
                    polygonLineIndices.get(i));

            checkIndicesInListAndThrow(polygon.getTextureVertexIndices(),
                    textVerticesAmount,
                    "texture vertex",
                    polygonLineIndices.get(i));

            checkIndicesInListAndThrow(polygon.getNormalIndices(),
                    normalsAmount,
                    "normal",
                    polygonLineIndices.get(i));
        }
    }

    public static Vector3f parseVertex(final ArrayList<String> wordsInLineWithoutToken, int lineInd) {
        Vector3f v = new Vector3f();
        tryToParseInVector(v, wordsInLineWithoutToken, 3, lineInd, "vertex");
        return v;
	}

    public static Vector2f parseTextureVertex(final ArrayList<String> wordsInLineWithoutToken, int lineInd) {
		Vector2f v = new Vector2f();
        tryToParseInVector(v, wordsInLineWithoutToken, 2, lineInd, "texture vertex");
        return v;
	}

    public static Vector3f parseNormal(final ArrayList<String> wordsInLineWithoutToken, int lineInd) {
		Vector3f v = new Vector3f();
        tryToParseInVector(v, wordsInLineWithoutToken, 3, lineInd, "normal");
        return v;
	}

    // возможно задумка плохая((
    public static void tryToParseInVector(Vector vec, ArrayList<String> wordsInLine, int vecDim, int lineInd, String errName) {
        ArrayList<Float> listForVector = new ArrayList<>();
        if (wordsInLine.size() > vecDim) {
            throw  new ObjReaderException("Too many " + errName + " arguments.", lineInd);
        }
        for (int i = 0; i < vecDim; i++) {
            try {
                listForVector.add(Float.parseFloat(wordsInLine.get(i)));
            } catch (NumberFormatException e) {
                throw new ObjReaderException("Failed to parse float value.", lineInd);
            } catch (IndexOutOfBoundsException e) {
                throw new ObjReaderException("Too few " + errName + " arguments.", lineInd);
            }
        }
        vec.setCoordinatesFromList(listForVector);
    }

    public static void checkIndicesInListAndThrow(ArrayList<Integer> list, int amount,
                                                   String errorName, int lineInd) {
        if (list.isEmpty()) {
            return;
        }
        for (int ind : list) {
            if (ind >= amount) {
                throw new ObjReaderException("Polygon " + errorName + " out of range.", lineInd);
            }
        }
    }

	public static Polygon parseFace(final ArrayList<String> wordsInLineWithoutToken, int lineInd,
                                    int vertAmount, int textVertAmount, int normalAmount) {
		ArrayList<Integer> onePolygonVertexIndices = new ArrayList<Integer>();
		ArrayList<Integer> onePolygonTextureVertexIndices = new ArrayList<Integer>();
		ArrayList<Integer> onePolygonNormalIndices = new ArrayList<Integer>();

		for (String s : wordsInLineWithoutToken) {
			parseFaceWord(s, onePolygonVertexIndices, onePolygonTextureVertexIndices, onePolygonNormalIndices, lineInd,
                    vertAmount, textVertAmount, normalAmount);
		}

		Polygon result = new Polygon();
        if (onePolygonNormalIndices.size() < onePolygonVertexIndices.size()) {
            throw new ObjReaderException("Too few normal indices.", lineInd);
        }
		result.setVertexIndices(onePolygonVertexIndices);
		result.setTextureVertexIndices(onePolygonTextureVertexIndices);
		result.setNormalIndices(onePolygonNormalIndices);
		return result;
	}

	public static void parseFaceWord(
			String wordInLine, // 1/2/4
			ArrayList<Integer> onePolygonVertexIndices,
			ArrayList<Integer> onePolygonTextureVertexIndices,
			ArrayList<Integer> onePolygonNormalIndices,
			int lineInd,
            int vertAmount, int textVertAmount, int normalAmount) {

        ArrayList<String> wordIndices = new ArrayList<>(Arrays.asList(wordInLine.split("/")));
        int thisInd;
        try {
            thisInd = normalizeStringIndexIfNeg(vertAmount, wordIndices.getFirst(), lineInd, "vertex");
            wordIndices.removeFirst();
            onePolygonVertexIndices.add(thisInd - 1);

            thisInd = normalizeStringIndexIfNeg(textVertAmount, wordIndices.getFirst(), lineInd, "texture vertex");
            wordIndices.removeFirst();
            onePolygonTextureVertexIndices.add(thisInd - 1);
        } catch (java.util.NoSuchElementException e) {
            throw new ObjReaderException("Too few arguments.", lineInd);
        }
        if (!wordIndices.isEmpty()) {
            thisInd = normalizeStringIndexIfNeg(normalAmount, wordIndices.getFirst(), lineInd, "normal");
            wordIndices.removeFirst();
            onePolygonNormalIndices.add(thisInd - 1);
        }
        if (!wordIndices.isEmpty()) {
            throw new ObjReaderException("Too many arguments.", lineInd);
        }
	}

    public static int normalizeStringIndexIfNeg(int amount, String indexStr, int lineInd, String errName) {
        checkEmptyString(indexStr, errName, lineInd);
        int resultIndex;
        try {
            resultIndex = Integer.parseInt(indexStr);
        } catch(NumberFormatException e) {
            throw new ObjReaderException("Failed to parse int value.", lineInd);
        }
        if (resultIndex < 0) {
            resultIndex += amount + 1;
            if (resultIndex < 1) {
                throw new ObjReaderException(errName + " negative index out of bounds.", lineInd);
            }
        }
        return resultIndex;
    }

    public static void checkEmptyString(String str, String errName, int lineInd) {
        if (str.isEmpty()) {
            throw new ObjReaderException(errName + " index is missing.", lineInd);
        }
    }
}
