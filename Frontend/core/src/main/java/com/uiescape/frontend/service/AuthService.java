package com.uiescape.frontend.service;

public interface AuthService {

    void register(
        String username,
        String password,
        ServiceCallback<String> callback
    );

    void login(
        String username,
        String password,
        ServiceCallback<String> callback
    );
}
