package com.guicedee.client.annotations;

import java.lang.annotation.*;

/** Canonical lookup key for a client application defaults member. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface PropertyKey {
    /** Distinguishes omission from an explicit empty string. */
    String INHERIT = "\0";

    String value();
}
