<!-- Generated from SchemaCrawler AI MCP Server code. Do not edit by hand. -->

# SchemaCrawler AI MCP Server Tools and Resources

## Tools

### `about_database`

**Title:** Show database server information

Start here. Provides database environment and server configuration metadata, including engine type and version, collation, encoding, parameters, capabilities, and platform details. Also reports database identity, including alias, product, and server fingerprint. May also list the most used terms in object names, to help build name patterns for `list` and `list_members_of_tables`.

- **Idempotent:** Yes
- **Requires live connection:** No

This takes no parameters.

### `describe_er_relationships`

**Title:** Describe relationships in the ER model

Generates detailed documentation for relationships in the ER model, including 1..1, 1..M, M..N and optional relationships. Supports regular expression based relationship name filtering to optimize tool performance. Returns conceptual ER-model relationships. For raw physical schema details such as columns, constraints, and DDL, use `describe_tables`. Returns data as a JSON object.

- **Idempotent:** Yes
- **Requires live connection:** No

| Parameter | Type | Required | Description | Allowed values |
|-----------|------|----------|-------------|----------------|
| `relationship_name` | string | No | Name of a relationship (or relationships) to describe from the ER model. May be specified as a regular expression, matching the fully qualified relationship name (including the schema). Try not to match all relationships, but instead use a regular expression to match a subset or a single relationship, since otherwise results may be large. If not specified, all relationships are returned. |  |
| `cardinality` | string | No | Indicates the types of relationships to return - for example, 1..1, 1..M, M..N and optional relationships. Defaults to all types of relationships. | `ALL`, `ZERO_ONE`, `ZERO_MANY`, `ONE_ONE`, `ONE_MANY`, `MANY_MANY` |

### `describe_routines`

**Title:** Describe stored procedures and functions

Generates detailed documentation for database routines (stored procedures and functions), including parameter metadata (input/ output parameters, data types, default values), return types, dependencies (on tables, views, or other routines), and full DDL definitions. Supports regular expression based routine name filtering and configurable detail levels to optimize tool performance. Returns data as a JSON object.

- **Idempotent:** Yes
- **Requires live connection:** No

| Parameter | Type | Required | Description | Allowed values |
|-----------|------|----------|-------------|----------------|
| `routine_name` | string | No | Name of database routine (stored procedure or function) to describe. May be specified as a regular expression matching the fully qualified stored procedure or function names (including the schema). Try not to match all routines, but instead use a regular expression to match a subset, since otherwise results may be large. |  |
| `description_scope` | array of string | No | Indicates what details of the database stored procedure or function to return - parameters (including return types), attributes, and routine definition. Parameters, return types, and remarks or comments are always returned. |  |

### `describe_tables`

**Title:** Describe tables and views

Generates detailed documentation for database tables and views, including column definitions (names, data types, constraints, nullability), primary and foreign key relationships, index and trigger information, table attributes, and complete DDL definitions. Supports regular expression based table name filtering and configurable detail levels to optimize tool performance. Includes entity type information, such as whether the table is a strong or weak entity, a sub-entity, or a bridge-table. For relationship cardinality and other ER relationship concepts, use `describe_er_relationships`. Returns data as a JSON object.

- **Idempotent:** Yes
- **Requires live connection:** No

| Parameter | Type | Required | Description | Allowed values |
|-----------|------|----------|-------------|----------------|
| `table_name` | string | No | Name of database table or view to describe. May be specified as a regular expression, matching the fully qualified table name (including the schema). Try not to match all tables, but instead use a regular expression to match a subset or match a single table, since otherwise results may be large. |  |
| `description_scope` | array of string | No | Indicates what details of the database table or view to return - columns, primary key, foreign keys, indexes, triggers, attributes, terms, and table definition. Also returns which objects reference a given table as "used by objects". Terms are the most widely used words in the names of the table and the objects it contains, with the number of objects in the database that use each word. Columns, primary keys, foreign key references to other tables, and remarks or comments are always returned by default. The other details can be requested. The results could be large. |  |

### `detect_clusters`

**Title:** Detect table clusters

Detects table clusters - also known as communities, cliques, modules, or subsystems - of tightly related tables and views, based on how they are connected by foreign keys and other relationships. Use this tool to discover system domains, bounded contexts, or functional areas within a database schema, without having to know table names in advance. Table clusters can be filtered by a regular expression matching any member's fully qualified name. Each table cluster includes the full names of its member tables and views, and the anchor table (its most important, or representative, member).

- **Idempotent:** Yes
- **Requires live connection:** No

| Parameter | Type | Required | Description | Allowed values |
|-----------|------|----------|-------------|----------------|
| `table_name` | string | No | Name of a database table or view used to select table clusters. A table cluster is returned when any member matches. May be specified as a regular expression, matching the fully qualified table name (including the schema). Try not to match all tables, but instead use a regular expression to match a subset or match a single table, since otherwise results may be large. |  |
| `max_clusters` | integer | No | Maximum number of table clusters to return. Defaults to 5. -1 returns all matching table clusters without limiting. |  |
| `max_cluster_size` | integer | No | Maximum number of member tables and views to include per table cluster. Defaults to 5. -1 returns all members without limiting. |  |

### `diagram`

**Title:** Generate database diagram

Generates a database diagram in the specified format.

- **Idempotent:** Yes
- **Requires live connection:** Yes

| Parameter | Type | Required | Description | Allowed values |
|-----------|------|----------|-------------|----------------|
| `table_name` | string | No | Name of database table or view to describe. May be specified as a regular expression, matching the fully qualified table name (including the schema). Try not to match all tables, but instead use a regular expression to match a subset or match a single table, since otherwise results may be large. |  |
| `include_child_tables` | boolean | No | If true, also include child (or dependent) tables for the selected tables. |  |
| `include_referenced_tables` | boolean | No | If true, also include tables that are referenced by the selected tables. (These are sometimes known as parent tables.) |  |
| `diagram_type` | string | Yes | Indicates database schema diagram format - Graphviz DOT format, PlantUML, Mermaid or DBML from dbdiagram.io. | `PLANTUML`, `MERMAID`, `DBML`, `QUICKDBD`, `GRAPHVIZ` |

### `lint`

**Title:** Validate database schema

Analyzes and validates database schema structure and design. Detects missing or redundant indexes, foreign keys without supporting indexes, and unique indexes with nullable columns. Checks data type consistency across similarly named columns, validates key patterns, and enforces naming conventions. Assesses design quality by inspecting documentation completeness, reserved word usage, and structural anomalies like single-column or all-nullable tables. Returns data as a JSON object.

- **Idempotent:** Yes
- **Requires live connection:** Yes

| Parameter | Type | Required | Description | Allowed values |
|-----------|------|----------|-------------|----------------|
| `table_name` | string | No | May be specified as a regular expression, matching the fully qualified table name (including the schema). Use an empty string if all tables are requested. If not specified, all tables will be processed, but the results could be large, and execution time may be longer. |  |

### `list`

**Title:** List database objects

Makes an inventory of database schema objects such as tables, views, stored procedures, functions, sequences, synonyms, and more. This is an essential starting point for database exploration, database asset management, and schema analysis. The tool supports object type filtering and pattern-based searching. Use `list_members_of_tables` instead when you need columns, indexes, foreign keys, or triggers belonging to one or more tables. Use `about_database` to see the most used terms in object names, which help build name patterns. Returns JSON data.

- **Idempotent:** Yes
- **Requires live connection:** No

| Parameter | Type | Required | Description | Allowed values |
|-----------|------|----------|-------------|----------------|
| `database_object_type` | string | No | Type of database object to list, like tables (including views), routines (that is, stored procedures and functions), schemas (that is, databases or catalogs), sequences, or synonyms. If the parameter is not provided, all database objects are listed. | `ALL`, `SCHEMAS`, `TABLES`, `ROUTINES`, `SEQUENCES`, `SYNONYMS` |
| `database_object_name` | string | No | Name of database object to list. Is a regular expression, matching the fully qualified database object name (including the schema). May match more than one database object. Use an empty string if all database objects are requested. |  |

### `list_members_of_tables`

**Title:** List members of one or more tables

Lists members belonging to one or more database tables across the schema, including columns, indexes, foreign keys, and triggers. Use this tool when you need members belonging to one or more tables, not when you need to discover tables or other schema objects; use `list` for that. Supports regular expression based table and member name filtering. For complete physical table details, use `describe_tables`. Use `about_database` to see the most used terms in object names, which help build name patterns. Returns JSON data.

- **Idempotent:** Yes
- **Requires live connection:** No

| Parameter | Type | Required | Description | Allowed values |
|-----------|------|----------|-------------|----------------|
| `member_type` | string | Yes | Type of table member to list, such as columns, indexes, foreign keys, or triggers. | `COLUMNS`, `INDEXES`, `FOREIGN_KEYS`, `TRIGGERS` |
| `member_name` | string | No | Name of table member (or members). May be a regular expression, matching the fully qualified member name (including the schema, table and member name). May match more than one member. Use an empty string if all members are requested. If not specified, all table members will be returned, but the results could be large. |  |
| `table_name` | string | No | Name of a database table (or tables) whose members are listed. May be a regular expression, matching the fully qualified table name (including the schema), in which case, multiple tables may be selected. Use an empty string if all tables are requested. If not specified, all tables will be returned, but the results could be large. |  |

### `mcp-server-health`

**Title:** Show SchemaCrawler AI MCP Server health

Gets the SchemaCrawler AI MCP Server version and uptime status.

- **Idempotent:** No
- **Requires live connection:** No

This takes no parameters.

### `table_importance`

**Title:** Report table and view importance

Returns schema graph importance metrics, composite scores, counts, and traits for tables and views to identify key entities and structural hubs. The entry for each table includes: 1) Importance score: composite integer (0-100) combining structural graph metrics (50%) and data-modeling attributes (50%) 2) Importance metrics: graph topology metrics including in-degree, out-degree, betweenness centrality, and "impact reachability count"(blast radius for changes to the table) 3) Table counts: Attribute column (columns with data values) count, total column_count, and foreign key, index, trigger, and row counts 4) Table traits: Entity model type (strong entity, weak entity, subtype, bridge table, non entity) and boolean flags for whether primary_keys, foreign keys, indexes, has triggers are present, and whether the table has data Returns data as a JSON object.

- **Idempotent:** Yes
- **Requires live connection:** No

| Parameter | Type | Required | Description | Allowed values |
|-----------|------|----------|-------------|----------------|
| `table_name` | string | No | Name of database table or view to report importance for. May be specified as a regular expression, matching the fully qualified table name (including the schema). Try not to match all tables, but instead use a regular expression to match a subset or match a single table, since otherwise results may be large. |  |
| `max_important_tables` | integer | No | Maximum number of tables to include in the report. Defaults to 5. Use -1 to return all matching tables. |  |

### `table_path`

**Title:** Find table dependency path

Finds the shortest forward dependency path from a source table or view to a target table or view in the schema graph. Requires source table name and target table name, each specified as a regular expression matching a fully qualified table or view name (each must resolve to exactly one match). Foreign-key relationships are preferred; implied associations (from column name matching) are used as a fallback. Searches are limited to 5 relationship hops by default; use `max_path_depth` to select another limit. A -1 value allows an unlimited search. Returns an ordered array of fully qualified table or view names representing the step-by-step dependency chain from source to target and a boolean flag indicating whether implied associations (implicit relationships) were required to complete the path. Returns a JSON object.

- **Idempotent:** Yes
- **Requires live connection:** No

| Parameter | Type | Required | Description | Allowed values |
|-----------|------|----------|-------------|----------------|
| `source_table_name` | string | Yes | Name of source database table or view for the dependency path. May be specified as a regular expression, matching the fully qualified table name (including the schema). Must match exactly one table or view. |  |
| `target_table_name` | string | Yes | Name of target database table or view for the dependency path. May be specified as a regular expression, matching the fully qualified table name (including the schema). Must match exactly one table or view. |  |
| `max_path_depth` | integer | No | Maximum number of relationship hops in the path. Defaults to 5. Use -1 for an unlimited path depth. |  |

### `table_sample`

**Title:** Sample table data

Profiles and samples table data by retrieving random rows for quick content analysis without full scans. Helps infer data patterns, validate types, and assess quality. Results vary per run (they are random picks) and offer insight for ETL, query design, and pipeline planning. Returns data as a JSON object.

- **Idempotent:** No
- **Requires live connection:** Yes

| Parameter | Type | Required | Description | Allowed values |
|-----------|------|----------|-------------|----------------|
| `table_name` | string | No | May be specified as a regular expression, matching the fully qualified table name (including the schema). Use an empty string if all tables are requested. If not specified, all tables will be processed, but the results could be large, and execution time may be longer. |  |

## Resources

### `routine-details`

**Title:** Routine metadata details

Provides detailed database metadata for the specified routine, as JSON.

- **URI template:** `catalog://routines/{routine_name}`
- **MIME type:** `application/json`

| Parameter | Type | Required | Description | Allowed values |
|-----------|------|----------|-------------|----------------|
| `routine_name` | string | Yes | Fully-qualified routine name. |  |

### `table-details`

**Title:** Table metadata details

Provides detailed database metadata for the specified table, as JSON.

- **URI template:** `catalog://tables/{table_name}`
- **MIME type:** `application/json`

| Parameter | Type | Required | Description | Allowed values |
|-----------|------|----------|-------------|----------------|
| `table_name` | string | Yes | Fully-qualified table name. |  |

