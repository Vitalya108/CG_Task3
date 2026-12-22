package cgvsu.objreader;

import cgvsu.model.Model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ObjReader {

    private static final String OBJ_VERTEX_TOKEN = "v";
    private static final String OBJ_TEXTURE_TOKEN = "vt";
    private static final String OBJ_NORMAL_TOKEN = "vn";
    private static final String OBJ_FACE_TOKEN = "f";

    private final Model model = new Model();
    private final List<Integer> polygonLines = new ArrayList<>();
    private int lineInd = 0;

    private ObjReader() {
    }

    public static Model readFromFile(String pathStr) {
        try {
//            return read(Files.readString(Path.of(pathStr), StandardCharsets.UTF_8));
            byte[] bytes = Files.readAllBytes(Path.of(pathStr));
            return read(new String(bytes, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new ObjReaderException("Failed to read file: " + e.getMessage(), 0);
        }
    }

    public static Model read(String fileContent) {
        return new ObjReader().parse(fileContent);
    }

    private Model parse(String fileContent) {
        for (String line : fileContent.lines().toList()) {
            ++lineInd;
            parseLine(line.trim());
        }
        new ModelValidator().validate(model, polygonLines);
        return model;
    }

    private void parseLine(String line) {
        if (line.isEmpty()) {
            return;
        }
        List<String> words = new ArrayList<>(Arrays.asList(line.split("\\s+")));
        String token = words.remove(0);
        VectorParser vectorParser = new VectorParser(lineInd);

        switch (token) {
            case OBJ_VERTEX_TOKEN -> model.vertices.add(vectorParser.parseVertex(words));
            case OBJ_TEXTURE_TOKEN -> model.textureVertices.add(vectorParser.parseTextureVertex(words));
            case OBJ_NORMAL_TOKEN -> model.normals.add(vectorParser.parseNormal(words));
            case OBJ_FACE_TOKEN -> parseFace(words);
            default -> {
                // остальные токены OBJ пропускаются
            }
        }
    }

    private void parseFace(List<String> words) {
        FaceParser faceParser = new FaceParser(lineInd,
                model.vertices.size(), model.textureVertices.size(), model.normals.size());
        model.polygons.add(faceParser.parse(words));
        polygonLines.add(lineInd);
    }
}
