package com.uiescape.frontend.service;

@FunctionalInterface
public interface ServiceCallback<T> {

    void complete(T result, String error);
}
