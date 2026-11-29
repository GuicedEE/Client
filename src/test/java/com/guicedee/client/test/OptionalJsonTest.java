package com.guicedee.client.test;

import com.guicedee.client.utils.GlobalProperties;
import com.guicedee.client.utils.JsonRepresentation;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OptionalJsonTest {
    @Test
    void coreDoesNotInstallAJsonImplementation() {
        assertTrue(JsonRepresentation.find().isEmpty());
        var missing = assertThrows(IllegalStateException.class, JsonRepresentation::require);
        assertTrue(missing.getMessage().contains("json-representation"));
    }

    @Test
    void globalPropertiesRemainUsableWithoutJson() {
        var properties = new GlobalProperties();
        properties.addProperty("group", "name", "value");
        assertEquals("value", properties.getProperty("group", "name"));
        assertTrue(properties.toString().contains("name=value"));
    }
}
