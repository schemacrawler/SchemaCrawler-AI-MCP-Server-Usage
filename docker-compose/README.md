# SchemaCrawler AI MCP Server with Docker Compose

Run these commands from this folder. Docker Compose reads the `.env` file in this folder for database credentials.

| File | Purpose |
|---|---|
| `schemacrawler-mcpserver.yaml` | Start the SchemaCrawler AI MCP Server with the default configuration |
| `schemacrawler-mcpserver-adventureworks.yaml` | MCP server with an AdventureWorks (SQL Server) database |
| `schemacrawler-mcpserver-sakila.yaml` | MCP server with a Sakila (MySQL) database |
| `schemacrawler-mcpserver-from-snapshot.yaml` | MCP server using a serialized offline catalog snapshot |
| `schemacrawler-mcpserver-early-access-release.yaml` | MCP server using the early access release image (not committed) |
| `schemacrawler-mcpserver-local-test.yaml` | MCP server using a locally built image (not committed) |

## Usage

- Start: `docker compose -f schemacrawler-mcpserver.yaml up -d`
- Check health: <http://localhost:9292/health>
- Stop: `docker compose -f schemacrawler-mcpserver.yaml down -t0`
