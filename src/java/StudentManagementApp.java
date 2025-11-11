import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.table.*;

public class StudentManagementApp extends JFrame implements ActionListener {
    JTextField tname, temail, tcourse, tfee;
    JButton addBtn, viewBtn;
    JTable table;
    DefaultTableModel model;
    Connection con;
    PreparedStatement pst;
    int selectedId = -1;

    public StudentManagementApp() {
        setTitle("Student Management System");
        setSize(800, 500);
        setLayout(new BorderLayout(10, 10));

        // ----- Top Panel (Form) -----
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Student Details"));

        formPanel.add(new JLabel("Name:"));
        tname = new JTextField();
        formPanel.add(tname);

        formPanel.add(new JLabel("Email:"));
        temail = new JTextField();
        formPanel.add(temail);

        formPanel.add(new JLabel("Course:"));
        tcourse = new JTextField();
        formPanel.add(tcourse);

        formPanel.add(new JLabel("Fee:"));
        tfee = new JTextField();
        formPanel.add(tfee);

        addBtn = new JButton("Add");
        viewBtn = new JButton("View");
        formPanel.add(addBtn);
        formPanel.add(viewBtn);

        add(formPanel, BorderLayout.NORTH);

        // ----- Table Panel -----
        model = new DefaultTableModel(new String[]{"ID", "Name", "Email", "Course", "Fee", "Action"}, 0) {
            public boolean isCellEditable(int row, int column) {
                // Make only the action column editable (for buttons)
                return column == 5;
            }
        };
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Student Records"));
        add(scrollPane, BorderLayout.CENTER);

        // ----- Add button actions -----
        addBtn.addActionListener(this);
        viewBtn.addActionListener(this);

        // Add Button Renderer and Editor for Action column
        table.getColumn("Action").setCellRenderer(new ButtonRenderer());
        table.getColumn("Action").setCellEditor(new ButtonEditor(new JCheckBox()));

        // Show records automatically on startup
        viewStudents();

        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    // ----- Database connection -----
    private Connection getConnection() throws Exception {
        String url = "jdbc:mysql://localhost:3306/studentdb"; // 🔹 Update DB name if needed
        String user = "root"; // 🔹 DB username
        String pass = "";     // 🔹 DB password
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(url, user, pass);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            con = getConnection();

            if (e.getSource() == addBtn) {
                pst = con.prepareStatement("INSERT INTO students(name, email, course, fee) VALUES(?, ?, ?, ?)");
                pst.setString(1, tname.getText());
                pst.setString(2, temail.getText());
                pst.setString(3, tcourse.getText());
                pst.setDouble(4, Double.parseDouble(tfee.getText()));
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Student Added!");
                clearFields();
                viewStudents();
            }

            else if (e.getSource() == viewBtn) {
                viewStudents();
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        } finally {
            try {
                if (pst != null) pst.close();
                if (con != null) con.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    // ----- View all students -----
    private void viewStudents() {
        try {
            con = getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM students");
            model.setRowCount(0); // clear table

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("course"),
                        rs.getDouble("fee"),
                        "Edit/Delete"
                });
            }

            rs.close();
            st.close();

            table.repaint();  // Force refresh of the table UI
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error while loading data: " + ex.getMessage());
        } finally {
            try {
                if (con != null) con.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    // ----- Clear form fields -----
    private void clearFields() {
        tname.setText("");
        temail.setText("");
        tcourse.setText("");
        tfee.setText("");
        selectedId = -1;
    }

    // ----- Custom Button Renderer -----
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }

        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            setText("Edit/Delete");
            return this;
        }
    }

    // ----- Custom Button Editor -----
    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private boolean clicked;
        private int selectedRow;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            selectedRow = row;
            label = "Edit/Delete";
            button.setText(label);
            clicked = true;
            return button;
        }

        public Object getCellEditorValue() {
            if (clicked) {
                int id = Integer.parseInt(model.getValueAt(selectedRow, 0).toString());
                String name = model.getValueAt(selectedRow, 1).toString();
                String email = model.getValueAt(selectedRow, 2).toString();
                String course = model.getValueAt(selectedRow, 3).toString();
                String fee = model.getValueAt(selectedRow, 4).toString();

                String[] options = {"Update", "Delete", "Cancel"};
                int choice = JOptionPane.showOptionDialog(
                        null,
                        "Choose an action for ID: " + id,
                        "Record Options",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.INFORMATION_MESSAGE,
                        null,
                        options,
                        options[0]
                );

                if (choice == 0) { // Update
                    tname.setText(name);
                    temail.setText(email);
                    tcourse.setText(course);
                    tfee.setText(fee);
                    selectedId = id;
                    updateRecord();
                } else if (choice == 1) { // Delete
                    deleteRecord(id);
                }
            }
            clicked = false;
            return new String(label);
        }

        public boolean stopCellEditing() {
            clicked = false;
            return super.stopCellEditing();
        }
    }

    // ----- Update record -----
    private void updateRecord() {
        try {
            if (selectedId == -1) return;

            int confirm = JOptionPane.showConfirmDialog(this, "Save changes to this record?", "Confirm Update", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                con = getConnection();
                pst = con.prepareStatement("UPDATE students SET name=?, email=?, course=?, fee=? WHERE id=?");
                pst.setString(1, tname.getText());
                pst.setString(2, temail.getText());
                pst.setString(3, tcourse.getText());
                pst.setDouble(4, Double.parseDouble(tfee.getText()));
                pst.setInt(5, selectedId);
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Record Updated!");
                clearFields();
                viewStudents();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating record: " + ex.getMessage());
        } finally {
            try {
                if (pst != null) pst.close();
                if (con != null) con.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    // ----- Delete record -----
    private void deleteRecord(int id) {
        try {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this record?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                con = getConnection();
                pst = con.prepareStatement("DELETE FROM students WHERE id=?");
                pst.setInt(1, id);
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Record Deleted!");
                viewStudents();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting record: " + ex.getMessage());
        } finally {
            try {
                if (pst != null) pst.close();
                if (con != null) con.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StudentManagementApp::new);
    }
}
