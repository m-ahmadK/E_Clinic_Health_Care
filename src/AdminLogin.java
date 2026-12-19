import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;

public class AdminLogin extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTextField txtUser;
    private JPasswordField txtPass;

    
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                new AdminLogin().setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public AdminLogin() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Clinic administration");
        contentPane = new JPanel(new java.awt.BorderLayout());
        setContentPane(contentPane);
        JPanel form = new JPanel(new java.awt.GridLayout(0, 1, 0, 8));
        form.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));
        JLabel heading = new JLabel("Admin Portal", SwingConstants.CENTER);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 24f));
        heading.setForeground(PRIMARY_COLOR);
        form.add(heading);
        txtUser = new JTextField(24);
        txtPass = new JPasswordField(24);
        JLabel userLabel = new JLabel("Username");
        userLabel.setLabelFor(txtUser);
        userLabel.setDisplayedMnemonic('U');
        form.add(userLabel);
        form.add(txtUser);
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setLabelFor(txtPass);
        passwordLabel.setDisplayedMnemonic('P');
        form.add(passwordLabel);
        form.add(txtPass);
        JButton login = new JButton("Sign in");
        login.addActionListener(event -> checkLogin());
        form.add(login);
        getRootPane().setDefaultButton(login);
        JButton back = new JButton("Back");
        back.addActionListener(event -> {
            new FrontFrame().setVisible(true);
            dispose();
        });
        form.add(back);
        contentPane.add(form);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    private void checkLogin() {
        String user = txtUser.getText();
        String pass = new String(txtPass.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please enter both Username and Password.");
            return;
        }

        txtPass.setText("");
        String sql = "SELECT username, password FROM admin_login WHERE username=?";
        try (Connection con = ClinicDatabase.open();
             PreparedStatement query = con.prepareStatement(sql)) {
            query.setString(1, user);
            try (ResultSet rows = query.executeQuery()) {
                if (rows.next() && user.equals(rows.getString(1))
                        && Passwords.verify(pass, rows.getString(2))) {
                    new AdminPanel().setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid username or password.");
                }
            }
        } catch (java.sql.SQLException error) {
            JOptionPane.showMessageDialog(this, "Check the clinic database configuration.");
        }
    }
}
