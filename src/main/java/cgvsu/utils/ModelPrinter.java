package cgvsu.utils;

import cgvsu.math.Vector2f;
import cgvsu.math.Vector3f;
import cgvsu.model.Model;
import cgvsu.model.Polygon;

public class ModelPrinter {
    public Model model;

    public ModelPrinter(Model model) {
        this.model = model;
    }

    public void printVertices() {
        for (Vector3f v : model.vertices) {
            System.out.println(v.toString());
        }
    }

    public void printNormals() {
        for (Vector3f v : model.normals) {
            System.out.println(v.toString());
        }
    }

    public void printTextVertices() {
        for (Vector2f v : model.normals) {
            System.out.println(v.toString());
        }
    }

    public void printPolygons() {
        for (Polygon p : model.polygons) {
            System.out.println("pv: " + p.getVertexIndices().toString());
            System.out.println("ptv: " + p.getTextureVertexIndices().toString());
            System.out.println("pn: " + p.getNormalIndices().toString());
        }
    }
}
