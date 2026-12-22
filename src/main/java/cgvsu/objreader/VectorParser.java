package cgvsu.objreader;

import cgvsu.math.Vector;
import cgvsu.math.Vector2f;
import cgvsu.math.Vector3f;

import java.util.ArrayList;
import java.util.List;

class VectorParser {

    private final int lineInd;

    VectorParser(int lineInd) {
        this.lineInd = lineInd;
    }

    Vector3f parseVertex(List<String> words) {
        Vector3f vector = new Vector3f();
        parseInto(vector, words, 3, "vertex");
        return vector;
    }

    Vector2f parseTextureVertex(List<String> words) {

        if (words.size() == 3) {
            parseFloat(words.get(2)); // проверяем, что это число
            words = words.subList(0, 2);
        }
        Vector2f vector = new Vector2f();
        parseInto(vector, words, 2, "texture vertex");
        return vector;
    }

    Vector3f parseNormal(List<String> words) {
        Vector3f vector = new Vector3f();
        parseInto(vector, words, 3, "normal");
        return vector;
    }

    private void parseInto(Vector vector, List<String> words, int dimension, String name) {
        if (words.size() < dimension) {
            throw new ObjReaderException("Too few " + name + " arguments.", lineInd);
        }
        if (words.size() > dimension) {
            throw new ObjReaderException("Too many " + name + " arguments.", lineInd);
        }
        ArrayList<Float> coordinates = new ArrayList<>();
        for (String word : words) {
            coordinates.add(parseFloat(word));
        }
        vector.setCoordinatesFromList(coordinates);
    }

    private float parseFloat(String word) {
        try {
            return Float.parseFloat(word);
        } catch (NumberFormatException e) {
            throw new ObjReaderException("Failed to parse float value.", lineInd);
        }
    }
}
