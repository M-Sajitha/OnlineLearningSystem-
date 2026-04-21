import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class OnlineLearningGUI {

    static final String DB_URL = "jdbc:mysql://localhost:3306/OnlineLearning?useSSL=false&serverTimezone=UTC";
    static final String USER = "root";
    static final String PASS = "dbms";

    boolean darkMode = false;

    public OnlineLearningGUI() {

        JFrame frame = new JFrame("Online Learning System");
        frame.setSize(1000, 600);
        frame.setLayout(new BorderLayout());

        // HEADER
        JLabel title = new JLabel("ONLINE LEARNING SYSTEM", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setOpaque(true);
        title.setBackground(new Color(76, 175, 80));
        title.setForeground(Color.WHITE);
        title.setPreferredSize(new Dimension(100, 60));

        // DARK MODE BUTTON
        JButton darkBtn = new JButton("🌙");
        darkBtn.addActionListener(e -> {
            darkMode = !darkMode;
            frame.getContentPane().setBackground(darkMode ? Color.DARK_GRAY : Color.WHITE);
        });

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(title, BorderLayout.CENTER);
        topPanel.add(darkBtn, BorderLayout.EAST);

        frame.add(topPanel, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();

        tabs.add("Students", createPanel("Students"));
        tabs.add("Courses", createPanel("Courses"));
        tabs.add("Enrollments", createPanel("Enrollments"));

        frame.add(tabs);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    JPanel createPanel(String tableName) {

        JPanel panel = new JPanel(new BorderLayout());

        DefaultTableModel model = new DefaultTableModel();
        JTable table = new JTable(model);

        // TABLE STYLE
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setBackground(new Color(76, 175, 80));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setAutoCreateRowSorter(true);

        JScrollPane scroll = new JScrollPane(table);

        // SEARCH BAR
        JTextField search = new JTextField();
        search.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        search.setBorder(BorderFactory.createTitledBorder("Search"));

        TableRowSorter<TableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        search.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                sorter.setRowFilter(RowFilter.regexFilter(search.getText()));
            }
        });

        // BUTTON PANEL
        JPanel btnPanel = new JPanel();

        JButton load = createButton("Load");
        JButton add = createButton("Add");
        JButton update = createButton("Update");
        JButton delete = createButton("Delete");

        btnPanel.add(load);
        btnPanel.add(add);
        btnPanel.add(update);
        btnPanel.add(delete);

        // LOAD
        load.addActionListener(e -> loadData(model, tableName));

        // ADD
        add.addActionListener(e -> {
            insertData(tableName);
            loadData(model, tableName);
            JOptionPane.showMessageDialog(null, "Added Successfully!");
        });

        // UPDATE
        update.addActionListener(e -> {
            updateData(table, model, tableName);
            loadData(model, tableName);
            JOptionPane.showMessageDialog(null, "Updated Successfully!");
        });

        // DELETE
        delete.addActionListener(e -> {
            deleteData(table, model, tableName);
            loadData(model, tableName);
            JOptionPane.showMessageDialog(null, "Deleted Successfully!");
        });

        panel.add(search, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    void loadData(DefaultTableModel model, String tableName) {
        model.setRowCount(0);
        try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS);
             Statement s = c.createStatement()) {

            ResultSet rs = s.executeQuery("SELECT * FROM " + tableName);
            ResultSetMetaData md = rs.getMetaData();

            int col = md.getColumnCount();
            String[] cols = new String[col];

            for (int i = 0; i < col; i++)
                cols[i] = md.getColumnName(i + 1);

            model.setColumnIdentifiers(cols);

            while (rs.next()) {
                Object[] row = new Object[col];
                for (int i = 0; i < col; i++)
                    row[i] = rs.getObject(i + 1);

                model.addRow(row);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    void insertData(String tableName) {
        try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS)) {

            if (tableName.equals("Students")) {
                PreparedStatement ps = c.prepareStatement("INSERT INTO Students VALUES (?,?,?,?)");

                ps.setInt(1, Integer.parseInt(JOptionPane.showInputDialog("ID")));
                ps.setString(2, JOptionPane.showInputDialog("Name"));
                ps.setString(3, JOptionPane.showInputDialog("Email"));
                ps.setString(4, JOptionPane.showInputDialog("Course"));

                ps.executeUpdate();
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    void updateData(JTable table, DefaultTableModel model, String tableName) {
        int row = table.getSelectedRow();
        if (row == -1) return;

        row = table.convertRowIndexToModel(row);

        try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS)) {

            if (tableName.equals("Students")) {
                int id = (int) model.getValueAt(row, 0);

                PreparedStatement ps = c.prepareStatement(
                        "UPDATE Students SET name=?, email=?, course_enrolled=? WHERE student_id=?");

                ps.setString(1, JOptionPane.showInputDialog("Name", model.getValueAt(row,1)));
                ps.setString(2, JOptionPane.showInputDialog("Email", model.getValueAt(row,2)));
                ps.setString(3, JOptionPane.showInputDialog("Course", model.getValueAt(row,3)));
                ps.setInt(4, id);

                ps.executeUpdate();
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    void deleteData(JTable table, DefaultTableModel model, String tableName) {
        int row = table.getSelectedRow();
        if (row == -1) return;

        row = table.convertRowIndexToModel(row);

        try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS)) {

            PreparedStatement ps = c.prepareStatement(
                    "DELETE FROM Students WHERE student_id=?");

            ps.setInt(1, (int) model.getValueAt(row, 0));
            ps.executeUpdate();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(76, 175, 80));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));

        // HOVER EFFECT
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(56, 142, 60));
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(new Color(76, 175, 80));
            }
        });

        return btn;
    }

    public static void main(String[] args) {
        new OnlineLearningGUI();
    }
}