// Copyright (c) 2023 - Restate Software, Inc., Restate GmbH
//
// This file is part of the Restate SDK Test suite tool,
// which is released under the MIT license.
//
// You can find a copy of the license in file LICENSE in the root
// directory of this repository or package, or at
// https://github.com/restatedev/sdk-test-suite/blob/main/LICENSE
package dev.restate.sdktesting

import java.nio.file.Path
import kotlin.io.path.writeText
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class ListClassesTest {
  @Test
  fun `lists one class per line for the default suite`() {
    val classes = listSuiteClasses("default", null, null, "run")

    assertThat(classes).contains("dev.restate.sdktesting.tests.Ingress")
  }

  @Test
  fun `applies suite exclusions before listing classes`(@TempDir tempDir: Path) {
    val exclusions = tempDir.resolve("exclusions.yaml")
    exclusions.writeText(
        """
        exclusions:
          default:
            - "dev.restate.sdktesting.tests.Ingress.headersPassThrough"
            - "dev.restate.sdktesting.tests.Ingress.rawHandler"
        """
            .trimIndent())

    val classes = listSuiteClasses("default", null, exclusions.toString(), "run")

    assertThat(classes).doesNotContain("dev.restate.sdktesting.tests.Ingress")
  }

  @Test
  fun `external mode skips unsupported classes when no test name is selected`() {
    val classes = listSuiteClasses("default", null, null, "external")

    assertThat(classes).doesNotContain("dev.restate.sdktesting.tests.SleepWithFailures")
  }
}
