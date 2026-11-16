package com.guicedee.client.annotations;

import java.lang.annotation.*;

/** Container for repeatable application environment defaults. */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.PACKAGE})
public @interface EnvironmentProperties {
    EnvironmentProperty[] value();
}
