/*
 * SchemaCrawler AI
 * http://www.schemacrawler.com
 * Copyright (c) 2000-2027, Sualeh Fatehi <sualeh@hotmail.com>.
 * All rights reserved.
 * SPDX-License-Identifier: BUSL-1.1
 */

package schemacrawler.tools.ai.mcpserver.docs;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.ai.mcp.annotation.McpArg;
import org.springframework.ai.mcp.annotation.McpResource;
import org.springframework.ai.mcp.annotation.McpTool;
import schemacrawler.tools.ai.mcpserver.server.ResourceProvider;
import schemacrawler.tools.ai.mcpserver.server.ToolProvider;
import schemacrawler.tools.ai.tools.FunctionDefinition;
import schemacrawler.tools.ai.tools.FunctionDefinitionRegistry;
import tools.jackson.databind.JsonNode;

/**
 * Generates a Markdown reference of the MCP server's tools and resources from code, without a
 * database connection. Run with an optional output file path argument; the default is {@code
 * docs/tools.md}.
 */
public final class McpToolDocsGenerator {

  private record ParameterDoc(
      String name, String type, boolean required, String description, String allowedValues) {}

  private record ResourceDoc(
      String name,
      String title,
      String description,
      String uri,
      String mimeType,
      List<ParameterDoc> arguments) {}

  private record ToolDoc(
      String name,
      String title,
      String description,
      boolean idempotent,
      boolean usesConnection,
      List<ParameterDoc> parameters) {}

  /**
   * Whether each annotation-defined tool needs a live database connection. Every {@code @McpTool}
   * method on {@link ToolProvider} must be classified here explicitly.
   */
  static final Map<String, Boolean> ANNOTATED_TOOLS_USE_CONNECTION =
      Map.of("mcp-server-health", false, "about_database", false);

  private static final String DEFAULT_OUTPUT = "docs/tools.md";

  public static String generate() {
    final StringBuilder out = new StringBuilder();
    out.append(
        "<!-- Generated from SchemaCrawler AI MCP Server code. Do not edit by hand. -->\n\n");
    out.append("# SchemaCrawler AI MCP Server Tools and Resources\n\n");

    final List<ToolDoc> tools = new ArrayList<>();
    for (final FunctionDefinition<?> definition :
        FunctionDefinitionRegistry.getFunctionDefinitionRegistry().getFunctionDefinitions()) {
      tools.add(
          new ToolDoc(
              definition.getName(),
              definition.getTitle(),
              definition.getDescription(),
              definition.isIdempotent(),
              definition.usesConnection(),
              parameters(definition.toJson().path("inputSchema"))));
    }
    for (final Method method : ToolProvider.class.getDeclaredMethods()) {
      final McpTool tool = method.getAnnotation(McpTool.class);
      if (tool == null) {
        continue;
      }
      final boolean usesConnection = annotatedToolUsesConnection(tool.name());
      tools.add(
          new ToolDoc(
              tool.name(),
              tool.title(),
              tool.description(),
              tool.annotations().idempotentHint(),
              usesConnection,
              List.of()));
    }
    tools.sort(Comparator.comparing(ToolDoc::name));

    out.append("## Tools\n\n");
    for (final ToolDoc tool : tools) {
      out.append("### `%s`\n\n".formatted(tool.name()));
      out.append("**Title:** %s\n\n".formatted(tool.title()));
      out.append("%s\n\n".formatted(oneLine(tool.description())));
      out.append("- **Idempotent:** %s\n".formatted(yesNo(tool.idempotent())));
      out.append("- **Requires live connection:** %s\n\n".formatted(yesNo(tool.usesConnection())));
      appendParameters(out, tool.parameters());
    }

    final List<ResourceDoc> resources = new ArrayList<>();
    for (final Method method : ResourceProvider.class.getDeclaredMethods()) {
      final McpResource resource = method.getAnnotation(McpResource.class);
      if (resource == null) {
        continue;
      }
      final List<ParameterDoc> arguments = new ArrayList<>();
      for (final Parameter parameter : method.getParameters()) {
        final McpArg arg = parameter.getAnnotation(McpArg.class);
        if (arg != null) {
          arguments.add(
              new ParameterDoc(arg.name(), "string", arg.required(), arg.description(), ""));
        }
      }
      resources.add(
          new ResourceDoc(
              resource.name(),
              resource.title(),
              resource.description(),
              resource.uri(),
              resource.mimeType(),
              arguments));
    }
    resources.sort(Comparator.comparing(ResourceDoc::name));

    out.append("## Resources\n\n");
    for (final ResourceDoc resource : resources) {
      out.append("### `%s`\n\n".formatted(resource.name()));
      out.append("**Title:** %s\n\n".formatted(resource.title()));
      out.append("%s\n\n".formatted(oneLine(resource.description())));
      out.append("- **URI template:** `%s`\n".formatted(resource.uri()));
      out.append("- **MIME type:** `%s`\n\n".formatted(resource.mimeType()));
      appendParameters(out, resource.arguments());
    }

    return out.toString();
  }

  public static void main(final String[] args) throws IOException {
    final Path output = Path.of(args.length > 0 ? args[0] : DEFAULT_OUTPUT);
    final Path parent = output.toAbsolutePath().getParent();
    if (parent != null) {
      Files.createDirectories(parent);
    }
    Files.writeString(output, generate(), UTF_8);
    System.out.println("Wrote " + output);
  }

  /** Whether an annotation-defined tool needs a live connection; fails if it is unclassified. */
  static boolean annotatedToolUsesConnection(final String toolName) {
    final Boolean usesConnection = ANNOTATED_TOOLS_USE_CONNECTION.get(toolName);
    if (usesConnection == null) {
      throw new IllegalStateException(
          "Annotated tool <%s> is not classified for live connection use".formatted(toolName));
    }
    return usesConnection;
  }

  /** Names of every {@code @McpResource} method on the resource provider. */
  static Set<String> annotatedResourceNames() {
    final Set<String> names = new HashSet<>();
    for (final Method method : ResourceProvider.class.getDeclaredMethods()) {
      final McpResource resource = method.getAnnotation(McpResource.class);
      if (resource != null) {
        names.add(resource.name());
      }
    }
    return names;
  }

  /** Names of every {@code @McpTool} method on the tool provider. */
  static Set<String> annotatedToolNames() {
    final Set<String> names = new HashSet<>();
    for (final Method method : ToolProvider.class.getDeclaredMethods()) {
      final McpTool tool = method.getAnnotation(McpTool.class);
      if (tool != null) {
        names.add(tool.name());
      }
    }
    return names;
  }

  private static void appendParameters(final StringBuilder out, final List<ParameterDoc> params) {
    if (params.isEmpty()) {
      out.append("This takes no parameters.\n\n");
      return;
    }
    out.append("| Parameter | Type | Required | Description | Allowed values |\n");
    out.append("|-----------|------|----------|-------------|----------------|\n");
    for (final ParameterDoc p : params) {
      out.append(
          "| `%s` | %s | %s | %s | %s |\n"
              .formatted(
                  p.name(),
                  cell(p.type()),
                  yesNo(p.required()),
                  cell(p.description()),
                  cell(p.allowedValues())));
    }
    out.append("\n");
  }

  private static String cell(final String text) {
    return oneLine(text).replace("|", "\\|");
  }

  private static String oneLine(final String text) {
    return text == null ? "" : text.replaceAll("\\s+", " ").trim();
  }

  private static List<ParameterDoc> parameters(final JsonNode inputSchema) {
    final List<ParameterDoc> params = new ArrayList<>();
    final Set<String> required = new HashSet<>();
    inputSchema.path("required").forEach(node -> required.add(node.asString()));
    for (final Map.Entry<String, JsonNode> property : inputSchema.path("properties").properties()) {
      final JsonNode schema = property.getValue();
      final List<String> allowed = new ArrayList<>();
      schema.path("enum").forEach(node -> allowed.add("`" + node.asString() + "`"));
      params.add(
          new ParameterDoc(
              property.getKey(),
              type(schema),
              required.contains(property.getKey()),
              schema.path("description").asString(""),
              String.join(", ", allowed)));
    }
    return params;
  }

  private static String type(final JsonNode schema) {
    final JsonNode type = schema.path("type");
    final String name;
    if (type.isArray()) {
      final List<String> names = new ArrayList<>();
      type.forEach(node -> names.add(node.asString()));
      name = String.join(" or ", names);
    } else {
      name = type.asString("");
    }
    if ("array".equals(name) && schema.path("items").has("type")) {
      return "array of " + type(schema.path("items"));
    }
    return name;
  }

  private static String yesNo(final boolean value) {
    return value ? "Yes" : "No";
  }

  private McpToolDocsGenerator() {}
}
