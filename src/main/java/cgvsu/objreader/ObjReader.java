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
				// Для структур типа вершин методы написаны так, чтобы ничего не знать о внешней среде.
				// Они принимают только то, что им нужно для работы, а возвращают только то, что могут создать.
				// Исключение - индекс строки. Он прокидывается, чтобы выводить сообщение об ошибке.
				// Могло быть иначе. Например, метод parseVertex мог вместо возвращения вершины принимать вектор вершин
				// модели или сам класс модели, работать с ним.
				// Но такой подход может привести к большему количеству ошибок в коде. Например, в нем что-то может
				// тайно сделаться с классом модели.
				// А еще это портит читаемость
				// И не стоит забывать про тесты. Чем проще вам задать данные для теста, проверить, что метод рабочий,
				// тем лучше.
				case OBJ_VERTEX_TOKEN -> result.vertices.add(parseVertex(wordsInLine, lineInd));
				case OBJ_TEXTURE_TOKEN -> result.textureVertices.add(parseTextureVertex(wordsInLine, lineInd));
				case OBJ_NORMAL_TOKEN -> result.normals.add(parseNormal(wordsInLine, lineInd));
				case OBJ_FACE_TOKEN -> {
                    result.polygons.add(parseFace(wordsInLine, lineInd));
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

	// Всем методам кроме основного я поставил модификатор доступа protected, чтобы обращаться к ним в тестах
	protected static Vector3f parseVertex(final ArrayList<String> wordsInLineWithoutToken, int lineInd) {
        Vector3f v = new Vector3f();
        tryToParseInVector(v, wordsInLineWithoutToken, 3, lineInd, "vertex");
        return v;
	}

	protected static Vector2f parseTextureVertex(final ArrayList<String> wordsInLineWithoutToken, int lineInd) {
		Vector2f v = new Vector2f();
        tryToParseInVector(v, wordsInLineWithoutToken, 2, lineInd, "texture vertex");
        return v;
	}

	protected static Vector3f parseNormal(final ArrayList<String> wordsInLineWithoutToken, int lineInd) {
		Vector3f v = new Vector3f();
        tryToParseInVector(new Vector3f(), wordsInLineWithoutToken, 3, lineInd, "normal");
        return v;
	}

    // возможно задумка плохая((
    private static void tryToParseInVector(Vector vec, ArrayList<String> wordsInLine, int vecDim, int lineInd, String errName) {
        ArrayList<Float> listForVector = new ArrayList<>();
        for (int i = 0; i < vecDim; i++) {
            try {
                listForVector.add(Float.parseFloat(wordsInLine.get(i)));
            } catch (NumberFormatException e) {
                throw new ObjReaderException("Failed to parse float value.", lineInd);
            } catch (IndexOutOfBoundsException e) {
                throw new ObjReaderException("Too few " + errName + " arguments.", lineInd);
            }
        }
        if (!wordsInLine.isEmpty()) {
            throw  new ObjReaderException("Too many " + errName + " arguments", lineInd);
        }
        vec = vecDim == 2 ? new Vector2f(listForVector) : new Vector3f(listForVector);
    }

    private static void checkIndicesInListAndThrow(ArrayList<Integer> list, int amount,
                                                   String errorName, int lineInd) {
        if (list.isEmpty()) {
            return;
        }
        for (int ind : list) {
            if (ind >= amount) {
                throw new ObjReaderException("Polygon " + errorName + " out of range", lineInd);
            }
        }
    }

	protected static Polygon parseFace(final ArrayList<String> wordsInLineWithoutToken, int lineInd) {
		ArrayList<Integer> onePolygonVertexIndices = new ArrayList<Integer>();
		ArrayList<Integer> onePolygonTextureVertexIndices = new ArrayList<Integer>();
		ArrayList<Integer> onePolygonNormalIndices = new ArrayList<Integer>();

		for (String s : wordsInLineWithoutToken) {
			parseFaceWord(s, onePolygonVertexIndices, onePolygonTextureVertexIndices, onePolygonNormalIndices, lineInd);
		}

		Polygon result = new Polygon();
		result.setVertexIndices(onePolygonVertexIndices);
		result.setTextureVertexIndices(onePolygonTextureVertexIndices);
		result.setNormalIndices(onePolygonNormalIndices);
		return result;
	}

	// Обратите внимание, что для чтения полигонов я выделил еще один вспомогательный метод.
	// Это бывает очень полезно и с точки зрения структурирования алгоритма в голове, и с точки зрения тестирования.
	// В радикальных случаях не бойтесь выносить в отдельные методы и тестировать код из одной-двух строчек.
	protected static void parseFaceWord(
			String wordInLine,
			ArrayList<Integer> onePolygonVertexIndices,
			ArrayList<Integer> onePolygonTextureVertexIndices,
			ArrayList<Integer> onePolygonNormalIndices,
			int lineInd) {
		try {
			String[] wordIndices = wordInLine.split("/");
			switch (wordIndices.length) {
				case 1 -> {
					onePolygonVertexIndices.add(Integer.parseInt(wordIndices[0]) - 1);
				}
				case 2 -> {
                    checkEmptyString(wordIndices[1], lineInd);
					onePolygonVertexIndices.add(Integer.parseInt(wordIndices[0]) - 1);
					onePolygonTextureVertexIndices.add(Integer.parseInt(wordIndices[1]) - 1);
				}
				case 3 -> {
                    checkEmptyString(wordIndices[1], lineInd);
                    onePolygonVertexIndices.add(Integer.parseInt(wordIndices[0]) - 1);
                    onePolygonTextureVertexIndices.add(Integer.parseInt(wordIndices[1]) - 1);
                    onePolygonNormalIndices.add(Integer.parseInt(wordIndices[2]) - 1);
				}
				default -> {
					throw new ObjReaderException("Invalid element size.", lineInd);
				}
			}

		} catch(NumberFormatException e) {
			throw new ObjReaderException("Failed to parse int value.", lineInd);

		} catch(IndexOutOfBoundsException e) {
			throw new ObjReaderException("Too few arguments.", lineInd);
		}
	}

    private static void checkEmptyString(String str, int lineInd) {
        if (str.isEmpty()) {
            throw new ObjReaderException("Texture vertex is missing.", lineInd);
        }
    }
}
