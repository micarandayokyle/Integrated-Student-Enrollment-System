import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class EnrollmentPanel extends JPanel {
    private JComboBox<String> cmbStudents, cmbSubjects, cmbSemester;
    private JTextField txtSchoolYear;
    private DefaultTableModel cartModel;
    private JTable tblCart;

    public EnrollmentPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UIStyle.BG_LIGHT);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel formCard = UIStyle.createCard();
        formCard.setLayout(new BorderLayout(10, 12));

        JPanel fields = new JPanel(new GridLayout(2, 4, 12, 12));
        fields.setBackground(Color.WHITE);
        cmbStudents = new JComboBox<>();
        cmbSubjects = new JComboBox<>();
        txtSchoolYear = UIStyle.createField();
        txtSchoolYear.setText("2026-2027");
        cmbSemester = new JComboBox<>(new String[]{"1st Semester", "2nd Semester", "Summer"});

        fields.add(new JLabel("Select Student:")); fields.add(cmbStudents);
        fields.add(new JLabel("School Year:")); fields.add(txtSchoolYear);
        fields.add(new JLabel("Select Subject:")); fields.add(cmbSubjects);
        fields.add(new JLabel("Semester:")); fields.add(cmbSemester);

        JPanel topBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        topBtns.setBackground(Color.WHITE);
        JButton btnRefresh = UIStyle.createButton("Reload Lists", UIStyle.PRIMARY);
        JButton btnAddSub = UIStyle.createButton("+ Add Subject to Load", UIStyle.ACCENT);
        topBtns.add(btnRefresh); topBtns.add(btnAddSub);

        formCard.add(fields, BorderLayout.CENTER);
        formCard.add(topBtns, BorderLayout.SOUTH);

        JPanel tableCard = UIStyle.createCard();
        tableCard.setLayout(new BorderLayout(10, 10));
        cartModel = new DefaultTableModel(new String[]{"Subject ID", "Selected Subject"}, 0);
        tblCart = new JTable(cartModel);
        UIStyle.styleTable(tblCart);

        JButton btnEnroll = UIStyle.createButton("Confirm & Save Enrollment", UIStyle.SUCCESS);
        JPanel bottomWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottomWrap.setBackground(Color.WHITE);
        bottomWrap.add(btnEnroll);

        tableCard.add(new JScrollPane(tblCart), BorderLayout.CENTER);
        tableCard.add(bottomWrap, BorderLayout.SOUTH);

        add(formCard, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);

        loadDropdowns();

        btnRefresh.addActionListener(e -> loadDropdowns());
        btnAddSub.addActionListener(e -> addSubjectToCart());
        btnEnroll.addActionListener(e -> saveEnrollment());
    }

    public void loadDropdowns() {
        cmbStudents.removeAllItems();
        cmbSubjects.removeAllItems();
        try (Connection con = DBConnection.getConnection(); Statement st = con.createStatement()) {
            ResultSet rs1 = st.executeQuery("SELECT student_id, full_name FROM students");
            while (rs1.next()) cmbStudents.addItem(rs1.getString(1) + " - " + rs1.getString(2));

            ResultSet rs2 = st.executeQuery("SELECT subject_id, subject_code, subject_title FROM subjects");
            while (rs2.next()) cmbSubjects.addItem(rs2.getInt(1) + " - " + rs2.getString(2) + ": " + rs2.getString(3));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }

    private void addSubjectToCart() {
        if (cmbSubjects.getSelectedItem() == null) return;
        String selected = cmbSubjects.getSelectedItem().toString();
        String subId = selected.split(" - ")[0];
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            if (cartModel.getValueAt(i, 0).toString().equals(subId)) {
                JOptionPane.showMessageDialog(this, "Subject already in list!");
                return;
            }
        }
        cartModel.addRow(new Object[]{subId, selected});
    }

    private void saveEnrollment() {
        if (cmbStudents.getSelectedItem() == null || cartModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Select a student and add at least one subject.");
            return;
        }
        String studentId = cmbStudents.getSelectedItem().toString().split(" - ")[0];
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            PreparedStatement psHead = con.prepareStatement(
                "INSERT INTO enrollments (student_id, school_year, semester) VALUES (?, ?, ?)", Statement.RETURN_GENERATED_KEYS);
            psHead.setString(1, studentId);
            psHead.setString(2, txtSchoolYear.getText().trim());
            psHead.setString(3, cmbSemester.getSelectedItem().toString());
            psHead.executeUpdate();

            ResultSet keys = psHead.getGeneratedKeys();
            keys.next();
            int enrollmentId = keys.getInt(1);

            PreparedStatement psDet = con.prepareStatement("INSERT INTO enrollment_details (enrollment_id, subject_id) VALUES (?, ?)");
            for (int i = 0; i < cartModel.getRowCount(); i++) {
                psDet.setInt(1, enrollmentId);
                psDet.setInt(2, Integer.parseInt(cartModel.getValueAt(i, 0).toString()));
                psDet.addBatch();
            }
            psDet.executeBatch();
            con.commit();

            JOptionPane.showMessageDialog(this, "Enrollment Confirmed! Transaction #" + enrollmentId);
            cartModel.setRowCount(0);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}