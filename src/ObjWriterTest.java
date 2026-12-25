import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class ObjWriterTest {

    private ModelWriter writer;

    @BeforeEach
    void setUp() {
        writer = new ObjWriter();
    }

    @Test
    void testWriteNullModelThrowsException() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        assertThrows(IllegalArgumentException.class, () -> writer.write(null, out));
    }

    @Test
    void testWriteNullStreamThrowsException() {
        Model model = new Model();
        assertThrows(IllegalArgumentException.class, () -> writer.write(model, (OutputStream) null));
    }

    @Test
    void testWriteVerticesTextureAndNormals() throws IOException {
        Model model = new Model();
        model.getVertices().add(new Vector3f(1.5f, -2.0f, 3.25f));
        model.getTextureVertices().add(new Vector2f(0.5f, 0.75f));
        model.getNormals().add(new Vector3f(0.0f, 1.0f, 0.0f));

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        writer.write(model, out);

        String result = out.toString(StandardCharsets.UTF_8);
        String expected = String.join(System.lineSeparator(),
                "v 1.500000 -2.000000 3.250000",
                "vt 0.500000 0.750000",
                "vn 0.000000 1.000000 0.000000"
        ) + System.lineSeparator();

        assertEquals(expected, result);
    }

    @Test
    void testWritePolygonFormats() throws IOException {
        Model model = new Model();

        // 1. Только вершины (v)
        Polygon p1 = new Polygon();
        p1.getVertexIndices().addAll(Arrays.asList(0, 1, 2));

        // 2. Вершины и текстуры (v/vt)
        Polygon p2 = new Polygon();
        p2.getVertexIndices().addAll(Arrays.asList(0, 1, 2));
        p2.getTextureVertexIndices().addAll(Arrays.asList(0, 1, 2));

        // 3. Вершины и нормали (v//vn)
        Polygon p3 = new Polygon();
        p3.getVertexIndices().addAll(Arrays.asList(0, 1, 2));
        p3.getNormalIndices().addAll(Arrays.asList(0, 0, 0));

        // 4. Все вместе (v/vt/vn)
        Polygon p4 = new Polygon();
        p4.getVertexIndices().addAll(Arrays.asList(0, 1, 2));
        p4.getTextureVertexIndices().addAll(Arrays.asList(0, 1, 2));
        p4.getNormalIndices().addAll(Arrays.asList(0, 0, 0));

        model.getPolygons().addAll(Arrays.asList(p1, p2, p3, p4));

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        writer.write(model, out);

        String result = out.toString(StandardCharsets.UTF_8);
        String expected = String.join(System.lineSeparator(),
                "f 1 2 3",
                "f 1/1 2/2 3/3",
                "f 1//1 2//1 3//1",
                "f 1/1/1 2/2/1 3/3/1"
        ) + System.lineSeparator();

        assertEquals(expected, result);
    }

    @Test
    void testEmptyPolygonIsSkipped() throws IOException {
        Model model = new Model();
        model.getPolygons().add(new Polygon());

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        writer.write(model, out);

        assertEquals("", out.toString(StandardCharsets.UTF_8));
    }

    @Test
    void testMismatchedTextureIndicesThrowException() {
        Model model = new Model();
        Polygon brokenPolygon = new Polygon();
        brokenPolygon.getVertexIndices().addAll(Arrays.asList(0, 1, 2));
        brokenPolygon.getTextureVertexIndices().add(0); // 3 вершины, но 1 текстурная координата
        model.getPolygons().add(brokenPolygon);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        assertThrows(IllegalArgumentException.class, () -> writer.write(model, out));
    }

    @Test
    void testMismatchedNormalIndicesThrowException() {
        Model model = new Model();
        Polygon brokenPolygon = new Polygon();
        brokenPolygon.getVertexIndices().addAll(Arrays.asList(0, 1, 2));
        brokenPolygon.getNormalIndices().add(0); // 3 вершины, но 1 нормаль
        model.getPolygons().add(brokenPolygon);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        assertThrows(IllegalArgumentException.class, () -> writer.write(model, out));
    }
}
