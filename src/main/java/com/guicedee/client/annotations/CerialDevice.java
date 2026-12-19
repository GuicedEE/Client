package com.guicedee.client.annotations;

import java.lang.annotation.*;

/** Device name or property reference for a numeric serial port. */
@Repeatable(CerialDevices.class)
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.PACKAGE})
public @interface CerialDevice {
    int port();
    String value();
}
