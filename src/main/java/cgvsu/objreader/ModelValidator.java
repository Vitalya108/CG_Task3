package cgvsu.objreader;

import cgvsu.model.Model;
import cgvsu.model.Polygon;

import java.util.List;

class ModelValidator {

    void validate(Model model, List<Integer> polygonLines) {
        if (model.vertices.isEmpty() || model.polygons.isEmpty()) {
            throw new ObjReaderException("The OBJ file contains 0 vertices/polygon", 0);
        }
        checkPolygonIndices(model, polygonLines);
        checkAttributesConsistency(model.polygons, polygonLines);
    }

    void checkIndices(List<Integer> indices, int amount, String name, int lineInd) {
        for (int index : indices) {
            if (index < 0 || index >= amount) {
                throw new ObjReaderException("Polygon " + name + " out of range.", lineInd);
            }
        }
    }

    private void checkPolygonIndices(Model model, List<Integer> polygonLines) {
        for (int i = 0; i < model.polygons.size(); i++) {
            Polygon polygon = model.polygons.get(i);
            int line = polygonLines.get(i);
            checkIndices(polygon.getVertexIndices(), model.vertices.size(), "vertex", line);
            checkIndices(polygon.getTextureVertexIndices(), model.textureVertices.size(),
                    "texture vertex", line);
            checkIndices(polygon.getNormalIndices(), model.normals.size(), "normal", line);
        }
    }

    private void checkAttributesConsistency(List<Polygon> polygons, List<Integer> polygonLines) {
        boolean hasTextures = !polygons.get(0).getTextureVertexIndices().isEmpty();
        boolean hasNormals = !polygons.get(0).getNormalIndices().isEmpty();

        for (int i = 1; i < polygons.size(); i++) {
            Polygon polygon = polygons.get(i);
            if (polygon.getTextureVertexIndices().isEmpty() == hasTextures) {
                throw new ObjReaderException(
                        "Some polygons have texture vertices and some do not.", polygonLines.get(i));
            }
            if (polygon.getNormalIndices().isEmpty() == hasNormals) {
                throw new ObjReaderException(
                        "Some polygons have normals and some do not.", polygonLines.get(i));
            }
        }
    }
}

