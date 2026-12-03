/*
 * SchemaCrawler AI
 * http://www.schemacrawler.com
 * Copyright (c) 2000-2026, Sualeh Fatehi <sualeh@hotmail.com>.
 * All rights reserved.
 * SPDX-License-Identifier: BUSL-1.1
 */

package schemacrawler.tools.ai.mcpserver.docs;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Set;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import schemacrawler.tools.ai.tools.FunctionDefinition;
import schemacrawler.tools.ai.tools.FunctionDefinitionRegistry;

public class McpToolDocsGeneratorTest {

  private static String yesNo(final boolean value) {
    return value ? "Yes" : "No";
  }

  @Test
  public void annotatedToolsAreAllClassified() {
    final Set<String> annotated = McpToolDocsGenerator.annotatedToolNames();
    assertThat(
        annotated.equals(McpToolDocsGenerator.ANNOTATED_TOOLS_USE_CONNECTION.keySet()), is(true));
  }

  @Test
  public void unclassifiedAnnotatedToolFailsGeneration() {
    final IllegalStateException exception =
        assertThrows(
            IllegalStateException.class,
            () -> McpToolDocsGenerator.annotatedToolUsesConnection("brand-new-tool"));
    assertThat(exception.getMessage(), containsString("brand-new-tool"));
  }

  @Test
  public void everyRegistryToolIsDocumented() {
    final String docs = McpToolDocsGenerator.generate();
    for (final FunctionDefinition<?> definition :
        FunctionDefinitionRegistry.getFunctionDefinitionRegistry().getFunctionDefinitions()) {
      assertThat(docs, containsString("### `%s`".formatted(definition.getName())));
      assertThat(docs, containsString("**Title:** %s".formatted(definition.getTitle())));
    }
  }

  @Test
  public void generationIsDeterministic() {
    assertThat(McpToolDocsGenerator.generate(), is(McpToolDocsGenerator.generate()));
  }

  @Test
  public void everyAnnotatedToolAndResourceIsDocumented() {
    final String docs = McpToolDocsGenerator.generate();
    for (final String name : McpToolDocsGenerator.annotatedToolNames()) {
      assertThat(docs, containsString("### `%s`".formatted(name)));
    }
    for (final String name : McpToolDocsGenerator.annotatedResourceNames()) {
      assertThat(docs, containsString("### `%s`".formatted(name)));
    }
  }

  @Test
  public void outputHasHeaderAndNoVolatileData() {
    final String docs = McpToolDocsGenerator.generate();
    assertThat(docs, containsString("Do not edit by hand"));
    assertThat(Pattern.compile("\\d{4}-\\d{2}-\\d{2}").matcher(docs).find(), is(false));
    assertThat(docs, not(containsString("18.0.")));
  }

  @Test
  public void registryToolHasAllFields() {
    final String docs = McpToolDocsGenerator.generate();
    final FunctionDefinition<?> list =
        FunctionDefinitionRegistry.getFunctionDefinitionRegistry()
            .lookupFunctionDefinition("list")
            .orElseThrow();
    assertThat(docs, containsString("### `list`"));
    assertThat(docs, containsString("**Title:** " + list.getTitle()));
    assertThat(docs, containsString("- **Idempotent:** " + yesNo(list.isIdempotent())));
    assertThat(
        docs, containsString("- **Requires live connection:** " + yesNo(list.usesConnection())));
    assertThat(docs, containsString("| `database_object_name` | string | No |"));
    assertThat(docs, containsString("| `database_object_type` |"));
  }

  @Test
  public void annotatedToolsAndResourcesAreDocumented() {
    final String docs = McpToolDocsGenerator.generate();
    assertThat(docs, containsString("### `mcp-server-health`"));
    assertThat(docs, containsString("### `about_database`"));
    assertThat(docs, containsString("### `table-details`"));
    assertThat(docs, containsString("### `routine-details`"));
    assertThat(docs, containsString("`catalog://tables/{table_name}`"));
    assertThat(docs, containsString("`catalog://routines/{routine_name}`"));
    assertThat(docs, containsString("| `table_name` | string | Yes |"));
    assertThat(docs, containsString("This takes no parameters."));
  }
}
