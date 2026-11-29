package com.guicedee.client.annotations;

import java.lang.annotation.*;

/**
 * An application-specific fallback for Environment resolution, below dot-env files.
 * Applied by GuiceApplication.run(Application.class); do not put production secrets in source.
 * Values support explicit {@code ${NAME:-fallback}} placeholders or bare configuration
 * names; unresolved bare names remain literal. External values for {@link #name()} win.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.PACKAGE})
@Repeatable(EnvironmentProperties.class)
public @interface EnvironmentProperty {
    String name();

    String value();
}
