import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;

public class UIStyle {
    public static final Color PRIMARY = new Color(30, 58, 138);     // Deep Navy Blue
    public static final Color ACCENT = new Color(37, 99, 235);      // Modern Royal Blue
    public static final Color SUCCESS = new Color(22, 163, 74);     // Clean Emerald Green
    public static final Color DANGER = new Color(220, 38, 38);      // Soft Crimson Red
    public static final Color BG_LIGHT = new Color(241, 245, 249);  // Slate Gray Background
    public static final Color CARD_BG = Color.WHITE;
    public static final Color TEXT_DARK = new Color(15, 23, 42);
    public static final Color BORDER_GRAY = new Color(203, 213, 225);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SUB = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_REG = new Font("Segoe UI", Font.PLAIN, 13);

    public static JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JTextField createField() {
        JTextField tf = new JTextField();
        tf.setFont(FONT_REG);
        tf.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER_GRAY, 1, true),
            new EmptyBorder(6, 10, 6, 10)
        ));
        return tf;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_REG);
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(226, 232, 240));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT_DARK);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(TEXT_DARK);
        header.setPreferredSize(new Dimension(0, 35));
    }

    public static JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER_GRAY, 1, true),
            new EmptyBorder(16, 16, 16, 16)
        ));
        return card;
    }
}