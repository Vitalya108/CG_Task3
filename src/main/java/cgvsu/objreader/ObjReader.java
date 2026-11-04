package cgvsu.objreader;

import cgvsu.math.Vector;
import cgvsu.math.Vector2f;
import cgvsu.math.Vector3f;
import cgvsu.model.Model;
import cgvsu.model.Polygon;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;

public class ObjReader {

	private static final String OBJ_VERTEX_TOKEN = "v";
	private static final String OBJ_TEXTURE_TOKEN = "vt";
	private static final String OBJ_NORMAL_TOKEN = "vn";
	private static final String OBJ_FACE_TOKEN = "f";

    public static Model readFromFile(String pathStr) {
        try {
            String content = Files.readString(Path.of(pathStr), StandardCharsets.UTF_8);
            return read(content);
        } catch (IOException e) {
            throw new ObjReaderException("Failed to read file: " + e.getMessage(), 0);
        }
    }

	public static Model read(String fileContent) {

        Model result = new Model();

        ArrayList<Integer> polygonLineIndices = new ArrayList<>();
		int lineInd = 0;
		Scanner scanner = new Scanner(fileContent);
		while (scanner.hasNextLine()) {

            ++lineInd;
            final String line = scanner.nextLine();
            final String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            ArrayList<String> wordsInLine = new ArrayList<>(Arrays.asList(trimmed.split("\\s+")));
            final String token = wordsInLine.remove(0);

			switch (token) {
				case OBJ_VERTEX_TOKEN -> result.vertices.add(parseVertex(wordsInLine, lineInd));
				case OBJ_TEXTURE_TOKEN -> result.textureVertices.add(parseTextureVertex(wordsInLine, lineInd));
				case OBJ_NORMAL_TOKEN -> result.normals.add(parseNormal(wordsInLine, lineInd));
				case OBJ_FACE_TOKEN -> {
                    result.polygons.add(parseFace(wordsInLine, lineInd,
                            result.vertices.size(), result.textureVertices.size(), result.normals.size()));
                    polygonLineIndices.add(lineInd);
                }
                default -> {}
//				default -> throw new ObjReaderException("Wrong OBJ token detected", lineInd);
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

        checkAttributesConsistency(result.polygons, polygonLineIndices);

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
        if (wordsInLine.size() < vecDim) {
            throw new ObjReaderException("Too few " + errName + " arguments.", lineInd);
        }
        if (wordsInLine.size() > vecDim) {
            throw new ObjReaderException("Too many " + errName + " arguments.", lineInd);
        }
        for (int i = 0; i < vecDim; i++) {
            try {
                listForVector.add(Float.parseFloat(wordsInLine.get(i)));
            } catch (NumberFormatException e) {
                throw new ObjReaderException("Failed to parse float value.", lineInd);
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
            if (ind < 0 || ind >= amount) {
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

        if (!onePolygonTextureVertexIndices.isEmpty()
                && onePolygonTextureVertexIndices.size() != onePolygonVertexIndices.size()) {
            throw new ObjReaderException("Wrong number of texture indices.", lineInd);
        }
        if (!onePolygonNormalIndices.isEmpty()
                && onePolygonNormalIndices.size() != onePolygonVertexIndices.size()) {
            throw new ObjReaderException("Wrong number of normal indices.", lineInd);
        }
        if (onePolygonVertexIndices.size() < 3) {
            throw new ObjReaderException("Polygon must have at least 3 vertices.", lineInd);
        }

		Polygon result = new Polygon();
		result.setVertexIndices(onePolygonVertexIndices);
		result.setTextureVertexIndices(onePolygonTextureVertexIndices);
		result.setNormalIndices(onePolygonNormalIndices);
		return result;
	}

	public static void parseFaceWord (
			String wordInLine, // 1/2/4
			ArrayList<Integer> onePolygonVertexIndices,
			ArrayList<Integer> onePolygonTextureVertexIndices,
			ArrayList<Integer> onePolygonNormalIndices,
			int lineInd,
            int vertAmount, int textVertAmount, int normalAmount) {

        String[] parts = wordInLine.split("/", -1);

        if (parts.length == 0 || parts[0].isEmpty()) {
            throw new ObjReaderException("vertex index is missing.", lineInd);
        }
        parseWordAndAddToList(onePolygonVertexIndices, parts[0], vertAmount, "vertex", lineInd);

        if (parts.length >= 2) {
            if (!parts[1].isEmpty()) {
                parseWordAndAddToList(onePolygonTextureVertexIndices, parts[1], textVertAmount, "texture vertex", lineInd);
            } else {
                if (parts.length == 2) {
                    throw new ObjReaderException("texture vertex index is missing.", lineInd);
                }
            }
        }

        if (parts.length >= 3) {
            if (!parts[2].isEmpty()) {
                parseWordAndAddToList(onePolygonNormalIndices, parts[2], normalAmount, "normal", lineInd);
            } else {
                throw new ObjReaderException("normal index is missing.", lineInd);
            }
        }
        if (parts.length > 3) {
            throw new ObjReaderException("Too many arguments.", lineInd);
        }

	}

    public static void parseWordAndAddToList(ArrayList<Integer> list, String curWord, int amount, String errName, int lineInd) {
        list.add(normalizeStringIndexIfNeg(amount, curWord, lineInd, errName) - 1);
    }

    public static int normalizeStringIndexIfNeg(int amount, String indexStr, int lineInd, String errName) {
        int resultIndex;
        try {
            resultIndex = Integer.parseInt(indexStr);
        } catch (NumberFormatException e) {
            throw new ObjReaderException("Failed to parse int value.", lineInd);
        }

        if (resultIndex == 0) {
            throw new ObjReaderException(errName + " index 0 is invalid, indices start from 1.", lineInd);
        }
        if (resultIndex < 0) {
            resultIndex += amount + 1;
            if (resultIndex < 1) {
                throw new ObjReaderException(errName + " negative index out of bounds.", lineInd);
            }
        }
        return resultIndex;
    }

    private static void checkAttributesConsistency(ArrayList<Polygon> polygons,
                                                   ArrayList<Integer> lines) {
        boolean hasTextures = !polygons.get(0).getTextureVertexIndices().isEmpty();
        boolean hasNormals = !polygons.get(0).getNormalIndices().isEmpty();

        for (int i = 1; i < polygons.size(); i++) {
            Polygon p = polygons.get(i);
            if (p.getTextureVertexIndices().isEmpty() == hasTextures) {
                throw new ObjReaderException(
                        "Some polygons have texture vertices and some do not.", lines.get(i));
            }
            if (p.getNormalIndices().isEmpty() == hasNormals) {
                throw new ObjReaderException(
                        "Some polygons have normals and some do not.", lines.get(i));
            }
        }
    }
}
