package com.guicedee.client.scopes;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Mutable properties carried across a {@link CallScope}.
 * <p>
 * Used to record scope provenance, additional metadata, and diagnostic touches.
 * Serialization requires the configured property map, its keys, and its values to be serializable.
 */
@CallScope
@Getter
@Setter
@Accessors(chain = true)
public class CallScopeProperties implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Creates new call scope properties with default values.
     */
    public CallScopeProperties() {
        // Field initializers supply independent mutable state for each call.
    }

    /**
     * The source of the call scope entry
     */
    private CallScopeSource source = CallScopeSource.Unknown;
    /**
     * Any properties to carry within the call scope
     */
    private Map<Object, Object> properties = new HashMap<>();

    /**
     * Ordered list of locations where this scope was touched (creation, bounces, Uni starts).
     */
    private List<String> touches = Collections.synchronizedList(new ArrayList<>());

    public CallScopeProperties setTouches(List<String> touches) {
        this.touches = Collections.synchronizedList(new ArrayList<>(touches));
        return this;
    }
}
