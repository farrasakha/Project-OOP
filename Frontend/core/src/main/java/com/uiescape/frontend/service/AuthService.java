package com.uiescape.frontend.service;

public interface AuthService {

    String login(String username, String password);

    String register(String username, String password);

    String getCurrentUser();

    boolean isLoggedIn();

    void logout();
}
