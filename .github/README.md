<!-- markdownlint-disable MD041 -->
**:star: Star it :arrow_heading_up: if you love it!**

[![Build](https://github.com/schemacrawler/SchemaCrawler-AI/actions/workflows/build-with-dependencies.yml/badge.svg)](https://github.com/schemacrawler/SchemaCrawler-AI/actions/workflows/build-with-dependencies.yml)
[![Docker Pulls](https://img.shields.io/docker/pulls/schemacrawler/schemacrawler-ai?color=FFDAB9)](https://hub.docker.com/r/schemacrawler/schemacrawler-ai/)
[![Docker MCP Pulls](https://img.shields.io/docker/pulls/mcp/schemacrawler-ai?color=FFDAB9)](https://hub.docker.com/r/mcp/schemacrawler-ai/)
![GitHub Repo stars](https://img.shields.io/github/stars/schemacrawler/schemacrawler?style=social)


# <img src="https://github.com/schemacrawler/SchemaCrawler-Usage/blob/98e442d9a957070d45e87109d5b32d7f17b62927/schemacrawler-website/src/site/resources/images/schemacrawler_logo.png?raw=true" height="100px" width="100px" valign="middle"/> SchemaCrawler AI MCP Server: Usage

> [!NOTE]  
> * Please see the [SchemaCrawler website](https://www.schemacrawler.com/) for more details.
> * The SchemaCrawler AI MCP Server is available at [schemacrawler/schemacrawler-ai](https://hub.docker.com/r/schemacrawler/schemacrawler-ai).

## About

SchemaCrawler is a free database schema discovery and comprehension tool. SchemaCrawler has a good mix of useful features for data governance. You can [search for database schema objects](https://www.schemacrawler.com/schemacrawler-grep.html) using regular expressions, and output the schema and data in a readable text format.

This is a bare project that acts as an MCP client for the [SchemaCrawler AI MCP Server](https://github.com/schemacrawler/SchemaCrawler-AI) for use in "Agent" mode. You can find documentation on how to use the server here.

> The SchemaCrawler AI MCP Server Docker image is available at [schemacrawler/schemacrawler-ai](https://hub.docker.com/r/schemacrawler/schemacrawler-ai).


## Prerequisites

1. Install supporting software
   - Docker
   - Docker Compose
   - Visual Studio Code
2. Read [Use MCP servers in VS Code](https://code.visualstudio.com/docs/copilot/chat/mcp-servers)
3. Clone this project, and open it in Visual Studio Code


## What is in this repository

| Folder | What you will find |
|---|---|
| [docs](docs) | The SchemaCrawler AI MCP Server documentation, in Markdown. Start with [getting started](docs/getting-started.md). |
| [docker-compose](docker-compose) | Docker Compose files to run the SchemaCrawler AI MCP Server against a range of databases. |
| [docs-builder](docs-builder) | For contributors: the Maven module that generates the tool documentation in `docs`. |
