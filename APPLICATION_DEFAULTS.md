# Application annotation defaults

Use `@GuiceOptions` on an application class (or its package) for discovery and logging
defaults, and repeatable `@EnvironmentProperty` for application-specific values:

```java
@GuiceOptions(discoveryMode = GuiceOptions.DiscoveryMode.SPI, logLevel = "INFO")
@EnvironmentProperty(name = "UPSTREAM_URL", value = "http://localhost:8081")
public class Main {
    public static void main(String[] args) {
        GuiceApplication.run(Main.class);
    }
}
```

The annotations are in `com.guicedee.client.annotations`. `GuiceApplication` belongs
to the `inject` module. Its class-based overload applies defaults before loading the
context, so discovery mode and root logging take effect during bootstrap. The overload
`run(Main.class, preparation)` also accepts additional preparation before injection.
Embedded callers can use `Environment.configureApplication(Main.class)` before creating
their context.

Precedence is system properties, process environment, `.env.local`, `.env`,
application annotations, then the caller's fallback. Class declarations override package
declarations. Defaults are registered together, so placeholder values can refer to other
annotated defaults regardless of declaration order. Lookups never promote resolved defaults or file values to system properties; independent
annotations keep independent defaults. Configure the application before reading settings. This is bootstrap configuration for one application per JVM.

String annotation values also accept bare configuration names. For example,
`@EnvironmentProperty(name = "UPSTREAM_URL", value = "SERVICE_URL")` first checks
`UPSTREAM_URL` in the external sources above. If absent, it looks up `SERVICE_URL`
using the same source order, including registered application defaults. If that name
is absent too, `SERVICE_URL` remains literal. Explicit `${SERVICE_URL}` placeholders
and `${SERVICE_URL:-http://localhost:8081}` fallbacks continue to work.

Dedicated option annotations use the same rule: `@HttpServerOptions(host = "APP_BIND_HOST")`
checks `HTTP_HOST` first, then `APP_BIND_HOST`, then retains the literal annotation
text if neither exists. String-array entries resolve individually. A found value may
contain placeholders, but bare names are followed only once; explicit option overrides
and placeholder results are not reinterpreted as bare names. Empty configured values
remain empty, subject to each option's documented empty/inherit behavior.

Continue to use dedicated annotations such as `@VertX`, `@MetricsOptions`,
`@TelemetryOptions` and the web module's `@HttpServerOptions` for module configuration.
Include their declaring classes/packages in `IGuiceDiscovery` for SPI mode.

The [module annotation audit](../website/docs/configuration/ANNOTATION_TEXT.md) records
the same text lookup contract across GuicedEE modules, including scoped keys, arrays,
cloud defaults and metadata-only fields.
