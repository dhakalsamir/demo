import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;

public final class EmployeeSearchFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final JTextField database = new JTextField("company");
    private final JList<CompanyDirectory.Choice> departments = new JList<>();
    private final JList<CompanyDirectory.Choice> projects = new JList<>();
    private final JCheckBox departmentNot = new JCheckBox("Not");
    private final JCheckBox projectNot = new JCheckBox("Not");
    private final JTextArea employees = new JTextArea(8, 30);
    private final JLabel status = new JLabel("Click Fill to load departments and projects.");
    private String loadedDatabase;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EmployeeSearchFrame().setVisible(true));
    }

    public EmployeeSearchFrame() {
        super("Employee Search");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JButton fill = new JButton("Fill");
        fill.addActionListener(event -> fill());
        JPanel databaseBar = new JPanel(new BorderLayout(8, 0));
        databaseBar.add(new JLabel("Database"), BorderLayout.WEST);
        databaseBar.add(database, BorderLayout.CENTER);
        databaseBar.add(fill, BorderLayout.EAST);

        JPanel filters = new JPanel(new GridLayout(1, 2, 8, 0));
        filters.add(filterPanel("Departments", departments, departmentNot));
        filters.add(filterPanel("Projects", projects, projectNot));

        employees.setEditable(false);
        JScrollPane results = new JScrollPane(employees);
        results.setBorder(BorderFactory.createTitledBorder("Employees"));

        JButton search = new JButton("Search");
        search.addActionListener(event -> search());
        JButton clear = new JButton("Clear");
        clear.addActionListener(event -> clear());
        JPanel actions = new JPanel();
        actions.add(search);
        actions.add(clear);
        JPanel footer = new JPanel(new BorderLayout());
        footer.add(actions, BorderLayout.NORTH);
        footer.add(status, BorderLayout.SOUTH);

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.add(filters, BorderLayout.NORTH);
        center.add(results, BorderLayout.CENTER);
        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(databaseBar, BorderLayout.NORTH);
        content.add(center, BorderLayout.CENTER);
        content.add(footer, BorderLayout.SOUTH);
        setContentPane(content);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel filterPanel(String title, JList<?> list, JCheckBox exclude) {
        list.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new Dimension(190, 85));
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(exclude, BorderLayout.SOUTH);
        return panel;
    }

    private void fill() {
        String requested = database.getText().trim();
        if (requested.isEmpty()) {
            showError("Fill Error", "Enter a database name.");
            return;
        }
        try (Connection connection = CompanyDirectory.connect(requested)) {
            List<CompanyDirectory.Choice> departmentOptions = CompanyDirectory.departments(connection);
            List<CompanyDirectory.Choice> projectOptions = CompanyDirectory.projects(connection);
            departments.setModel(listModel(departmentOptions));
            projects.setModel(listModel(projectOptions));
            loadedDatabase = requested;
            clear();
            status.setText(departmentOptions.size() + " departments and "
                    + projectOptions.size() + " projects loaded.");
        } catch (SQLException ex) {
            showError("Fill Error", ex.getMessage());
        }
    }

    private void search() {
        if (!database.getText().trim().equals(loadedDatabase)) {
            showError("Search Error", "Click Fill to load the selected database first.");
            return;
        }
        try (Connection connection = CompanyDirectory.connect(loadedDatabase)) {
            List<String> matches = CompanyDirectory.find(connection, departments.getSelectedValuesList(),
                    projects.getSelectedValuesList(), departmentNot.isSelected(), projectNot.isSelected());
            employees.setText(String.join("\n", matches));
            employees.setCaretPosition(0);
            status.setText(matches.size() + " employee(s) found.");
        } catch (SQLException ex) {
            showError("Search Error", ex.getMessage());
        }
    }

    private void clear() {
        departments.clearSelection();
        projects.clearSelection();
        departmentNot.setSelected(false);
        projectNot.setSelected(false);
        employees.setText("");
        status.setText(loadedDatabase == null ? "Click Fill to load departments and projects." : "Ready to search.");
    }

    private static <T> DefaultListModel<T> listModel(List<T> items) {
        DefaultListModel<T> model = new DefaultListModel<>();
        for (T item : items) {
            model.addElement(item);
        }
        return model;
    }

    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }
}
