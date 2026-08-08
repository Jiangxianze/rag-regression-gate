# Contributing

Contributions are welcome. Open an issue before adding a new metric or adapter so its semantics and deterministic behavior can be reviewed.

```bash
./mvnw -B -ntp clean verify
```

Metric changes must include formula tests, edge cases, an English explanation, and a matching Chinese explanation. New adapters must remain read-only by default.
