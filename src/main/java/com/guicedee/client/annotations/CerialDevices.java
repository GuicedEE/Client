package com.guicedee.client.annotations;

import java.lang.annotation.*;

/** Container for repeated serial device declarations. */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.PACKAGE})
public @interface CerialDevices {
    CerialDevice[] value();
}
