import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class FileDataStore {
    private final Path dataDirectory;

    public FileDataStore(String directoryName) {
        if (directoryName == null || directoryName.trim().isEmpty()) {
            throw new IllegalArgumentException("Data directory is required.");
        }
        this.dataDirectory = Paths.get(directoryName);
    }

    public List<String> readRecords(String fileName) throws IOException {
        Path file = resolve(fileName);
        if (!Files.exists(file)) {
            return new ArrayList<String>();
        }
        return Files.readAllLines(file, StandardCharsets.UTF_8);
    }

    public void writeRecords(String fileName, List<String> records) throws IOException {
        Files.createDirectories(dataDirectory);
        Files.write(resolve(fileName), records, StandardCharsets.UTF_8);
    }

    private Path resolve(String fileName) {
        return dataDirectory.resolve(fileName);
    }
}
