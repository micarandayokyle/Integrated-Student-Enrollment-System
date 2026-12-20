import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame {
    private CardLayout cardLayout = new CardLayout();
    private JPanel contentPanel = new JPanel(cardLayout);
    private JLabel lblPageTitle = new JLabel("Student Records Management");

    public MainFrame() {
        setTitle("ISES — Integrated Student Enrollment System");
        setSize(1120, 680);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UIStyle.PRIMARY);
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBorder(new EmptyBorder(25, 16, 25, 16));

        JLabel lblBrand = new JLabel("ISES PORTAL");
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblBrand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel("Registrar Office System");
        lblSub.setForeground(new Color(191, 219, 254));
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(lblBrand);
        sidebar.add(lblSub);
        sidebar.add(Box.createRigidArea(new Dimension(0, 35)));

        JButton btnStudents = createSidebarBtn("  Students");
        JButton btnCourses = createSidebarBtn("  Courses & Subjects");
        JButton btnEnroll = createSidebarBtn("  Enrollment");
        JButton btnReports = createSidebarBtn("  Enrollment Reports");

        sidebar.add(btnStudents);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnCourses);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnEnroll);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnReports);

        
        JPanel headerBar = new JPanel(new BorderLayout());
        headerBar.setBackground(Color.WHITE);
        headerBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, UIStyle.BORDER_GRAY),
            new EmptyBorder(15, 25, 15, 25)
        ));
        lblPageTitle.setFont(UIStyle.FONT_TITLE);
        lblPageTitle.setForeground(UIStyle.TEXT_DARK);
        headerBar.add(lblPageTitle, BorderLayout.WEST);

        // Panels
        StudentsPanel studentsPanel = new StudentsPanel();
        CoursesSubjectsPanel coursesPanel = new CoursesSubjectsPanel();
        EnrollmentPanel enrollmentPanel = new EnrollmentPanel();
        ReportsPanel reportsPanel = new ReportsPanel();

        contentPanel.setBackground(UIStyle.BG_LIGHT);
        contentPanel.add(studentsPanel, "STUDENTS");
        contentPanel.add(coursesPanel, "COURSES");
        contentPanel.add(enrollmentPanel, "ENROLL");
        contentPanel.add(reportsPanel, "REPORTS");

        btnStudents.addActionListener(e -> {
            lblPageTitle.setText("Student Records Management");
            studentsPanel.loadCourses();
            cardLayout.show(contentPanel, "STUDENTS");
        });
        btnCourses.addActionListener(e -> {
            lblPageTitle.setText("Courses & Subject Curriculum");
            coursesPanel.refreshAll();
            cardLayout.show(contentPanel, "COURSES");
        });
        btnEnroll.addActionListener(e -> {
            lblPageTitle.setText("Student Subject Enrollment");
            enrollmentPanel.loadDropdowns();
            cardLayout.show(contentPanel, "ENROLL");
        });
        btnReports.addActionListener(e -> {
            lblPageTitle.setText("Official Enrollment Reports");
            reportsPanel.loadReports("");
            cardLayout.show(contentPanel, "REPORTS");
        });

        JPanel rightWrapper = new JPanel(new BorderLayout());
        rightWrapper.add(headerBar, BorderLayout.NORTH);
        rightWrapper.add(contentPanel, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(rightWrapper, BorderLayout.CENTER);
    }

    private JButton createSidebarBtn(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBackground(new Color(37, 70, 160));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setBorder(new EmptyBorder(10, 14, 10, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
    public static void main(String[] args){
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }

}