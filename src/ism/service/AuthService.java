package ism.service;

import ism.dao.UserDAO;
import ism.exception.AuthenticationException;
import ism.model.User;

public class AuthService implements Authenticable {

    private final UserDAO userDAO;
    private User currentUser;

    public AuthService(UserDAO userDAO) { this.userDAO = userDAO; }

    @Override
    public boolean login(String username, String password) {
        if (username == null || username.isEmpty())
            throw new AuthenticationException("Username tidak boleh kosong.");
        if (password == null || password.isEmpty())
            throw new AuthenticationException("Password tidak boleh kosong.");
        User found = userDAO.findByCredentials(username, password);
        if (found == null) throw new AuthenticationException("Username atau password salah.");
        this.currentUser = found;
        return true;
    }

    @Override
    public void logout() { this.currentUser = null; }

    @Override
    public boolean register(User user) {
        if (user.getUsername() == null || user.getUsername().isEmpty())
            throw new AuthenticationException("Username tidak boleh kosong.");
        if (userDAO.findById(user.getUsername()) != null)
            throw new AuthenticationException("Username '" + user.getUsername() + "' sudah digunakan.");
        return userDAO.save(user);
    }

    /** Mengganti username dan password (sesuai fitur jButton18 di Mainpage lama) */
    public boolean changeCredentials(String oldUsername, String oldPassword,
                                     String newUsername, String newPassword) {
        boolean ok = userDAO.updateCredentials(oldUsername, oldPassword, newUsername, newPassword);
        if (!ok) throw new AuthenticationException("Username atau password lama tidak sesuai.");
        return true;
    }

    public User getCurrentUser() { return currentUser; }
    public boolean isLoggedIn()  { return currentUser != null; }
}
