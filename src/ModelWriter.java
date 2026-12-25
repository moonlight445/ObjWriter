import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public interface ModelWriter {

    void write(Model model, OutputStream outputStream) throws IOException;

    default void write(Model model, File file) throws IOException {
        if (file == null) {
            throw new IllegalArgumentException("Файл не может быть null");
        }
        try (OutputStream out = new FileOutputStream(file)) {
            write(model, out);
        }
    }

    default void write(Model model, String filePath) throws IOException {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("Путь к файлу не может быть пустым");
        }
        write(model, new File(filePath));
    }
}
