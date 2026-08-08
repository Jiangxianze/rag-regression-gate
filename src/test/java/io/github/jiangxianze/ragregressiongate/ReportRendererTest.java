package io.github.jiangxianze.ragregressiongate;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReportRendererTest {
    private RegressionReport report;

    @BeforeEach
    void setUp() throws Exception {
        GoldenSuite suite = RagGateFiles.readSuite(RagGateFilesTest.fixture("suite.yml"));
        RetrievalRun baseline = RagGateFiles.readRun(RagGateFilesTest.fixture("baseline.json"));
        RetrievalRun candidate = RagGateFiles.readRun(RagGateFilesTest.fixture("candidate.json"));
        report = new RegressionEvaluator().evaluate(suite, baseline, candidate);
    }

    @Test
    void rendersReviewFriendlyText() throws Exception {
        String text = ReportRenderer.render(report, ReportFormat.TEXT);

        assertThat(text).contains("FAIL RAG Regression Gate", "recall@k", "Retrieval changes", "policy-2026#exceptions");
    }

    @Test
    void rendersStructuredJson() throws Exception {
        JsonNode json = RagGateFiles.JSON.readTree(ReportRenderer.render(report, ReportFormat.JSON));

        assertThat(json.path("passed").asBoolean()).isFalse();
        assertThat(json.path("queries").isArray()).isTrue();
    }

    @Test
    void rendersValidSarifEnvelope() throws Exception {
        JsonNode sarif = RagGateFiles.JSON.readTree(ReportRenderer.render(report, ReportFormat.SARIF));

        assertThat(sarif.path("version").asText()).isEqualTo("2.1.0");
        assertThat(sarif.path("runs").get(0).path("results").size()).isGreaterThan(0);
    }
}
