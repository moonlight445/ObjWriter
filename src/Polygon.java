import java.util.ArrayList;
import java.util.List;

public class Polygon {
    private final List<Integer> vertexIndices = new ArrayList<>();
    private final List<Integer> textureVertexIndices = new ArrayList<>();
    private final List<Integer> normalIndices = new ArrayList<>();

    public List<Integer> getVertexIndices() { return vertexIndices; }
    public List<Integer> getTextureVertexIndices() { return textureVertexIndices; }
    public List<Integer> getNormalIndices() { return normalIndices; }
}
