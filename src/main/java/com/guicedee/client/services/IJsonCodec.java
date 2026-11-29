package com.guicedee.client.services;

import java.lang.reflect.Type;

/** Optional JSON representation contract. Implementations own their serialization library. */
public interface IJsonCodec extends IDefaultService<IJsonCodec> {
    String write(Object value);

    <T> T read(String json, Type type);

    <T> T convert(Object value, Type type);

    void update(Object target, Object source);

    default <T> T copy(T value, Type type) {
        return value == null ? null : read(write(value), type);
    }
}
