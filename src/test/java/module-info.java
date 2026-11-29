module com.guicedee.inject.client.test {
    provides com.guicedee.client.services.IGuiceDiscovery with
            com.guicedee.client.test.DiscoveryTest.Index;

    uses com.guicedee.client.test.SpiFailureDiagnosticTest.TestService;

    provides com.guicedee.client.test.SpiFailureDiagnosticTest.TestService with
            com.guicedee.client.test.SpiFailureDiagnosticTest.FailedProvider,
            com.guicedee.client.test.SpiFailureDiagnosticTest.OtherProvider,
            com.guicedee.client.test.SpiFailureDiagnosticTest.HealthyProvider;

    requires com.guicedee.client;
    requires org.junit.jupiter.api;
    requires com.google.guice;
    requires tools.jackson.databind;
    requires org.apache.logging.log4j.core;
    requires org.apache.logging.log4j;
    requires io.vertx.core;
    requires io.smallrye.mutiny;

    opens com.guicedee.client.test to
            org.junit.platform.commons;
}
