package ism.controller;

import ism.exception.AuthenticationException;
import ism.model.User;
import ism.service.AuthService;

public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) { this.authService = authService; }

    public String login(String username, String password) {
        try { authService.login(username, password); return "OK"; }
        catch (AuthenticationException e) { return e.getMessage(); }
    }

    public String register(String username, String email, String password) {
        try { authService.register(new User(username, email, password)); return "OK"; }
        catch (AuthenticationException e) { return e.getMessage(); }
    }

    public String changeCredentials(String oldUser, String oldPass, String newUser, String newPass) {
        try { authService.changeCredentials(oldUser, oldPass, newUser, newPass); return "OK"; }
        catch (AuthenticationException e) { return e.getMessage(); }
    }

    public void logout()             { authService.logout(); }
    public User getCurrentUser()     { return authService.getCurrentUser(); }
    public boolean isLoggedIn()      { return authService.isLoggedIn(); }
}
