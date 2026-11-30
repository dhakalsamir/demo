import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class CompanyDirectory {
    private static final String URL =
            "jdbc:mysql://localhost:3306/?connectTimeout=3000&socketTimeout=5000";

    // Default credentials for a local XAMPP setup. Edit these for your local account.
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    static final class Choice {
        final int id;
        final String label;

        Choice(int id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    static Connection connect(String database) throws SQLException {
        Connection connection = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
        try {
            connection.setCatalog(database);
            return connection;
        } catch (SQLException ex) {
            try {
                connection.close();
            } catch (SQLException closeError) {
                ex.addSuppressed(closeError);
            }
            throw ex;
        }
    }

    static List<Choice> departments(Connection connection) throws SQLException {
        return choices(connection, "SELECT Dnumber, Dname FROM DEPARTMENT ORDER BY Dname, Dnumber");
    }

    static List<Choice> projects(Connection connection) throws SQLException {
        return choices(connection, "SELECT Pnumber, Pname FROM PROJECT ORDER BY Pname, Pnumber");
    }

    private static List<Choice> choices(Connection connection, String sql) throws SQLException {
        List<Choice> choices = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery(sql)) {
            while (rows.next()) {
                choices.add(new Choice(rows.getInt(1), rows.getString(2)));
            }
        }
        return choices;
    }

    static List<String> find(Connection connection, List<Choice> departments, List<Choice> projects,
                             boolean excludeDepartments, boolean excludeProjects) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT E.Fname, E.Lname FROM EMPLOYEE E WHERE 1=1");
        List<Integer> parameters = new ArrayList<>();
        addFilter(sql, parameters, departments, excludeDepartments,
                "SELECT 1 FROM DEPARTMENT D WHERE D.Dnumber = E.Dno AND D.Dnumber IN (");
        addFilter(sql, parameters, projects, excludeProjects,
                "SELECT 1 FROM WORKS_ON W WHERE W.Essn = E.Ssn AND W.Pno IN (");
        sql.append(" ORDER BY E.Lname, E.Fname, E.Ssn");
        List<String> employees = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < parameters.size(); i++) {
                statement.setInt(i + 1, parameters.get(i));
            }
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    employees.add(rows.getString(1) + " " + rows.getString(2));
                }
            }
        }
        return employees;
    }

    private static void addFilter(StringBuilder sql, List<Integer> parameters, List<Choice> choices,
                                  boolean excluded, String subquery) {
        if (choices.isEmpty()) {
            return;
        }
        sql.append(excluded ? " AND NOT EXISTS (" : " AND EXISTS (");
        sql.append(subquery).append(String.join(",", Collections.nCopies(choices.size(), "?")))
                .append("))");
        for (Choice choice : choices) {
            parameters.add(choice.id);
        }
    }
}
