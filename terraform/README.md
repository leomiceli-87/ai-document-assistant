# Terraform

Infrastructure as code is intentionally documented but not coupled to a specific cloud account.

A production module can provision:

- A managed PostgreSQL service with pgvector support.
- Object storage for original PDFs.
- A container registry and managed container runtime.
- Secret management for database credentials, JWT keys, and AI provider keys.
- Private networking, TLS ingress, logs, metrics, alerts, and backups.

No deployable Terraform resources are included yet because provider, region, networking, domain, and cost constraints are deployment-specific. The application itself is cloud-neutral and configured entirely through environment variables.
