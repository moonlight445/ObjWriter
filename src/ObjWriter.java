import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

public class ObjWriter implements ModelWriter {

    @Override
    public void write(Model model, OutputStream outputStream) throws IOException {
        if (model == null) {
            throw new IllegalArgumentException("Модель не может быть null");
        }
        if (outputStream == null) {
            throw new IllegalArgumentException("Поток вывода не может быть null");
        }

        PrintWriter writer = new PrintWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8));
        writeVertices(writer, model.getVertices());
        writeTextureVertices(writer, model.getTextureVertices());
        writeNormals(writer, model.getNormals());
        writePolygons(writer, model.getPolygons());
        writer.flush();
    }

    protected void writeVertices(PrintWriter writer, List<Vector3f> vertices) {
        for (Vector3f v : vertices) {
            writer.printf(Locale.US, "v %.6f %.6f %.6f%n", v.getX(), v.getY(), v.getZ());
        }
    }

    protected void writeTextureVertices(PrintWriter writer, List<Vector2f> textureVertices) {
        for (Vector2f vt : textureVertices) {
            writer.printf(Locale.US, "vt %.6f %.6f%n", vt.getX(), vt.getY());
        }
    }

    protected void writeNormals(PrintWriter writer, List<Vector3f> normals) {
        for (Vector3f vn : normals) {
            writer.printf(Locale.US, "vn %.6f %.6f %.6f%n", vn.getX(), vn.getY(), vn.getZ());
        }
    }

    protected void writePolygons(PrintWriter writer, List<Polygon> polygons) {
        for (Polygon polygon : polygons) {
            List<Integer> vIndices = polygon.getVertexIndices();
            if (vIndices.isEmpty()) {
                continue;
            }

            List<Integer> vtIndices = polygon.getTextureVertexIndices();
            List<Integer> vnIndices = polygon.getNormalIndices();
            int vertexCount = vIndices.size();

            boolean hasTextures = !vtIndices.isEmpty();
            boolean hasNormals = !vnIndices.isEmpty();

            if (hasTextures && vtIndices.size() != vertexCount) {
                throw new IllegalArgumentException("Количество текстурных индексов не совпадает с количеством вершин");
            }
            if (hasNormals && vnIndices.size() != vertexCount) {
                throw new IllegalArgumentException("Количество индексов нормалей не совпадает с количеством вершин");
            }

            writer.print("f");
            for (int i = 0; i < vertexCount; i++) {
                int vIdx = vIndices.get(i) + 1;

                if (hasTextures && hasNormals) {
                    writer.printf(" %d/%d/%d", vIdx, vtIndices.get(i) + 1, vnIndices.get(i) + 1);
                } else if (hasTextures) {
                    writer.printf(" %d/%d", vIdx, vtIndices.get(i) + 1);
                } else if (hasNormals) {
                    writer.printf(" %d//%d", vIdx, vnIndices.get(i) + 1);
                } else {
                    writer.printf(" %d", vIdx);
                }
            }
            writer.println();
        }
    }
}
