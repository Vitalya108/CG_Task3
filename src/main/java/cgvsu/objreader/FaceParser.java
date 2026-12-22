package cgvsu.objreader;

import cgvsu.model.Polygon;

import java.util.ArrayList;
import java.util.List;

// Один объект разбирает одну строку "f"
class FaceParser {

    private final int lineInd;
    private final int vertexCount;
    private final int textureCount;
    private final int normalCount;

    private final ArrayList<Integer> vertexIndices = new ArrayList<>();
    private final ArrayList<Integer> textureIndices = new ArrayList<>();
    private final ArrayList<Integer> normalIndices = new ArrayList<>();

    FaceParser(int lineInd, int vertexCount, int textureCount, int normalCount) {
        this.lineInd = lineInd;
        this.vertexCount = vertexCount;
        this.textureCount = textureCount;
        this.normalCount = normalCount;
    }

    Polygon parse(List<String> words) {
        for (String word : words) {
            parseWord(word);
        }
        checkSizes();

        Polygon polygon = new Polygon();
        polygon.setVertexIndices(vertexIndices);
        polygon.setTextureVertexIndices(textureIndices);
        polygon.setNormalIndices(normalIndices);
        return polygon;
    }

    void parseWord(String word) {
        String[] parts = word.split("/", -1);

        if (parts[0].isEmpty()) {
            throw error("vertex index is missing.");
        }
        addIndex(vertexIndices, parts[0], vertexCount, "vertex");

        if (parts.length >= 2) {
            if (!parts[1].isEmpty()) {
                addIndex(textureIndices, parts[1], textureCount, "texture vertex");
            } else if (parts.length == 2) {
                throw error("texture vertex index is missing.");
            }
        }
        if (parts.length >= 3) {
            if (parts[2].isEmpty()) {
                throw error("normal index is missing.");
            }
            addIndex(normalIndices, parts[2], normalCount, "normal");
        }
        if (parts.length > 3) {
            throw error("Too many arguments.");
        }
    }

    int normalizeIndex(String word, int count, String name) {
        int index;
        try {
            index = Integer.parseInt(word);
        } catch (NumberFormatException e) {
            throw error("Failed to parse int value.");
        }
        if (index == 0) {
            throw error(name + " index 0 is invalid, indices start from 1.");
        }
        if (index < 0) {
            index += count + 1;
            if (index < 1) {
                throw error(name + " negative index out of bounds.");
            }
        }
        return index;
    }

    List<Integer> getVertexIndices() {
        return vertexIndices;
    }

    List<Integer> getTextureIndices() {
        return textureIndices;
    }

    List<Integer> getNormalIndices() {
        return normalIndices;
    }

    private void addIndex(List<Integer> indices, String word, int count, String name) {
        indices.add(normalizeIndex(word, count, name) - 1);
    }

    private void checkSizes() {
        if (!textureIndices.isEmpty() && textureIndices.size() != vertexIndices.size()) {
            throw error("Wrong number of texture indices.");
        }
        if (!normalIndices.isEmpty() && normalIndices.size() != vertexIndices.size()) {
            throw error("Wrong number of normal indices.");
        }
        if (vertexIndices.size() < 3) {
            throw error("Polygon must have at least 3 vertices.");
        }
    }

    private ObjReaderException error(String message) {
        return new ObjReaderException(message, lineInd);
    }
}
