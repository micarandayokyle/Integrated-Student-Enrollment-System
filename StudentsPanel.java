import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StudentsPanel extends JPanel {
    private JTextField txtId, txtName, txtContact;
    private JComboBox<String> cmbCourse, cmbYear;
    private DefaultTableModel model;
    private JTable table;

    public StudentsPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UIStyle.BG_LIGHT);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel formCard = UIStyle.createCard();
        formCard.setLayout(new BorderLayout(10, 15));

        JPanel fields = new JPanel(new GridLayout(2, 6, 12, 12));
        fields.setBackground(Color.WHITE);
        txtId = UIStyle.createField();
        txtName = UIStyle.createField();
        cmbCourse = new JComboBox<>();
        cmbYear = new JComboBox<>(new String[]{"1", "2", "3", "4"});
        txtContact = UIStyle.createField();

        fields.add(new JLabel("Student ID:")); fields.add(txtId);
        fields.add(new JLabel("Full Name:")); fields.add(txtName);
        fields.add(new JLabel("Course:")); fields.add(cmbCourse);
        fields.add(new JLabel("Year Level:")); fields.add(cmbYear);
        fields.add(new JLabel("Contact No:")); fields.add(txtContact);
        fields.add(new JLabel("")); fields.add(new JLabel(""));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setBackground(Color.WHITE);
        JButton btnAdd = UIStyle.createButton("Add Student", UIStyle.SUCCESS);
        JButton btnUpdate = UIStyle.createButton("Update Record", UIStyle.ACCENT);
        JButton btnDelete = UIStyle.createButton("Delete", UIStyle.DANGER);
        actions.add(btnAdd); actions.add(btnUpdate); actions.add(btnDelete);

        formCard.add(fields, BorderLayout.CENTER);
        formCard.add(actions, BorderLayout.SOUTH);

        JPanel tableCard = UIStyle.createCard();
        tableCard.setLayout(new BorderLayout());
        model = new DefaultTableModel(new String[]{"Student ID", "Full Name", "Course", "Year Level", "Contact No."}, 0);
        table = new JTable(model);
        UIStyle.styleTable(table);
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);

        add(formCard, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);

        loadCourses();
        loadStudents();

        btnAdd.addActionListener(e -> executeStudent("INSERT"));
        btnUpdate.addActionListener(e -> executeStudent("UPDATE"));
        btnDelete.addActionListener(e -> deleteStudent());

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtId.setText(model.getValueAt(row, 0).toString());
                txtName.setText(model.getValueAt(row, 1).toString());
                cmbYear.setSelectedItem(model.getValueAt(row, 3).toString());
                txtContact.setText(model.getValueAt(row, 4).toString());
            }
        });
    }

    public void loadCourses() {
        cmbCourse.removeAllItems();
        try (Connection con = DBConnection.getConnection(); Statement st = con.createStatement()) {
            ResultSet rs = st.executeQuery("SELECT course_id, course_code FROM courses");
            while (rs.next()) cmbCourse.addItem(rs.getInt(1) + " - " + rs.getString(2));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }

    private void loadStudents() {
        model.setRowCount(0);
        String sql = "SELECT s.student_id, s.full_name, c.course_code, s.year_level, s.contact " +
                     "FROM students s LEFT JOIN courses c ON s.course_id = c.course_id";
        try (Connection con = DBConnection.getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) model.addRow(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getString(5)});
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void executeStudent(String mode) {
        if (txtId.getText().isEmpty() || txtName.getText().isEmpty() || cmbCourse.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please complete all required fields.");
            return;
        }
        int courseId = Integer.parseInt(cmbCourse.getSelectedItem().toString().split(" - ")[0]);
        String sql = mode.equals("INSERT")
            ? "INSERT INTO students (full_name, course_id, year_level, contact, student_id) VALUES (?, ?, ?, ?, ?)"
            : "UPDATE students SET full_name=?, course_id=?, year_level=?, contact=? WHERE student_id=?";

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtName.getText().trim());
            ps.setInt(2, courseId);
            ps.setInt(3, Integer.parseInt(cmbYear.getSelectedItem().toString()));
            ps.setString(4, txtContact.getText().trim());
            ps.setString(5, txtId.getText().trim());
            ps.executeUpdate();
            loadStudents();
            JOptionPane.showMessageDialog(this, "Student record saved!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteStudent() {
        if (txtId.getText().isEmpty()) return;
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("DELETE FROM students WHERE student_id=?")) {
            ps.setString(1, txtId.getText().trim());
            ps.executeUpdate();
            loadStudents();
            JOptionPane.showMessageDialog(this, "Student deleted.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}