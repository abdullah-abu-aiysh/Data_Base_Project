package com.animalrescue;

import com.animalrescue.ui.LoginFrame;
import java.awt.Font;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Starts the program: sets the look and an Arabic-friendly font, then opens the login screen.
 */
public class Main {

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // keep the default look if Nimbus is not available
        }
        UIManager.getLookAndFeelDefaults().put("defaultFont", new Font("Tahoma", Font.PLAIN, 14));

        // Arabic text for the buttons of message boxes
        UIManager.put("OptionPane.yesButtonText", "نعم");
        UIManager.put("OptionPane.noButtonText", "لا");
        UIManager.put("OptionPane.okButtonText", "موافق");
        UIManager.put("OptionPane.cancelButtonText", "إلغاء");

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
