import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class CoursesSubjectsPanel extends JPanel {
    private DefaultTableModel courseModel, subjectModel;
    private JComboBox<String> cmbSubCourse;

    public CoursesSubjectsPanel() {
        setLayout(new BorderLayout());
        setBackground(UIStyle.BG_LIGHT);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UIStyle.FONT_SUB);
        tabs.addTab("Manage Courses", buildCoursesTab());
        tabs.addTab("Manage Subjects", buildSubjectsTab());
        add(tabs, BorderLayout.CENTER);
        refreshAll();
    }

    private JPanel buildCoursesTab() {
        JPanel p = new JPanel(new BorderLayout(15, 15));
        p.setBackground(UIStyle.BG_LIGHT);
        p.setBorder(new EmptyBorder(15, 5, 5, 5));

        JPanel formCard = UIStyle.createCard();
        formCard.setLayout(new GridLayout(1, 5, 12, 10));
        JTextField txtCode = UIStyle.createField();
        JTextField txtName = UIStyle.createField();
        JButton btnAdd = UIStyle.createButton("Add Course", UIStyle.SUCCESS);

        formCard.add(new JLabel("Course Code (e.g. BSIT):")); formCard.add(txtCode);
        formCard.add(new JLabel("Course Name:")); formCard.add(txtName);
        formCard.add(btnAdd);

        JPanel tableCard = UIStyle.createCard();
        tableCard.setLayout(new BorderLayout());
        courseModel = new DefaultTableModel(new String[]{"ID", "Course Code", "Full Course Name"}, 0);
        JTable tbl = new JTable(courseModel);
        UIStyle.styleTable(tbl);
        tableCard.add(new JScrollPane(tbl), BorderLayout.CENTER);

        btnAdd.addActionListener(e -> {
            if (txtCode.getText().isEmpty() || txtName.getText().isEmpty()) return;
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("INSERT INTO courses (course_code, course_name) VALUES (?, ?)")) {
                ps.setString(1, txtCode.getText().trim().toUpperCase());
                ps.setString(2, txtName.getText().trim());
                ps.executeUpdate();
                txtCode.setText(""); txtName.setText("");
                refreshAll();
                JOptionPane.showMessageDialog(this, "Course added!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        p.add(formCard, BorderLayout.NORTH);
        p.add(tableCard, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildSubjectsTab() {
        JPanel p = new JPanel(new BorderLayout(15, 15));
        p.setBackground(UIStyle.BG_LIGHT);
        p.setBorder(new EmptyBorder(15, 5, 5, 5));

        JPanel formCard = UIStyle.createCard();
        formCard.setLayout(new BorderLayout(10, 12));

        JPanel fields = new JPanel(new GridLayout(2, 4, 12, 12));
        fields.setBackground(Color.WHITE);
        JTextField txtSubCode = UIStyle.createField();
        JTextField txtSubTitle = UIStyle.createField();
        JTextField txtUnits = UIStyle.createField();
        txtUnits.setText("3");
        cmbSubCourse = new JComboBox<>();

        fields.add(new JLabel("Subject Code:")); fields.add(txtSubCode);
        fields.add(new JLabel("Subject Title:")); fields.add(txtSubTitle);
        fields.add(new JLabel("Units:")); fields.add(txtUnits);
        fields.add(new JLabel("Assigned Course:")); fields.add(cmbSubCourse);

        JButton btnAddSub = UIStyle.createButton("Add Subject", UIStyle.SUCCESS);
        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnWrap.setBackground(Color.WHITE);
        btnWrap.add(btnAddSub);

        formCard.add(fields, BorderLayout.CENTER);
        formCard.add(btnWrap, BorderLayout.SOUTH);

        JPanel tableCard = UIStyle.createCard();
        tableCard.setLayout(new BorderLayout());
        subjectModel = new DefaultTableModel(new String[]{"ID", "Code", "Subject Title", "Units", "Course"}, 0);
        JTable tbl = new JTable(subjectModel);
        UIStyle.styleTable(tbl);
        tableCard.add(new JScrollPane(tbl), BorderLayout.CENTER);

        btnAddSub.addActionListener(e -> {
            if (txtSubCode.getText().isEmpty() || txtSubTitle.getText().isEmpty() || cmbSubCourse.getSelectedItem() == null) return;
            int courseId = Integer.parseInt(cmbSubCourse.getSelectedItem().toString().split(" - ")[0]);
            String sql = "INSERT INTO subjects (subject_code, subject_title, units, course_id) VALUES (?, ?, ?, ?)";
            try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, txtSubCode.getText().trim().toUpperCase());
                ps.setString(2, txtSubTitle.getText().trim());
                ps.setInt(3, Integer.parseInt(txtUnits.getText().trim()));
                ps.setInt(4, courseId);
                ps.executeUpdate();
                txtSubCode.setText(""); txtSubTitle.setText("");
                refreshAll();
                JOptionPane.showMessageDialog(this, "Subject added!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        p.add(formCard, BorderLayout.NORTH);
        p.add(tableCard, BorderLayout.CENTER);
        return p;
    }

    public void refreshAll() {
        courseModel.setRowCount(0);
        subjectModel.setRowCount(0);
        cmbSubCourse.removeAllItems();
        try (Connection con = DBConnection.getConnection(); Statement st = con.createStatement()) {
            ResultSet rsC = st.executeQuery("SELECT * FROM courses");
            while (rsC.next()) {
                courseModel.addRow(new Object[]{rsC.getInt(1), rsC.getString(2), rsC.getString(3)});
                cmbSubCourse.addItem(rsC.getInt(1) + " - " + rsC.getString(2));
            }
            ResultSet rsS = st.executeQuery("SELECT s.subject_id, s.subject_code, s.subject_title, s.units, c.course_code " +
                                          "FROM subjects s LEFT JOIN courses c ON s.course_id = c.course_id");
            while (rsS.next()) {
                subjectModel.addRow(new Object[]{rsS.getInt(1), rsS.getString(2), rsS.getString(3), rsS.getInt(4), rsS.getString(5)});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Refresh Error: " + ex.getMessage());
        }
    }
}