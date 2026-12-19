package com.guicedee.client.annotations;

import java.lang.annotation.*;

/**
 * Application class or package defaults consumed by Environment.configureApplication.
 * Supply literals, bare property names or placeholders. Omitted members inherit
 * consumer defaults and explicit external settings always take precedence.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.PACKAGE})
public @interface PlatformDefaults {
    @PropertyKey("KUBERNETES_SERVICE_HOST")
    String kubernetesServiceHost() default PropertyKey.INHERIT;

    @PropertyKey("CONTAINER_APP_ENV_DNS_SUFFIX")
    String containerAppEnvDnsSuffix() default PropertyKey.INHERIT;

    @PropertyKey("SERVICE_REGISTRY_DNS_SUFFIX")
    String serviceRegistryDnsSuffix() default PropertyKey.INHERIT;

    @PropertyKey("AWS_APP_RUNNER_SERVICE_ID")
    String awsAppRunnerServiceId() default PropertyKey.INHERIT;

    @PropertyKey("AWS_APP_RUNNER_SERVICE_URL")
    String awsAppRunnerServiceUrl() default PropertyKey.INHERIT;

    @PropertyKey("AWS_DEFAULT_REGION")
    String awsDefaultRegion() default PropertyKey.INHERIT;

    @PropertyKey("HOSTNAME")
    String hostname() default PropertyKey.INHERIT;

    @PropertyKey("PORT")
    String port() default PropertyKey.INHERIT;

    @PropertyKey("AWS_AVAILABILITY_ZONE")
    String awsAvailabilityZone() default PropertyKey.INHERIT;

    @PropertyKey("AWS_EXECUTION_ENV")
    String awsExecutionEnv() default PropertyKey.INHERIT;

    @PropertyKey("AWS_LAMBDA_FUNCTION_NAME")
    String awsLambdaFunctionName() default PropertyKey.INHERIT;

    @PropertyKey("ECS_CONTAINER_METADATA_URI")
    String ecsContainerMetadataUri() default PropertyKey.INHERIT;

    @PropertyKey("ECS_CONTAINER_METADATA_URI_V4")
    String ecsContainerMetadataUriV4() default PropertyKey.INHERIT;

    @PropertyKey("ECS_LAUNCH_TYPE")
    String ecsLaunchType() default PropertyKey.INHERIT;

    @PropertyKey("ECS_TASK_ARN")
    String ecsTaskArn() default PropertyKey.INHERIT;

    @PropertyKey("AWS_ELASTIC_BEANSTALK_ENVIRONMENT_ID")
    String awsElasticBeanstalkEnvironmentId() default PropertyKey.INHERIT;

    @PropertyKey("AWS_ELASTIC_BEANSTALK_PLATFORM_ARN")
    String awsElasticBeanstalkPlatformArn() default PropertyKey.INHERIT;

    @PropertyKey("ELASTIC_BEANSTALK_ENVIRONMENT_NAME")
    String elasticBeanstalkEnvironmentName() default PropertyKey.INHERIT;

    @PropertyKey("AWS_LAMBDA_FUNCTION_MEMORY_SIZE")
    String awsLambdaFunctionMemorySize() default PropertyKey.INHERIT;

    @PropertyKey("AWS_LAMBDA_FUNCTION_VERSION")
    String awsLambdaFunctionVersion() default PropertyKey.INHERIT;

    @PropertyKey("AWS_LAMBDA_LOG_STREAM_NAME")
    String awsLambdaLogStreamName() default PropertyKey.INHERIT;

    @PropertyKey("AWS_LAMBDA_RUNTIME_API")
    String awsLambdaRuntimeApi() default PropertyKey.INHERIT;

    @PropertyKey("CONTAINER_APP_NAME")
    String containerAppName() default PropertyKey.INHERIT;

    @PropertyKey("FUNCTIONS_EXTENSION_VERSION")
    String functionsExtensionVersion() default PropertyKey.INHERIT;

    @PropertyKey("FUNCTIONS_WORKER_RUNTIME")
    String functionsWorkerRuntime() default PropertyKey.INHERIT;

    @PropertyKey("WEBSITES_PORT")
    String websitesPort() default PropertyKey.INHERIT;

    @PropertyKey("WEBSITE_DEPLOYMENT_ID")
    String websiteDeploymentId() default PropertyKey.INHERIT;

    @PropertyKey("WEBSITE_HOSTNAME")
    String websiteHostname() default PropertyKey.INHERIT;

    @PropertyKey("WEBSITE_INSTANCE_ID")
    String websiteInstanceId() default PropertyKey.INHERIT;

    @PropertyKey("WEBSITE_OWNER_NAME")
    String websiteOwnerName() default PropertyKey.INHERIT;

    @PropertyKey("WEBSITE_RESOURCE_GROUP")
    String websiteResourceGroup() default PropertyKey.INHERIT;

    @PropertyKey("WEBSITE_SKU")
    String websiteSku() default PropertyKey.INHERIT;

    @PropertyKey("CONTAINER_APP_ENV_NAME")
    String containerAppEnvName() default PropertyKey.INHERIT;

    @PropertyKey("CONTAINER_APP_HOSTNAME")
    String containerAppHostname() default PropertyKey.INHERIT;

    @PropertyKey("CONTAINER_APP_PORT")
    String containerAppPort() default PropertyKey.INHERIT;

    @PropertyKey("CONTAINER_APP_REPLICA_NAME")
    String containerAppReplicaName() default PropertyKey.INHERIT;

    @PropertyKey("CONTAINER_APP_REVISION")
    String containerAppRevision() default PropertyKey.INHERIT;

    @PropertyKey("DIGITALOCEAN_APP_DOMAIN")
    String digitaloceanAppDomain() default PropertyKey.INHERIT;

    @PropertyKey("DIGITALOCEAN_APP_ID")
    String digitaloceanAppId() default PropertyKey.INHERIT;

    @PropertyKey("DIGITALOCEAN_APP_NAME")
    String digitaloceanAppName() default PropertyKey.INHERIT;

    @PropertyKey("DIGITALOCEAN_APP_URL")
    String digitaloceanAppUrl() default PropertyKey.INHERIT;

    @PropertyKey("DO_REGION")
    String doRegion() default PropertyKey.INHERIT;

    @PropertyKey("FLY_ALLOC_ID")
    String flyAllocId() default PropertyKey.INHERIT;

    @PropertyKey("FLY_IMAGE_REF")
    String flyImageRef() default PropertyKey.INHERIT;

    @PropertyKey("FLY_MACHINE_ID")
    String flyMachineId() default PropertyKey.INHERIT;

    @PropertyKey("FLY_PUBLIC_IP")
    String flyPublicIp() default PropertyKey.INHERIT;

    @PropertyKey("FLY_REGION")
    String flyRegion() default PropertyKey.INHERIT;

    @PropertyKey("GAE_APPLICATION")
    String gaeApplication() default PropertyKey.INHERIT;

    @PropertyKey("GAE_ENV")
    String gaeEnv() default PropertyKey.INHERIT;

    @PropertyKey("GAE_INSTANCE")
    String gaeInstance() default PropertyKey.INHERIT;

    @PropertyKey("GAE_MEMORY_MB")
    String gaeMemoryMb() default PropertyKey.INHERIT;

    @PropertyKey("GAE_RUNTIME")
    String gaeRuntime() default PropertyKey.INHERIT;

    @PropertyKey("GAE_VERSION")
    String gaeVersion() default PropertyKey.INHERIT;

    @PropertyKey("K_REVISION")
    String kRevision() default PropertyKey.INHERIT;

    @PropertyKey("K_SERVICE")
    String kService() default PropertyKey.INHERIT;

    @PropertyKey("CLOUD_RUN_EXECUTION")
    String cloudRunExecution() default PropertyKey.INHERIT;

    @PropertyKey("CLOUD_RUN_JOB")
    String cloudRunJob() default PropertyKey.INHERIT;

    @PropertyKey("CLOUD_RUN_REGION")
    String cloudRunRegion() default PropertyKey.INHERIT;

    @PropertyKey("CLOUD_RUN_TASK_INDEX")
    String cloudRunTaskIndex() default PropertyKey.INHERIT;

    @PropertyKey("K_CONFIGURATION")
    String kConfiguration() default PropertyKey.INHERIT;

    @PropertyKey("DYNO")
    String dyno() default PropertyKey.INHERIT;

    @PropertyKey("HEROKU_RELEASE_CREATED_AT")
    String herokuReleaseCreatedAt() default PropertyKey.INHERIT;

    @PropertyKey("HEROKU_RELEASE_VERSION")
    String herokuReleaseVersion() default PropertyKey.INHERIT;

    @PropertyKey("HEROKU_SLUG_COMMIT")
    String herokuSlugCommit() default PropertyKey.INHERIT;

    @PropertyKey("KUBERNETES_NODE_NAME")
    String kubernetesNodeName() default PropertyKey.INHERIT;

    @PropertyKey("KUBERNETES_POD_IP")
    String kubernetesPodIp() default PropertyKey.INHERIT;

    @PropertyKey("KUBERNETES_SERVICE_PORT")
    String kubernetesServicePort() default PropertyKey.INHERIT;

    @PropertyKey("RAILWAY_DEPLOYMENT_ID")
    String railwayDeploymentId() default PropertyKey.INHERIT;

    @PropertyKey("RAILWAY_ENVIRONMENT_NAME")
    String railwayEnvironmentName() default PropertyKey.INHERIT;

    @PropertyKey("RAILWAY_PRIVATE_DOMAIN")
    String railwayPrivateDomain() default PropertyKey.INHERIT;

    @PropertyKey("RAILWAY_PROJECT_ID")
    String railwayProjectId() default PropertyKey.INHERIT;

    @PropertyKey("RAILWAY_PUBLIC_DOMAIN")
    String railwayPublicDomain() default PropertyKey.INHERIT;

    @PropertyKey("RAILWAY_REPLICA_ID")
    String railwayReplicaId() default PropertyKey.INHERIT;

    @PropertyKey("IS_PULL_REQUEST")
    String isPullRequest() default PropertyKey.INHERIT;

    @PropertyKey("RENDER")
    String render() default PropertyKey.INHERIT;

    @PropertyKey("RENDER_EXTERNAL_HOSTNAME")
    String renderExternalHostname() default PropertyKey.INHERIT;

    @PropertyKey("RENDER_GIT_COMMIT")
    String renderGitCommit() default PropertyKey.INHERIT;

    @PropertyKey("RENDER_INSTANCE_ID")
    String renderInstanceId() default PropertyKey.INHERIT;

    @PropertyKey("RENDER_INTERNAL_HOSTNAME")
    String renderInternalHostname() default PropertyKey.INHERIT;

    @PropertyKey("RENDER_SERVICE_ID")
    String renderServiceId() default PropertyKey.INHERIT;

    @PropertyKey("RENDER_SERVICE_TYPE")
    String renderServiceType() default PropertyKey.INHERIT;
}
