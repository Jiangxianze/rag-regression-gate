package io.github.jiangxianze.ragregressiongate;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class RagGateFilesTest {

    @Test
    void readsGoldenYaml() throws Exception {
        GoldenSuite suite = RagGateFiles.readSuite(fixture("suite.yml"));

        assertThat(suite.suite()).isEqualTo("refund-policy");
        assertThat(suite.queries()).hasSize(2);
        assertThat(suite.queries().getFirst().requiredChunks()).hasSize(2);
        assertThat(suite.thresholds().minRecallAtK()).isEqualTo(0.90);
    }

    @Test
    void readsRetrievalRunJson() throws Exception {
        RetrievalRun run = RagGateFiles.readRun(fixture("baseline.json"));

        assertThat(run.name()).isEqualTo("main-2026-08-07");
        assertThat(run.result("refund-window").items()).hasSize(3);
        assertThat(run.result("missing").items()).isEmpty();
    }

    static Path fixture(String name) {
        return Path.of("src/test/resources/fixtures", name);
    }
}
