import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.print.PrinterException;
import java.sql.*;

public class ReportsPanel extends JPanel {
    private DefaultTableModel reportModel;
    private JTable tblReport;
    private JTextField txtSearch;
    private JLabel lblSummary;

    public ReportsPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UIStyle.BG_LIGHT);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel filterCard = UIStyle.createCard();
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 0));
        txtSearch = UIStyle.createField();
        txtSearch.setPreferredSize(new Dimension(260, 34));
        JButton btnFilter = UIStyle.createButton("Search Records", UIStyle.ACCENT);
        JButton btnPrint = UIStyle.createButton("Print Report", UIStyle.PRIMARY);

        filterCard.add(new JLabel("Search Student or Course:"));
        filterCard.add(txtSearch);
        filterCard.add(btnFilter);
        filterCard.add(btnPrint);

        JPanel tableCard = UIStyle.createCard();
        tableCard.setLayout(new BorderLayout(10, 10));
        reportModel = new DefaultTableModel(
            new String[]{"Enroll ID", "Student ID", "Student Name", "Course", "Term", "Subjects", "Total Units"}, 0
        );
        tblReport = new JTable(reportModel);
        UIStyle.styleTable(tblReport);

        lblSummary = new JLabel("Total Enrollment Records: 0");
        lblSummary.setFont(UIStyle.FONT_SUB);
        lblSummary.setForeground(UIStyle.PRIMARY);

        tableCard.add(new JScrollPane(tblReport), BorderLayout.CENTER);
        tableCard.add(lblSummary, BorderLayout.SOUTH);

        add(filterCard, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);

        loadReports("");

        btnFilter.addActionListener(e -> loadReports(txtSearch.getText().trim()));
        btnPrint.addActionListener(e -> {
            try { tblReport.print(); } catch (PrinterException ex) { JOptionPane.showMessageDialog(this, "Print Error: " + ex.getMessage()); }
        });
    }

    public void loadReports(String keyword) {
        reportModel.setRowCount(0);
        String sql = "SELECT e.enrollment_id, s.student_id, s.full_name, c.course_code, " +
                     "CONCAT(e.school_year, ' (', e.semester, ')') AS term, " +
                     "COUNT(ed.subject_id) AS sub_count, IFNULL(SUM(sub.units), 0) AS total_units " +
                     "FROM enrollments e " +
                     "JOIN students s ON e.student_id = s.student_id " +
                     "LEFT JOIN courses c ON s.course_id = c.course_id " +
                     "LEFT JOIN enrollment_details ed ON e.enrollment_id = ed.enrollment_id " +
                     "LEFT JOIN subjects sub ON ed.subject_id = sub.subject_id " +
                     "WHERE s.full_name LIKE ? OR c.course_code LIKE ? OR s.student_id LIKE ? " +
                     "GROUP BY e.enrollment_id ORDER BY e.enrollment_id DESC";

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            String q = "%" + keyword + "%";
            ps.setString(1, q); ps.setString(2, q); ps.setString(3, q);
            ResultSet rs = ps.executeQuery();
            int count = 0;
            while (rs.next()) {
                reportModel.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getInt(6), rs.getInt(7)});
                count++;
            }
            lblSummary.setText("Total Enrollment Records: " + count);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }
}
