package io.github.jiangxianze.ragregressiongate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import java.io.IOException;
import java.nio.file.Path;

public final class RagGateFiles {
    static final ObjectMapper JSON = new ObjectMapper().findAndRegisterModules();
    private static final ObjectMapper YAML = new ObjectMapper(new YAMLFactory()).findAndRegisterModules();

    private RagGateFiles() {
    }

    public static GoldenSuite readSuite(Path path) throws IOException {
        return YAML.readValue(path.toFile(), GoldenSuite.class);
    }

    public static RetrievalRun readRun(Path path) throws IOException {
        return JSON.readValue(path.toFile(), RetrievalRun.class);
    }

    public static void writeRun(Path path, RetrievalRun run) throws IOException {
        JSON.writerWithDefaultPrettyPrinter().writeValue(path.toFile(), run);
    }
}
