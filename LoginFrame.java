import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class LoginFrame extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;

    public LoginFrame() {
        setTitle("ISES — Registrar Login");
        setSize(420, 480);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIStyle.BG_LIGHT);
        root.setBorder(new EmptyBorder(30, 30, 30, 30));

        JPanel card = UIStyle.createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(30, 28, 30, 28));

       
        JLabel lblTitle = new JLabel("ISES PORTAL");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(UIStyle.PRIMARY);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel("Integrated Student Enrollment System");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(Color.GRAY);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(lblTitle);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(lblSub);
        card.add(Box.createRigidArea(new Dimension(0, 28)));

        
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(UIStyle.FONT_SUB);
        lblUser.setForeground(UIStyle.TEXT_DARK);
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtUsername = UIStyle.createField();
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtUsername.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(lblUser);
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(txtUsername);
        card.add(Box.createRigidArea(new Dimension(0, 18)));

       
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(UIStyle.FONT_SUB);
        lblPass.setForeground(UIStyle.TEXT_DARK);
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtPassword = new JPasswordField();
        txtPassword.setFont(UIStyle.FONT_REG);
        txtPassword.setBorder(txtUsername.getBorder());
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(lblPass);
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(txtPassword);
        card.add(Box.createRigidArea(new Dimension(0, 28)));

      
        JButton btnLogin = UIStyle.createButton("Sign In to Dashboard", UIStyle.ACCENT);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(btnLogin);
        root.add(card, BorderLayout.CENTER);
        add(root);

        
        getRootPane().setDefaultButton(btnLogin);
        btnLogin.addActionListener(e -> authenticate());
    }

    private void authenticate() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.", "Missing Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "SELECT role FROM users WHERE username = ? AND password = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user);
            ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Welcome, " + user + " (" + rs.getString("role") + ")!", "Login Successful", JOptionPane.INFORMATION_MESSAGE);
                this.dispose(); // Close LoginFrame
                new MainFrame().setVisible(true); 
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                txtPassword.setText("");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
