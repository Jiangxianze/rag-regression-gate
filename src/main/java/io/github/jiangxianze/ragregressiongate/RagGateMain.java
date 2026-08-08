package io.github.jiangxianze.ragregressiongate;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.concurrent.Callable;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(
        name = "rag-regression-gate",
        mixinStandardHelpOptions = true,
        version = "RAG Regression Gate 0.1.0",
        description = "Compare deterministic retrieval runs and fail on regressions.")
public final class RagGateMain implements Callable<Integer> {

    @Option(names = "--suite", required = true, description = "Golden suite YAML")
    private Path suite;

    @Option(names = "--baseline", required = true, description = "Baseline retrieval run JSON")
    private Path baseline;

    @Option(names = "--candidate", required = true, description = "Candidate retrieval run JSON")
    private Path candidate;

    @Option(names = "--format", defaultValue = "text", description = "text, json, or sarif")
    private String format;

    @Option(names = "--output", description = "Write report to this file instead of stdout")
    private Path output;

    @Override
    public Integer call() throws Exception {
        GoldenSuite goldenSuite = RagGateFiles.readSuite(suite);
        RetrievalRun baselineRun = RagGateFiles.readRun(baseline);
        RetrievalRun candidateRun = RagGateFiles.readRun(candidate);
        RegressionReport report = new RegressionEvaluator().evaluate(goldenSuite, baselineRun, candidateRun);
        ReportFormat reportFormat = ReportFormat.valueOf(format.toUpperCase(Locale.ROOT));
        String rendered = ReportRenderer.render(report, reportFormat);
        if (output == null) {
            System.out.print(rendered);
        } else {
            Path parent = output.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(output, rendered, StandardCharsets.UTF_8);
        }
        return report.passed() ? 0 : 2;
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new RagGateMain()).execute(args);
        System.exit(exitCode);
    }
}
