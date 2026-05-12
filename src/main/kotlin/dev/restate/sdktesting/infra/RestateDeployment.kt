// Copyright (c) 2023 - Restate Software, Inc., Restate GmbH
//
// This file is part of the Restate SDK Test suite tool,
// which is released under the MIT license.
//
// You can find a copy of the license in file LICENSE in the root
// directory of this repository or package, or at
// https://github.com/restatedev/sdk-test-suite/blob/main/LICENSE
package dev.restate.sdktesting.infra

import java.net.URI
import org.junit.jupiter.api.extension.ExtensionContext

interface RestateDeployment : AutoCloseable, ExtensionContext.Store.CloseableResource {
  fun deployAll()

  fun getContainerPort(hostName: String, port: Int): Int

  fun getContainerHandle(hostName: String): ContainerHandle

  fun getIngressUri(): URI

  fun getAdminUri(): URI
}
