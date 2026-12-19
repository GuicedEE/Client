package com.guicedee.client.annotations;

import java.lang.annotation.*;

/**
 * Application class or package defaults consumed by Environment.configureApplication.
 * Supply literals, bare property names or placeholders. Omitted members inherit
 * consumer defaults and explicit external settings always take precedence.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.PACKAGE})
public @interface HttpsDefaults {
    @PropertyKey("HTTPS_KEYSTORE")
    String httpsKeystore() default PropertyKey.INHERIT;

    @PropertyKey("HTTPS_KEYSTORE_TYPE")
    String httpsKeystoreType() default PropertyKey.INHERIT;

    @PropertyKey("HTTPS_KEYSTORE_PASSWORD")
    String httpsKeystorePassword() default PropertyKey.INHERIT;
}
