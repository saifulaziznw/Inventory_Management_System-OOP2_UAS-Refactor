package ism.service;

import ism.model.User;

public interface Authenticable {
    boolean login(String username, String password);
    void    logout();
    boolean register(User user);
}
