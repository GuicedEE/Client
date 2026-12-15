# Guiced Inject Client

[![Build](https://github.com/GuicedEE/Client/actions/workflows/build.yml/badge.svg)](https://github.com/GuicedEE/Client/actions/workflows/build.yml)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=GuicedEE_Client&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=GuicedEE_Client)
[![Maven Central](https://img.shields.io/maven-central/v/guiced.net/client)](https://github.com/GuicedEE/Client)

[![License](https://img.shields.io/badge/License-Apache%202.0-blue)](https://www.apache.org/licenses/LICENSE-2.0)
![Java 25+](https://img.shields.io/badge/Java-25%2B-green)
![Modular](https://img.shields.io/badge/Modular-Level3-green)
![Guice 7](https://img.shields.io/badge/Guice-7-green)
![Vert.X 5](https://img.shields.io/badge/Vert.x-5-green)

Dependency injection interfaces, lifecycle hooks, and scoping primitives for the [Guiced](https://github.com/GuicedEE) ecosystem.
Built on [Google Guice](https://github.com/google/guice) and fully modularized for JPMS (`com.guicedee.client`).

See [call-scope Uni lifecycle](docs/call-scope-uni-lifecycle.md) for completion,
reference release, and cancellation ownership.

This library is the **client SPI** — it defines the contracts that all Guiced modules program against without pulling in the full runtime.

## 📦 Installation

```xml
<dependency>
    <groupId>guiced.net</groupId>
    <artifactId>client</artifactId>
</dependency>
```

<details>
<summary>Gradle (Kotlin DSL)</summary>

```kotlin
implementation("guiced.net:client:2.7.0-SNAPSHOT")
```
</details>

## 🚀 Quick Start

Register your application module for classpath scanning, then let Guiced discover everything automatically:

```java
// Enable your module for classpath scanning
IGuiceContext.registerModuleForScanning.add("my.app");

// Bootstrap — modules and lifecycle hooks are discovered via ServiceLoader
IGuiceContext context = IGuiceContext.instance();
Injector injector = context.inject();

// Use managed instances
MyService svc = injector.getInstance(MyService.class);
```

Standard Guice injection works everywhere:

```java
@Inject
private MyService svc;

@Inject
public void onCreate() {
    // called after injection
}
```

Register your own module with a single JPMS `provides` directive:

```java
module my.app {
    requires com.guicedee.client;

    provides com.guicedee.client.services.lifecycle.IGuiceModule
        with my.app.AppModule;
}
```

## 🔄 Lifecycle

All lifecycle hooks implement `IDefaultService` — override `sortOrder()` to control execution order.

```
IGuicePreStartup  →  Injector created  →  IGuicePostStartup
                                                   ↓
                                          IGuicePreDestroy (shutdown)
```

| Interface | Runs |
|---|---|
| `IGuicePreStartup` | Before the injector is created |
| `IGuicePostStartup` | After the injector is created |
| `IGuicePreDestroy` | On shutdown or context teardown |

## 🔒 Scoping

`CallScope` provides request-style scoping that works outside of servlets — including reactive Mutiny pipelines.

| Class | Purpose |
|---|---|
| `CallScope` | Guice scope for per-request state |
| `CallScoper` | Opens and closes a scope boundary |
| `CallScopeUniInterceptor` | Propagates scope across Mutiny `Uni` chains |

## 🔌 SPI Contracts

| Interface | Purpose |
|---|---|
| `IGuiceContext` | Bootstrap, injection, and service loading |
| `IGuiceModule` | Contribute Guice bindings |
| `IGuiceProvider` | Supply the `IGuiceContext` implementation |
| `IGuiceConfigurator` | Configure classpath scanning and module filtering |
| `IGuiceDiscovery` | Register application classes and packages for [SPI discovery](SPI_DISCOVERY.md) |
| `IJsonCodec` | Optional JSON representation; see [activation and migration](JSON_OPT_IN.md) |

## 🗺️ Module Graph

```mermaid
flowchart LR
    com_guicedee_client["com.guicedee.client"]
    com_guicedee_client --> com_google_guice["com.google.guice"]
    com_guicedee_client --> io_github_classgraph["io.github.classgraph"]
    com_guicedee_client --> io_vertx_core["io.vertx.core"]
    com_guicedee_client --> io_smallrye_mutiny["io.smallrye.mutiny"]
```

## 📝 Logging — `LogUtils`

`LogUtils` provides one-call Log4j2 appender setup — no XML configuration files needed.
When the `CLOUD` environment variable is set, all layouts automatically switch to compact JSON for log aggregator ingestion.

```java
// ANSI-highlighted console output (local development)
LogUtils.addHighlightedConsoleLogger();

// Plain console output at a specific level
LogUtils.addConsoleLogger(Level.INFO);

// Rolling file logger (time + size based, auto-rollover on startup)
LogUtils.addFileRollingLogger("my-app", "logs");

// Dedicated logger with its own file — isolated from the root logger
Logger auditLog = LogUtils.getSpecificRollingLogger(
    "audit",        // logger name & file base
    "logs/audit",   // directory
    null,           // pattern (null = default)
    false           // additive — false keeps it out of the root logger
);
auditLog.info("User signed in");
```

| Method | What it does |
|---|---|
| `addConsoleLogger()` | Adds a stdout appender with a default pattern |
| `addHighlightedConsoleLogger()` | Adds a stdout appender with ANSI `%highlight` colors |
| `addFileRollingLogger(name, dir)` | Adds a rolling file appender (100 MB / daily rollover) |
| `addMinimalFileRollingLogger(name)` | Same as above with a `logs/` default directory |
| `getSpecificRollingLogger(…)` | Returns a named `Logger` with its own isolated rolling file |
| `addAppender(appender, level)` | Escape hatch — attach any Log4j2 `Appender` to the root logger |

## 🔍 Classpath Scanner Configuration

Guiced supports [explicit discovery through `IGuiceDiscovery`](SPI_DISCOVERY.md), with the contract in `client`. Set `GUICEDEE_DISCOVERY_MODE=spi` for adapted core/Vert.x applications with complete registrations. ClassGraph remains the compatibility default for applications using automatic discovery or integrations that still require raw scan metadata.
The scan scope is controlled through a set of SPI interfaces — implement them and register via `ServiceLoader` / JPMS `provides`.

### Module inclusions

Register application modules before injection with `IGuiceContext.registerModule(Main.class)`. Libraries can contribute resolved module names through the inclusion SPI.

```java
public class OrdersModuleInclusions implements IGuiceScanModuleInclusions<OrdersModuleInclusions> {
    @Override
    public Set<String> includeModules() {
        return Set.of("com.example.orders");
    }
}
```

### Package & path filtering

| SPI Interface | Method | Purpose |
|---|---|---|
| `IPackageContentsScanner` | `searchFor()` | Packages to **include** in the scan |
| `IPackageRejectListScanner` | `exclude()` | Packages to **exclude** from the scan |
| `IPathContentsScanner` | `searchFor()` | Resource paths to **include** |
| `IPathContentsRejectListScanner` | `searchFor()` | Resource paths to **exclude** |

### File content scanners

These fire during the ClassGraph scan and let you process matched resources inline:

| SPI Interface | Method | Match by |
|---|---|---|
| `IFileContentsScanner` | `onMatch()` | Exact file name (`Map<String, ByteArrayConsumer>`) |
| `IFileContentsPatternScanner` | `onMatch()` | Regex pattern (`Map<Pattern, ByteArrayConsumer>`) |

```java
public class LiquibaseFileScanner implements IFileContentsScanner {

    @Override
    public Map<String, ResourceList.ByteArrayConsumer> onMatch() {
        return Map.of("changelog.xml", (resource, bytes) -> {
            // process the matched resource bytes
        });
    }
}
```

## 🤝 Contributing

Issues and pull requests are welcome.

## 📄 License

[Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0)

### Embedded JPMS applications

An embedded launcher may register its actual application module with
`IGuiceContext.registerModule(Module)` and select it through
`Discovery.selectProcessConfigurationModule` before startup. The application
and client must share a layer. Child layers require the registered module
identity, and selecting a different application or conflicting entry remains
invalid. Set `GUICEDEE_LOG_DIRECTORY` per layer to keep rolling files separate.
The default directory remains `logs`.

### CI analysis runtime

SonarScanner uses the Java runtime already installed by CI to avoid a second
runtime download. The scan still needs a valid SonarCloud token. Check the
analysis step and snapshot publication separately from Maven verification.

## Snapshot verification

Pushes to master require Maven verification before snapshot publication.
Check the Actions summary for separate SonarCloud scanner failures and the
upload log for the timestamped snapshot. PR and release checks remain blocking.
