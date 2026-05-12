// Copyright (c) 2023 - Restate Software, Inc., Restate GmbH
//
// This file is part of the Restate SDK Test suite tool,
// which is released under the MIT license.
//
// You can find a copy of the license in file LICENSE in the root
// directory of this repository or package, or at
// https://github.com/restatedev/sdk-test-suite/blob/main/LICENSE
package dev.restate.sdktesting.junit

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.platform.engine.discovery.ClassNameFilter
import org.junit.platform.launcher.MethodFilter

class TestSuiteTest {
  @Test
  fun `default suite lists discovered test classes`() {
    val classes = TestSuites.DEFAULT_SUITE.listClasses(emptyList())

    assertThat(classes).contains("dev.restate.sdktesting.tests.Ingress")
  }

  @Test
  fun `method exclusions remove classes with no remaining tests`() {
    val classes =
        TestSuites.DEFAULT_SUITE.listClasses(
            listOf(
                MethodFilter.excludeMethodNamePatterns(
                    "dev.restate.sdktesting.tests.Ingress.headersPassThrough"),
                MethodFilter.excludeMethodNamePatterns(
                    "dev.restate.sdktesting.tests.Ingress.rawHandler")))

    assertThat(classes).doesNotContain("dev.restate.sdktesting.tests.Ingress")
  }

  @Test
  fun `class filters remove unsupported classes`() {
    val classes =
        TestSuites.DEFAULT_SUITE.listClasses(
            listOf(ClassNameFilter.excludeClassNamePatterns(".*\\.SleepWithFailures")))

    assertThat(classes).doesNotContain("dev.restate.sdktesting.tests.SleepWithFailures")
  }
}
