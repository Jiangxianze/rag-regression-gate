# Security Policy

## Supported versions

Security fixes are applied to the latest release and `main`.

## Reporting

Please use GitHub private vulnerability reporting rather than a public issue.

RAG Regression Gate is read-only: it consumes suite and run files, and its Spring AI adapter only calls `similaritySearch`. Keep production credentials outside committed fixtures and remove sensitive document text from captured runs.
