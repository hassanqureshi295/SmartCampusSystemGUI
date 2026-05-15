package gui.login;

import model.base.User;
import model.academic.Student;
import model.academic.Teacher;
import model.user.Admin;
import main.CampusSystem;

import javax.swing.*;
import java.awt.*;

/**
 * Login dialog shown at startup.
 * Returns the authenticated User so MainDashboard can adapt its view.
 */
public class LoginDialog extends JDialog {

    private CampusSystem system;
    private User loggedInUser = null;

    private JTextField idField;
    private JPasswordField pwField;
    private JComboBox<String> roleCombo;
    private JButton loginButton;
    private JLabel statusLabel;

    public LoginDialog(CampusSystem system) {
        super((Frame) null, "Smart Campus — Login", true);
        this.system = system;
        buildUI();
        pack();
        setLocationRelativeTo(null);
        setResizable(false);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));

        // --- header ---
        JPanel header = new JPanel();
        header.setBackground(utils.Theme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        JLabel title = new JLabel("Smart Campus System");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        header.add(title);
        root.add(header, BorderLayout.NORTH);

        // --- form ---
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(24, 32, 12, 32));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        roleCombo = new JComboBox<>(new String[]{"Admin", "Teacher", "Student"});
        idField   = new JTextField(18);
        pwField   = new JPasswordField(18);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        form.add(new JLabel("Login as:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(roleCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        form.add(new JLabel("User ID:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(idField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        form.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(pwField, gbc);

        statusLabel = new JLabel(" ");
        statusLabel.setForeground(Color.RED);
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.PLAIN, 12f));
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        form.add(statusLabel, gbc);

        root.add(form, BorderLayout.CENTER);

        // --- footer ---
        loginButton = new JButton("Secure Login");
        // We let UIManager handle the core button style, but we can override font size
        loginButton.setFont(loginButton.getFont().deriveFont(Font.BOLD, 14f));

        // allow Enter key to submit
        getRootPane().setDefaultButton(loginButton);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        footer.add(loginButton);

        // hint label
        JLabel hint = new JLabel("<html><center><small>Default admin: ID=A1, Password=1234<br>" +
                "Default teacher: ID=T1, Password=1234<br>" +
                "Default student: ID=S1, Password=1234</small></center></html>");
        hint.setForeground(Color.GRAY);
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel hintPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        hintPanel.add(hint);
        footer.add(hintPanel);

        root.add(footer, BorderLayout.SOUTH);

        loginButton.addActionListener(e -> attemptLogin());
        setContentPane(root);
    }

    private void attemptLogin() {
        String role = (String) roleCombo.getSelectedItem();
        String id   = idField.getText().trim();
        String pw   = new String(pwField.getPassword()).trim();

        if (id.isEmpty() || pw.isEmpty()) {
            statusLabel.setText("Please enter ID and Password.");
            return;
        }

        User found = findUser(role, id);

        if (found == null) {
            statusLabel.setText("User not found.");
            return;
        }

        if (!found.authenticate(pw)) {
            statusLabel.setText("Incorrect password.");
            return;
        }

        String expectedRole = switch (role) {
            case "Admin" -> "ADMIN";
            case "Teacher" -> "TEACHER";
            case "Student" -> "STUDENT";
            default -> "";
        };
        if (!found.getRole().equalsIgnoreCase(expectedRole)) {
            statusLabel.setText("Selected role does not match this account.");
            return;
        }

        loggedInUser = found;
        system.getAccessManager().login(found, pw);
        dispose();
    }

    private User findUser(String role, String id) {
        switch (role) {
            case "Admin":
                Admin admin = system.getAdmin();
                if (admin.getUserId().equals(id)) return admin;
                break;
            case "Teacher":
                for (Teacher t : system.getTeacherRepo().getAll())
                    if (t.getUserId().equals(id)) return t;
                break;
            case "Student":
                for (Student s : system.getStudentRepo().getAll())
                    if (s.getUserId().equals(id)) return s;
                break;
        }
        return null;
    }

    /** @return the logged-in user, or null if dialog was closed without login */
    public User getLoggedInUser() {
        return loggedInUser;
    }
}
