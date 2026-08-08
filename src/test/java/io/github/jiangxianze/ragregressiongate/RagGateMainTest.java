package io.github.jiangxianze.ragregressiongate;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class RagGateMainTest {

    @TempDir
    Path temp;

    @Test
    void returnsTwoAndWritesReportForRegression() throws Exception {
        Path output = temp.resolve("report.sarif");

        int exit = new CommandLine(new RagGateMain()).execute(
                "--suite", RagGateFilesTest.fixture("suite.yml").toString(),
                "--baseline", RagGateFilesTest.fixture("baseline.json").toString(),
                "--candidate", RagGateFilesTest.fixture("candidate.json").toString(),
                "--format", "SARIF",
                "--output", output.toString());

        assertThat(exit).isEqualTo(2);
        assertThat(Files.readString(output)).contains("RAG001", "2.1.0");
    }

    @Test
    void returnsZeroForIdenticalRuns() {
        int exit = new CommandLine(new RagGateMain()).execute(
                "--suite", RagGateFilesTest.fixture("suite.yml").toString(),
                "--baseline", RagGateFilesTest.fixture("baseline.json").toString(),
                "--candidate", RagGateFilesTest.fixture("baseline.json").toString());

        assertThat(exit).isZero();
    }
}
