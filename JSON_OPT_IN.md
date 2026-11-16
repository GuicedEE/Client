# Optional JSON representation

GuicedEE client, inject, Vert.x integration and web do not pull in Jackson or `json-representation` at runtime. Core exposes the library-neutral `com.guicedee.client.services.IJsonCodec` SPI. The JSON representation library owns Jackson, mapper bindings, serialization metadata and the Vert.x JSON codec.

Add the library to opt in (version managed by the GuicedEE BOM):

```xml
<dependency>
    <groupId>com.guicedee.modules.representations</groupId>
    <artifactId>json-representation</artifactId>
</dependency>
```

Its `IJsonCodec`, `IGuiceModule` and Vert.x `JsonFactory` providers are registered in both `module-info.java` and `META-INF/services`. A standard Java launch discovers them from the module path or classpath, in both scan and SPI-only discovery modes. No enable flag or manual mapper installation is required. Custom module layers must resolve/bind the providers and make their classloader visible to ServiceLoader; custom runtime images must include the providers.

Code using only the client SPI needs no Jackson imports:

```java
import com.guicedee.client.utils.JsonRepresentation;

String json = JsonRepresentation.require().write(value);
Order order = JsonRepresentation.require().read(json, Order.class);
```

Code using `IJsonRepresentation`, Jackson APIs or mapper keys directly must explicitly depend on the representation library and, for JPMS, declare:

```java
requires com.guicedee.jsonrepresentation;
opens my.app.dto to tools.jackson.databind;
```

Core startup, injection, native event-bus messages, plain HTTP responses and cloud JSON logging work without a JSON provider. POJO event codecs, JSON-to-POJO event parameters, `ICopyable.updateFrom` and Vert.x JSON operations need an installed representation. Core SPI access reports an actionable missing-provider error. `GlobalProperties.toString()` and telemetry attribute formatting retain a plain-string fallback. Other integrations that require JSON, such as REST, declare the dependency themselves and therefore opt their applications in.

## Migration

`ObjectBinderKeys` contains Jackson types and now lives in the representation library. Update imports from `com.guicedee.client.implementations.ObjectBinderKeys` to:

```java
import com.guicedee.modules.services.jsonrepresentation.ObjectBinderKeys;
```

This package move is a source and binary compatibility change: recompile consumers. The configured mapper is still bound with `@Named("Default")`; its binding name has not changed. `GuicedVertxJsonFactory`, `GuicedVertxJsonCodec` and `GuicedVertxJsonModule` keep their Java package, but are now supplied by the representation module. Direct users of those classes must add the representation dependency/read edge.

Core DTOs no longer carry Jackson annotations. The optional representation supplies their serialization settings and mixins, including websocket additional properties and suppression of event-publisher runtime state. Use the shared mapper (or `IJsonRepresentation.configureObjectMapper`) for this behavior. Existing qualified `opens ... to tools.jackson.databind` clauses are optional reflection permissions; they neither require nor resolve Jackson.

## Alternative providers

Implement `IJsonCodec` using your chosen library and register it under `com.guicedee.client.services.IJsonCodec` in both JPMS and the classpath service file. `JsonRepresentation.find()` resolves providers lazily once per JVM, choosing the lowest `sortOrder()` and then class name. Providers should keep construction lightweight and preserve generic `Type` information and deep-copy semantics. Restart after changing the provider set. The client SPI is independent of Vert.x's `JsonFactory`; a replacement that also handles Vert.x JSON must register that SPI as well.

The inject benchmark's `verify-json-optin.ps1` compiles an application against core only and checks all eight combinations of JSON present/absent, module path/classpath and SPI/scan discovery with real event-bus and HTTP requests.
