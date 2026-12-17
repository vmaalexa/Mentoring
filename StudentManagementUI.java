import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class StudentManagementUI extends JFrame {
    private final StudentRepository repository = new StudentRepository();
    private final JTextField idField = new JTextField(18);
    private final JTextField nameField = new JTextField(18);
    private final JTextField courseField = new JTextField(18);
    private final JTextField yearField = new JTextField(18);
    private final JTextField sectionField = new JTextField(18);
    private final JTextField searchField = new JTextField(18);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"Student ID", "Name", "Course", "Year Level", "Section"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public StudentManagementUI() {
        super("Student Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Student information"));
        addField(form, "Student ID", idField, 0);
        addField(form, "Name", nameField, 1);
        addField(form, "Course", courseField, 2);
        addField(form, "Year Level", yearField, 3);
        addField(form, "Section", sectionField, 4);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add");
        JButton viewButton = new JButton("View All");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear Form");
        actions.add(addButton);
        actions.add(viewButton);
        actions.add(updateButton);
        actions.add(deleteButton);
        actions.add(clearButton);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(actions, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                idField.setText(tableModel.getValueAt(row, 0).toString());
                nameField.setText(tableModel.getValueAt(row, 1).toString());
                courseField.setText(tableModel.getValueAt(row, 2).toString());
                yearField.setText(tableModel.getValueAt(row, 3).toString());
                sectionField.setText(tableModel.getValueAt(row, 4).toString());
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton searchButton = new JButton("Search");
        search.add(new JLabel("Search by ID or name:"));
        search.add(searchField);
        search.add(searchButton);
        add(search, BorderLayout.SOUTH);

        addButton.addActionListener(event -> addStudent());
        viewButton.addActionListener(event -> showAll());
        updateButton.addActionListener(event -> updateStudent());
        deleteButton.addActionListener(event -> deleteStudent());
        clearButton.addActionListener(event -> clearForm());
        searchButton.addActionListener(event -> refreshTable(searchField.getText()));
        searchField.addActionListener(event -> refreshTable(searchField.getText()));

        setSize(800, 500);
        setLocationRelativeTo(null);
    }

    private void addField(JPanel panel, String label, JTextField field, int row) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(3, 5, 3, 5);
        constraints.gridy = row;
        constraints.gridx = 0;
        constraints.anchor = GridBagConstraints.LINE_END;
        panel.add(new JLabel(label + ":"), constraints);
        constraints.gridx = 1;
        constraints.anchor = GridBagConstraints.LINE_START;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1;
        panel.add(field, constraints);
    }

    private Student readForm() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String course = courseField.getText().trim();
        String year = yearField.getText().trim();
        String section = sectionField.getText().trim();
        if (id.isEmpty() || name.isEmpty() || course.isEmpty() || year.isEmpty() || section.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please complete every student field.");
            return null;
        }
        return new Student(id, name, course, year, section);
    }

    private void addStudent() {
        Student student = readForm();
        if (student == null) return;
        if (!repository.add(student)) {
            JOptionPane.showMessageDialog(this, "A student with that ID already exists.");
            return;
        }
        showAll();
        clearForm();
    }

    private void updateStudent() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a student to update.");
            return;
        }
        String originalId = tableModel.getValueAt(row, 0).toString();
        Student student = readForm();
        if (student == null) return;
        if (!repository.update(originalId, student)) {
            JOptionPane.showMessageDialog(this, "The record could not be updated. Check that the new ID is unique.");
            return;
        }
        showAll();
        clearForm();
    }

    private void deleteStudent() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a student to delete.");
            return;
        }
        String id = tableModel.getValueAt(row, 0).toString();
        if (JOptionPane.showConfirmDialog(this, "Delete student " + id + "?", "Confirm deletion",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            repository.delete(id);
            showAll();
            clearForm();
        }
    }

    private void showAll() {
        searchField.setText("");
        refreshTable("");
    }

    private void refreshTable(String query) {
        List<Student> students = repository.find(query);
        tableModel.setRowCount(0);
        for (Student student : students) {
            tableModel.addRow(new Object[] {student.getId(), student.getName(), student.getCourse(),
                    student.getYearLevel(), student.getSection()});
        }
    }

    private void clearForm() {
        table.clearSelection();
        idField.setText("");
        nameField.setText("");
        courseField.setText("");
        yearField.setText("");
        sectionField.setText("");
    }
}
