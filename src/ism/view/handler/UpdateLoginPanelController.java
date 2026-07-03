package ism.view.handler;

import ism.controller.AuthController;

import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Bertanggung jawab HANYA untuk tab "UPDATE LOGIN": memvalidasi input dan
 * mengganti username/password lewat {@link AuthController}.
 *
 * Dipisah dari Mainpage supaya Mainpage tidak lagi merangkap tanggung jawab
 * mengurus logic tab ini (Single Responsibility Principle).
 */
public class UpdateLoginPanelController {

    private final JTextField oldUsernameField;
    private final JPasswordField oldPasswordField;
    private final JTextField newUsernameField;
    private final JPasswordField newPasswordField;
    private final AuthController authController;

    public UpdateLoginPanelController(JTextField oldUsernameField, JPasswordField oldPasswordField,
                                       JTextField newUsernameField, JPasswordField newPasswordField,
                                       AuthController authController) {
        this.oldUsernameField = oldUsernameField;
        this.oldPasswordField = oldPasswordField;
        this.newUsernameField = newUsernameField;
        this.newPasswordField = newPasswordField;
        this.authController = authController;
    }

    /** Validasi form lalu ganti kredensial. Dipanggil dari tombol UPDATE. */
    public void changeCredentials() {
        String oldUsername = oldUsernameField.getText().trim();
        String oldPassword = new String(oldPasswordField.getPassword()).trim();
        String newUsername = newUsernameField.getText().trim();
        String newPassword = new String(newPasswordField.getPassword()).trim();

        if (oldUsername.isEmpty()) { JOptionPane.showMessageDialog(null, "ENTER USERNAME"); return; }
        if (oldPassword.isEmpty()) { JOptionPane.showMessageDialog(null, "ENTER PASSWORD"); return; }
        if (newUsername.isEmpty()) { JOptionPane.showMessageDialog(null, "ENTER NEW USERNAME"); return; }
        if (newPassword.isEmpty()) { JOptionPane.showMessageDialog(null, "ENTER NEW PASSWORD"); return; }

        String result = authController.changeCredentials(oldUsername, oldPassword, newUsername, newPassword);
        if (result.equals("OK")) {
            JOptionPane.showMessageDialog(null, "UPDATED SUCCESSFULLY");
        } else {
            JOptionPane.showMessageDialog(null, result);
        }
    }
}
