// Copyright (c) 2023 - Restate Software, Inc., Restate GmbH
//
// This file is part of the Restate SDK Test suite tool,
// which is released under the MIT license.
//
// You can find a copy of the license in file LICENSE in the root
// directory of this repository or package, or at
// https://github.com/restatedev/sdk-test-suite/blob/main/LICENSE
package dev.restate.sdktesting.infra

import dev.restate.admin.api.DeploymentApi
import dev.restate.admin.client.ApiClient
import dev.restate.admin.client.ApiException
import dev.restate.admin.model.RegisterDeploymentRequest
import dev.restate.admin.model.RegisterHttpDeploymentRequest
import java.net.URI
import java.util.concurrent.TimeUnit
import org.apache.logging.log4j.LogManager
import org.rnorth.ducttape.unreliables.Unreliables

class ExternalRestateDeployer(
    private val testReportDir: String,
    private val config: RestateDeployerConfig,
    private val serviceSpecs: List<ServiceSpec>,
    private val ingressUri: URI,
    private val adminUri: URI,
) : RestateDeployment {

  companion object {
    private val LOG = LogManager.getLogger(ExternalRestateDeployer::class.java)
  }

  override fun deployAll() {
    LOG.info("Using externally orchestrated Restate runtime {}", ingressUri)
    LOG.info("Writing test runner logs to {}", testReportDir)

    val client =
        DeploymentApi(
            ApiClient()
                .setScheme(adminUri.scheme ?: "http")
                .setHost(adminUri.host)
                .setPort(adminUri.effectivePort()))

    serviceSpecs.forEach { spec -> discoverDeployment(client, spec) }
  }

  override fun getContainerPort(hostName: String, port: Int): Int {
    throw IllegalArgumentException(
        "External mode does not expose mapped container ports for '$hostName:$port'. Dagger owns container networking.")
  }

  override fun getContainerHandle(hostName: String): ContainerHandle {
    throw IllegalArgumentException(
        "External mode does not support container lifecycle handles for '$hostName'. Dagger owns container lifecycle.")
  }

  override fun getIngressUri(): URI = ingressUri

  override fun getAdminUri(): URI = adminUri

  override fun close() {}

  private fun discoverDeployment(client: DeploymentApi, spec: ServiceSpec) {
    val uri = spec.getEndpointUrl(config)
    if (spec.skipRegistration) {
      LOG.debug("Skipping registration for endpoint {}", uri)
      return
    }
    val request =
        RegisterDeploymentRequest(RegisterHttpDeploymentRequest().uri(uri.toString()).force(false))

    val response =
        Unreliables.retryUntilSuccess(20, TimeUnit.SECONDS) {
          try {
            return@retryUntilSuccess client.createDeployment(request)
          } catch (e: ApiException) {
            Thread.sleep(30)
            throw IllegalStateException(
                "Error when discovering endpoint $uri, got status code ${e.code} with body: ${e.responseBody}",
                e)
          }
        }

    LOG.debug(
        "Successfully executed discovery for endpoint {}, registered with id {}. Discovered services: {}",
        uri,
        response.id,
        response.services.map { it.name })
  }

  private fun URI.effectivePort(): Int =
      when {
        port != -1 -> port
        scheme == "https" -> 443
        else -> 80
      }
}
