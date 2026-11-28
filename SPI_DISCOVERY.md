# Explicit discovery with SPI

`IGuiceDiscovery` lives in `client`. It contributes classes and packages for annotation discovery without asking ClassGraph to enumerate the application's dependencies. It supplements the existing lifecycle, module, configurator and other ServiceLoader SPIs; keep registering those services with their own interfaces.

JSON is a separate opt-in SPI: add `json-representation` to install the `IJsonCodec`, mapper bindings and Vert.x JSON provider automatically. This works in either discovery mode and adds no Jackson dependency to core. See [JSON activation and migration](JSON_OPT_IN.md).

```java
public final class ApplicationDiscovery implements IGuiceDiscovery<ApplicationDiscovery> {
    @Override
    public Collection<Class<?>> classes() {
        return List.of(ApplicationOptions.class, OrderConsumer.class, OrderPublisher.class);
    }

    @Override
    public Collection<Package> packages() {
        return List.of(ApplicationPackageMarker.class.getPackage());
    }
}
```

Register it in both places to support modular and classpath launches:

```java
// module-info.java
requires com.guicedee.client;
provides com.guicedee.client.services.IGuiceDiscovery
    with my.app.ApplicationDiscovery;
```

```text
# META-INF/services/com.guicedee.client.services.IGuiceDiscovery
my.app.ApplicationDiscovery
```

Use a public no-argument constructor. Keep construction and metadata methods inexpensive: return class literals and packages, and do not resolve the injector, open connections, or start application services. Classes are not instantiated or initialized during metadata collection. The normal injection and reflection access requirements still apply: open application handler packages to the modules that inject or invoke them, including `com.google.guice` and `com.guicedee.vertx` where appropriate.

Choose the runtime mode through a system property or environment variable:

| `GUICEDEE_DISCOVERY_MODE` | Behavior |
| --- | --- |
| `spi` | Use only explicitly registered discovery classes/packages and existing service providers. Overrides legacy scan flags. Raw `getScanResult()` requests fail with a migration message. |
| `scan` (default) | Retain existing ClassGraph convenience discovery, augmented by explicit registrations. Existing scan flags, safe exclusions and overrides still apply. |

Start with `-DGUICEDEE_DISCOVERY_MODE=spi` once every annotation-driven application class is listed. An incomplete list cannot discover its own omissions. Register each handler, publisher, configuration class, and any class whose metadata is needed by a migrated consumer. A class also registers its own package's annotations; `packages()` adds package-only metadata. Registrations are deduplicated by class/package identity and collected once per process in provider sort order and class-name order. A failing discovery provider rejects startup; it does not silently fall back to scanning. Restart to change the registry.

The current adapters cover core service loading and Vert.x options, class/method event consumers, annotated/named publishers, class/package verticles, auth provider/options discovery, and Redis/gRPC options (including repeatable annotations). The opt-in `com.guicedee.microprofile:config` integration also discovers `@ConfigProperty` fields through registered classes and loads property resources without scanning in SPI mode. Core does not depend on that integration or `config-core`. Optional auth providers must be registered through their existing auth SPI or included as classes in this discovery SPI. Registering only their options does not create an unregistered provider in SPI mode.

REST now discovers resource classes, router paths and CORS metadata through this SPI; list each concrete top-level resource class in `classes()`. Persistence's Hibernate adapter accepts registered entities, embeddables, mapped superclasses, converters and package metadata while retaining explicit `persistence.xml` classes/mapping files and each unit's archive boundaries and exclusion settings. Telemetry options used by REST also support explicit class registration. See the REST and persistence modules' `SPI_DISCOVERY.md` guides.

Other integrations that still call raw `getScanResult()` need an adapter before they can run in SPI-only mode. Resource/file enumeration callbacks also require scan mode. Keep scan mode for those applications while migrating their consumers; no JAR recompression, generated index, AOT cache, or application-specific package exclusion is required for SPI discovery.

Framework adapters use `com.guicedee.client.utils.Discovery` for class annotations, method/field annotations, concrete implementations and repeatable class/package annotations. In scan mode it combines registered metadata with ClassGraph results; explicit package verticle metadata takes precedence over reconstructed scanner metadata.

When using scanning, `IGuiceContext.registerModule(Main.class)` selects the actual application module/layer or classpath JAR/directory. Register companion roots where needed. The inject module's `SCAN_SCOPE.md` documents `GUICEDEE_SCAN_SCOPE=registered|application|all`; these settings do not turn scanning back on in SPI-only mode.

### Opt-in provider failure types

For a local bootstrap investigation, set `GUICEDEE_SPI_FAILURE_DIAGNOSTIC` (or the
`guicedee.spi.failureDiagnostic` system property) to
`service.class.Name/provider.class.Name`. Optionally append
`;owner.class.Name#method,another.class.Name#method` to include observed origin
labels from that exact list. The setting defaults off. The diagnostic emits only
the matched provider and up to four throwable types before the normal logger
formats the failure. It neither enables a provider nor changes startup behavior.
