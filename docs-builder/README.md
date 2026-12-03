# Docs Builder

This Maven project generates `docs/tools.md`, a Markdown reference of the SchemaCrawler AI MCP Server's tools and resources. It reads the tool registry and the MCP annotations from the `SchemaCrawler-AI` jars, so it needs no database. The repository root is intentionally not a Maven project; always pass `-f docs-builder/pom.xml`.

The release workflow, `.github/workflows/release.yml`, runs this on every `v*` tag and commits `docs/tools.md` to `main` when it changed. Do not edit `docs/tools.md` by hand.

## Run it locally

Build and install the latest `SchemaCrawler-AI` into your local Maven repository first. Run this in the `SchemaCrawler-AI` checkout:

```bash
mvn -DskipTests clean install
```

Then, from the root of this repository, run the tests and generate the file:

```bash
mvn -f docs-builder/pom.xml clean test exec:java
```

This writes `docs/tools.md`. The generator fails, naming the tool, when `SchemaCrawler-AI` gains an annotation-defined tool that is not classified for live connection use in `McpToolDocsGenerator`.
