import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        try {
            Model pyramid = new Model();

            // 5 вершин
            pyramid.getVertices().add(new Vector3f(0.0f, 0.0f, 0.0f));
            pyramid.getVertices().add(new Vector3f(1.0f, 0.0f, 0.0f));
            pyramid.getVertices().add(new Vector3f(1.0f, 0.0f, 1.0f));
            pyramid.getVertices().add(new Vector3f(0.0f, 0.0f, 1.0f));
            pyramid.getVertices().add(new Vector3f(0.5f, 1.0f, 0.5f));

            // Текстурные координаты
            pyramid.getTextureVertices().add(new Vector2f(0.0f, 0.0f));
            pyramid.getTextureVertices().add(new Vector2f(1.0f, 0.0f));
            pyramid.getTextureVertices().add(new Vector2f(0.5f, 1.0f));

            // Нормали
            pyramid.getNormals().add(new Vector3f(0.0f, -1.0f, 0.0f));
            pyramid.getNormals().add(new Vector3f(0.0f, 0.7f, -0.7f));

            // Основание
            Polygon base = new Polygon();
            base.getVertexIndices().addAll(Arrays.asList(0, 1, 2, 3));
            pyramid.getPolygons().add(base);

            // Передняя грань
            Polygon frontFace = new Polygon();
            frontFace.getVertexIndices().addAll(Arrays.asList(0, 1, 4));
            frontFace.getTextureVertexIndices().addAll(Arrays.asList(0, 1, 2));
            frontFace.getNormalIndices().addAll(Arrays.asList(1, 1, 1));
            pyramid.getPolygons().add(frontFace);

            // Остальные грани
            Polygon rightFace = new Polygon();
            rightFace.getVertexIndices().addAll(Arrays.asList(1, 2, 4));
            pyramid.getPolygons().add(rightFace);

            Polygon backFace = new Polygon();
            backFace.getVertexIndices().addAll(Arrays.asList(2, 3, 4));
            pyramid.getPolygons().add(backFace);

            Polygon leftFace = new Polygon();
            leftFace.getVertexIndices().addAll(Arrays.asList(3, 0, 4));
            pyramid.getPolygons().add(leftFace);

            // Используем полиморфизм через интерфейс ModelWriter
            ModelWriter writer = new ObjWriter();
            String outputFileName = "pyramid.obj";
            writer.write(pyramid, outputFileName);

            System.out.println("Файл " + outputFileName + " успешно создан!");
        } catch (Exception e) {
            System.err.println("Ошибка при записи файла: " + e.getMessage());
        }
    }
}
