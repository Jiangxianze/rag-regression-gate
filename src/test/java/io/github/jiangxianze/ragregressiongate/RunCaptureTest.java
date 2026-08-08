package io.github.jiangxianze.ragregressiongate;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class RunCaptureTest {

    @Test
    void capturesEveryGoldenQueryThroughAdapter() throws Exception {
        GoldenSuite suite = RagGateFiles.readSuite(RagGateFilesTest.fixture("suite.yml"));

        RetrievalRun run = RunCapture.capture("candidate", suite, query -> new QueryResult(
                query.id(), 12, List.of(new RetrievedItem(query.id() + "#1", "document", 0.9))));

        assertThat(run.results()).hasSize(2);
        assertThat(run.result("refund-window").latencyMs()).isEqualTo(12);
    }
}
