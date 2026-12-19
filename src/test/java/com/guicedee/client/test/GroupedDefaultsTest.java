package com.guicedee.client.test;

import com.guicedee.client.Environment;
import com.guicedee.client.annotations.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;

import static org.junit.jupiter.api.Assertions.*;

class GroupedDefaultsTest {
    @VertxDefaults(
            addressResolverOptions = "TEST_BINDING_SOURCE",
            eventBusOptions = "TEST_BINDING_SOURCE",
            fileSystemOptions = "TEST_BINDING_SOURCE",
            metricsOptions = "TEST_BINDING_SOURCE",
            tracingOptions = "TEST_BINDING_SOURCE")
    @EventBusDefaults(
            clusterNodeMetadata = "TEST_BINDING_SOURCE",
            enabledSecureTransportProtocols = "TEST_BINDING_SOURCE",
            idleTimeout = "TEST_BINDING_SOURCE",
            idleTimeoutUnit = "TEST_BINDING_SOURCE",
            keyCertOptions = "TEST_BINDING_SOURCE",
            logActivity = "TEST_BINDING_SOURCE",
            readIdleTimeout = "TEST_BINDING_SOURCE",
            receiveBufferSize = "TEST_BINDING_SOURCE",
            reuseAddress = "TEST_BINDING_SOURCE",
            reusePort = "TEST_BINDING_SOURCE",
            sendBufferSize = "TEST_BINDING_SOURCE",
            soLinger = "TEST_BINDING_SOURCE",
            ssl = "TEST_BINDING_SOURCE",
            sslEngineOptions = "TEST_BINDING_SOURCE",
            sslHandshakeTimeout = "TEST_BINDING_SOURCE",
            sslHandshakeTimeoutUnit = "TEST_BINDING_SOURCE",
            tcpCork = "TEST_BINDING_SOURCE",
            tcpFastOpen = "TEST_BINDING_SOURCE",
            tcpKeepAlive = "TEST_BINDING_SOURCE",
            tcpNoDelay = "TEST_BINDING_SOURCE",
            tcpQuickAck = "TEST_BINDING_SOURCE",
            tcpUserTimeout = "TEST_BINDING_SOURCE",
            trafficClass = "TEST_BINDING_SOURCE",
            trustOptions = "TEST_BINDING_SOURCE",
            useAlpn = "TEST_BINDING_SOURCE",
            writeIdleTimeout = "TEST_BINDING_SOURCE")
    @ResolverDefaults(
            hostsValue = "TEST_BINDING_SOURCE")
    @DeploymentDefaults(
            classLoader = "TEST_BINDING_SOURCE",
            config = "TEST_BINDING_SOURCE")
    @HttpServerDefaults(
            acceptBacklog = "TEST_BINDING_SOURCE",
            acceptUnmaskedFrames = "TEST_BINDING_SOURCE",
            activityLogDataFormat = "TEST_BINDING_SOURCE",
            alpnVersions = "TEST_BINDING_SOURCE",
            clientAuth = "TEST_BINDING_SOURCE",
            compression = "TEST_BINDING_SOURCE",
            compressionContentSizeThreshold = "TEST_BINDING_SOURCE",
            compressors = "TEST_BINDING_SOURCE",
            decoderInitialBufferSize = "TEST_BINDING_SOURCE",
            enabledSecureTransportProtocols = "TEST_BINDING_SOURCE",
            handle100ContinueAutomatically = "TEST_BINDING_SOURCE",
            http2ConnectionWindowSize = "TEST_BINDING_SOURCE",
            http2MaxSmallContinuationFrames = "TEST_BINDING_SOURCE",
            http2MultiplexImplementation = "TEST_BINDING_SOURCE",
            http2RstFloodMaxRstFramePerWindow = "TEST_BINDING_SOURCE",
            http2RstFloodWindowDuration = "TEST_BINDING_SOURCE",
            http2RstFloodWindowDurationTimeUnit = "TEST_BINDING_SOURCE",
            idleTimeoutUnit = "TEST_BINDING_SOURCE",
            initialSettings = "TEST_BINDING_SOURCE",
            keyCertOptions = "TEST_BINDING_SOURCE",
            logActivity = "TEST_BINDING_SOURCE",
            maxFormBufferedBytes = "TEST_BINDING_SOURCE",
            maxWebSocketFrameSize = "TEST_BINDING_SOURCE",
            maxWebSocketMessageSize = "TEST_BINDING_SOURCE",
            metricsName = "TEST_BINDING_SOURCE",
            perFrameWebSocketCompressionSupported = "TEST_BINDING_SOURCE",
            perMessageWebSocketCompressionSupported = "TEST_BINDING_SOURCE",
            proxyProtocolTimeout = "TEST_BINDING_SOURCE",
            proxyProtocolTimeoutUnit = "TEST_BINDING_SOURCE",
            readIdleTimeout = "TEST_BINDING_SOURCE",
            receiveBufferSize = "TEST_BINDING_SOURCE",
            registerWebSocketWriteHandlers = "TEST_BINDING_SOURCE",
            registerWriteHandler = "TEST_BINDING_SOURCE",
            reuseAddress = "TEST_BINDING_SOURCE",
            reusePort = "TEST_BINDING_SOURCE",
            sendBufferSize = "TEST_BINDING_SOURCE",
            sni = "TEST_BINDING_SOURCE",
            soLinger = "TEST_BINDING_SOURCE",
            ssl = "TEST_BINDING_SOURCE",
            sslEngineOptions = "TEST_BINDING_SOURCE",
            sslHandshakeTimeout = "TEST_BINDING_SOURCE",
            sslHandshakeTimeoutUnit = "TEST_BINDING_SOURCE",
            strictThreadMode = "TEST_BINDING_SOURCE",
            tcpCork = "TEST_BINDING_SOURCE",
            tcpFastOpen = "TEST_BINDING_SOURCE",
            tcpNoDelay = "TEST_BINDING_SOURCE",
            tcpQuickAck = "TEST_BINDING_SOURCE",
            tcpUserTimeout = "TEST_BINDING_SOURCE",
            tracingPolicy = "TEST_BINDING_SOURCE",
            trafficClass = "TEST_BINDING_SOURCE",
            trafficShapingOptions = "TEST_BINDING_SOURCE",
            trustOptions = "TEST_BINDING_SOURCE",
            useAlpn = "TEST_BINDING_SOURCE",
            useProxyProtocol = "TEST_BINDING_SOURCE",
            useSemicolonAsQueryParamDelimiter = "TEST_BINDING_SOURCE",
            webSocketAllowServerNoContext = "TEST_BINDING_SOURCE",
            webSocketClosingTimeout = "TEST_BINDING_SOURCE",
            webSocketCompressionLevel = "TEST_BINDING_SOURCE",
            webSocketPreferredClientNoContext = "TEST_BINDING_SOURCE",
            webSocketSubProtocols = "TEST_BINDING_SOURCE",
            writeIdleTimeout = "TEST_BINDING_SOURCE")
    @BootstrapDefaults(
            scanThreads = "TEST_BINDING_SOURCE",
            scanPackages = "TEST_BINDING_SOURCE",
            scanIncludeModules = "TEST_BINDING_SOURCE",
            processConfigModule = "TEST_BINDING_SOURCE",
            failedStartupCleanupSeconds = "TEST_BINDING_SOURCE",
            kotlinShutdownTimeoutSeconds = "TEST_BINDING_SOURCE",
            diagnosticsDir = "TEST_BINDING_SOURCE",
            spiFailureDiagnostic = "TEST_BINDING_SOURCE",
            logDirectory = "TEST_BINDING_SOURCE",
            startupTimeoutSeconds = "TEST_BINDING_SOURCE")
    @LoggingDefaults(
            logPattern = "TEST_BINDING_SOURCE",
            logPatternHighlight = "TEST_BINDING_SOURCE",
            logLevel = "TEST_BINDING_SOURCE",
            debug = "TEST_BINDING_SOURCE",
            trace = "TEST_BINDING_SOURCE",
            cloud = "TEST_BINDING_SOURCE")
    @JsonDefaults(
            maxStringLength = "TEST_BINDING_SOURCE")
    @HazelcastDefaults(
            clientEnabled = "TEST_BINDING_SOURCE",
            groupName = "TEST_BINDING_SOURCE",
            clientAddress = "TEST_BINDING_SOURCE")
    @RestDefaults(
            contextPath = "TEST_BINDING_SOURCE",
            applicationClass = "TEST_BINDING_SOURCE")
    @HealthDefaults(
            downstreamEnabled = "TEST_BINDING_SOURCE")
    @RabbitDefaults(
            mqPort = "TEST_BINDING_SOURCE")
    @GraphQLDefaults(
            httpPath = "TEST_BINDING_SOURCE",
            wsEnabled = "TEST_BINDING_SOURCE",
            wsPath = "TEST_BINDING_SOURCE",
            graphiqlEnabled = "TEST_BINDING_SOURCE",
            graphiqlPath = "TEST_BINDING_SOURCE",
            batchingEnabled = "TEST_BINDING_SOURCE",
            uploadsEnabled = "TEST_BINDING_SOURCE",
            gatewayEnabled = "TEST_BINDING_SOURCE",
            gatewayEnvironment = "TEST_BINDING_SOURCE",
            gatewayTimeoutMs = "TEST_BINDING_SOURCE")
    @PersistenceDefaults(
            xmlParser = "TEST_BINDING_SOURCE",
            xmlMaxBytes = "TEST_BINDING_SOURCE",
            hibernateAccessorStrategy = "TEST_BINDING_SOURCE",
            optimizeEnhancedEntities = "TEST_BINDING_SOURCE",
            hibernateReactive = "TEST_BINDING_SOURCE",
            dbUrl = "TEST_BINDING_SOURCE",
            dbUser = "TEST_BINDING_SOURCE",
            dbPassword = "TEST_BINDING_SOURCE")
    @PlatformDefaults(
            kubernetesServiceHost = "TEST_BINDING_SOURCE",
            containerAppEnvDnsSuffix = "TEST_BINDING_SOURCE",
            serviceRegistryDnsSuffix = "TEST_BINDING_SOURCE",
            awsAppRunnerServiceId = "TEST_BINDING_SOURCE",
            awsAppRunnerServiceUrl = "TEST_BINDING_SOURCE",
            awsDefaultRegion = "TEST_BINDING_SOURCE",
            hostname = "TEST_BINDING_SOURCE",
            port = "TEST_BINDING_SOURCE",
            awsAvailabilityZone = "TEST_BINDING_SOURCE",
            awsExecutionEnv = "TEST_BINDING_SOURCE",
            awsLambdaFunctionName = "TEST_BINDING_SOURCE",
            ecsContainerMetadataUri = "TEST_BINDING_SOURCE",
            ecsContainerMetadataUriV4 = "TEST_BINDING_SOURCE",
            ecsLaunchType = "TEST_BINDING_SOURCE",
            ecsTaskArn = "TEST_BINDING_SOURCE",
            awsElasticBeanstalkEnvironmentId = "TEST_BINDING_SOURCE",
            awsElasticBeanstalkPlatformArn = "TEST_BINDING_SOURCE",
            elasticBeanstalkEnvironmentName = "TEST_BINDING_SOURCE",
            awsLambdaFunctionMemorySize = "TEST_BINDING_SOURCE",
            awsLambdaFunctionVersion = "TEST_BINDING_SOURCE",
            awsLambdaLogStreamName = "TEST_BINDING_SOURCE",
            awsLambdaRuntimeApi = "TEST_BINDING_SOURCE",
            containerAppName = "TEST_BINDING_SOURCE",
            functionsExtensionVersion = "TEST_BINDING_SOURCE",
            functionsWorkerRuntime = "TEST_BINDING_SOURCE",
            websitesPort = "TEST_BINDING_SOURCE",
            websiteDeploymentId = "TEST_BINDING_SOURCE",
            websiteHostname = "TEST_BINDING_SOURCE",
            websiteInstanceId = "TEST_BINDING_SOURCE",
            websiteOwnerName = "TEST_BINDING_SOURCE",
            websiteResourceGroup = "TEST_BINDING_SOURCE",
            websiteSku = "TEST_BINDING_SOURCE",
            containerAppEnvName = "TEST_BINDING_SOURCE",
            containerAppHostname = "TEST_BINDING_SOURCE",
            containerAppPort = "TEST_BINDING_SOURCE",
            containerAppReplicaName = "TEST_BINDING_SOURCE",
            containerAppRevision = "TEST_BINDING_SOURCE",
            digitaloceanAppDomain = "TEST_BINDING_SOURCE",
            digitaloceanAppId = "TEST_BINDING_SOURCE",
            digitaloceanAppName = "TEST_BINDING_SOURCE",
            digitaloceanAppUrl = "TEST_BINDING_SOURCE",
            doRegion = "TEST_BINDING_SOURCE",
            flyAllocId = "TEST_BINDING_SOURCE",
            flyImageRef = "TEST_BINDING_SOURCE",
            flyMachineId = "TEST_BINDING_SOURCE",
            flyPublicIp = "TEST_BINDING_SOURCE",
            flyRegion = "TEST_BINDING_SOURCE",
            gaeApplication = "TEST_BINDING_SOURCE",
            gaeEnv = "TEST_BINDING_SOURCE",
            gaeInstance = "TEST_BINDING_SOURCE",
            gaeMemoryMb = "TEST_BINDING_SOURCE",
            gaeRuntime = "TEST_BINDING_SOURCE",
            gaeVersion = "TEST_BINDING_SOURCE",
            kRevision = "TEST_BINDING_SOURCE",
            kService = "TEST_BINDING_SOURCE",
            cloudRunExecution = "TEST_BINDING_SOURCE",
            cloudRunJob = "TEST_BINDING_SOURCE",
            cloudRunRegion = "TEST_BINDING_SOURCE",
            cloudRunTaskIndex = "TEST_BINDING_SOURCE",
            kConfiguration = "TEST_BINDING_SOURCE",
            dyno = "TEST_BINDING_SOURCE",
            herokuReleaseCreatedAt = "TEST_BINDING_SOURCE",
            herokuReleaseVersion = "TEST_BINDING_SOURCE",
            herokuSlugCommit = "TEST_BINDING_SOURCE",
            kubernetesNodeName = "TEST_BINDING_SOURCE",
            kubernetesPodIp = "TEST_BINDING_SOURCE",
            kubernetesServicePort = "TEST_BINDING_SOURCE",
            railwayDeploymentId = "TEST_BINDING_SOURCE",
            railwayEnvironmentName = "TEST_BINDING_SOURCE",
            railwayPrivateDomain = "TEST_BINDING_SOURCE",
            railwayProjectId = "TEST_BINDING_SOURCE",
            railwayPublicDomain = "TEST_BINDING_SOURCE",
            railwayReplicaId = "TEST_BINDING_SOURCE",
            isPullRequest = "TEST_BINDING_SOURCE",
            render = "TEST_BINDING_SOURCE",
            renderExternalHostname = "TEST_BINDING_SOURCE",
            renderGitCommit = "TEST_BINDING_SOURCE",
            renderInstanceId = "TEST_BINDING_SOURCE",
            renderInternalHostname = "TEST_BINDING_SOURCE",
            renderServiceId = "TEST_BINDING_SOURCE",
            renderServiceType = "TEST_BINDING_SOURCE")
    @McpDefaults(
            protocolRevision = "TEST_BINDING_SOURCE",
            transportMode = "TEST_BINDING_SOURCE",
            statefulSessions = "TEST_BINDING_SOURCE",
            httpHost = "TEST_BINDING_SOURCE",
            httpPort = "TEST_BINDING_SOURCE",
            maxRequestBytes = "TEST_BINDING_SOURCE",
            rateLimitPerMinute = "TEST_BINDING_SOURCE",
            sessionTtlSeconds = "TEST_BINDING_SOURCE",
            requestTimeoutMs = "TEST_BINDING_SOURCE",
            sseHeartbeatSeconds = "TEST_BINDING_SOURCE",
            httpAllowedHosts = "TEST_BINDING_SOURCE",
            httpAllowedOrigins = "TEST_BINDING_SOURCE",
            cursorSecret = "TEST_BINDING_SOURCE",
            maxListLimit = "TEST_BINDING_SOURCE")
    @CerialDefaults(
            rawLoggingEnabled = "TEST_BINDING_SOURCE")
    @OpenApiDefaults(
            environment = "TEST_BINDING_SOURCE")
    @SwaggerUiDefaults(
            cacheEnabled = "TEST_BINDING_SOURCE",
            cacheMaxAgeSeconds = "TEST_BINDING_SOURCE",
            enabled = "TEST_BINDING_SOURCE",
            route = "TEST_BINDING_SOURCE",
            resourceRoot = "TEST_BINDING_SOURCE",
            filesReadOnly = "TEST_BINDING_SOURCE",
            directoryListing = "TEST_BINDING_SOURCE",
            indexPage = "TEST_BINDING_SOURCE")
    @HttpsDefaults(
            httpsKeystore = "TEST_BINDING_SOURCE",
            httpsKeystoreType = "TEST_BINDING_SOURCE",
            httpsKeystorePassword = "TEST_BINDING_SOURCE")
    @OtelDefaults(
            otelExporterOtlpEndpoint = "TEST_BINDING_SOURCE",
            otelExporterOtlpTracesEndpoint = "TEST_BINDING_SOURCE",
            otelExporterOtlpLogsEndpoint = "TEST_BINDING_SOURCE")
    @EnvironmentProperty(name = "TEST_BINDING_SOURCE", value = "configured")
    static class Application {}

    @RestDefaults(contextPath = "", applicationClass = "TEST_BINDING_SOURCE")
    @EnvironmentProperty(name = "TEST_BINDING_SOURCE", value = "example.Main")
    @CerialDevice(port = 29, value = "COM29")
    @CerialDevice(port = 31, value = "${TEST_DEVICE_NAME:-COM31}")
    @GraphQLDefaults(httpPath = "${TEST_ROUTE:-/query}")
    static class Partial {}

    @AfterEach
    void reset() {
        Environment.configureApplication(GroupedDefaultsTest.class);
    }

    @Test
    void everyDeclaredSettingAcceptsBareReferencesAndExternalOverrides() {
        Environment.configureApplication(Application.class);
        int count = 0;
        for (var annotation : Application.class.getDeclaredAnnotations()) {
            for (var member : annotation.annotationType().getDeclaredMethods()) {
                var binding = member.getAnnotation(PropertyKey.class);
                if (binding == null) continue;
                count++;
                String key = binding.value();
                String before = System.getProperty(key);
                try {
                    if (before == null && System.getenv(key) == null && !Environment.getDotEnvEntries().containsKey(key)
                            && !Environment.getDotEnvLocalEntries().containsKey(key)) {
                        assertEquals("configured", Environment.getSystemPropertyOrEnvironment(key), key);
                    }
                    System.setProperty(key, "TEST_BINDING_SOURCE");
                    assertEquals("TEST_BINDING_SOURCE", Environment.getSystemPropertyOrEnvironment(key), key);
                    System.setProperty(key, "");
                    assertEquals("", Environment.getSystemPropertyOrEnvironment(key, "fallback"), key);
                } finally {
                    if (before == null) System.clearProperty(key);
                    else System.setProperty(key, before);
                }
            }
        }
        assertEquals(248, count);
    }

    @Test
    void partialDeclarationsInheritAndReset() {
        Environment.configureApplication(Partial.class);
        assertEquals("", Environment.getSystemPropertyOrEnvironment("REST_CONTEXT_PATH", "/"));
        assertEquals("example.Main", Environment.getSystemPropertyOrEnvironment("REST_APPLICATION_CLASS"));
        assertEquals("/query", Environment.getSystemPropertyOrEnvironment("GRAPHQL_HTTP_PATH"));
        assertEquals("unchanged", Environment.getSystemPropertyOrEnvironment("GRAPHQL_WS_PATH", "unchanged"));
        assertEquals("COM29", Environment.getSystemPropertyOrEnvironment("CERIAL_PORT_29_DEVICE"));
        assertEquals("COM31", Environment.getSystemPropertyOrEnvironment("CERIAL_PORT_31_DEVICE"));
        reset();
        assertNull(Environment.getSystemPropertyOrEnvironment("CERIAL_PORT_31_DEVICE"));
    }

    @JvmServiceDefaults(jsonPrettyPrint = "APP_PRETTY", serialPorts = "COM2")
    @EnvironmentProperty(name = "APP_PRETTY", value = "true")
    static class Services {}

    @Test
    void explicitLibraryBridgeHonorsExistingSettingsAndRemovesOnlyOwnedValues() {
        String key = "keycloak.jsonPrettyPrint";
        String alias = "gnu.io.SerialPorts";
        var saved = (java.util.Properties) System.getProperties().clone();
        try {
            System.clearProperty(key);
            System.clearProperty("gnu.io.rxtx.SerialPorts");
            System.setProperty(alias, "COM5");
            Environment.configureApplication(Services.class);
            assertEquals("true", System.getProperty(key));
            assertNull(System.getProperty("gnu.io.rxtx.SerialPorts"));
            reset();
            assertNull(System.getProperty(key));
            System.setProperty(key, "false");
            Environment.configureApplication(Services.class);
            reset();
            assertEquals("false", System.getProperty(key));
        } finally {
            reset();
            System.setProperties(saved);
        }
    }
}
