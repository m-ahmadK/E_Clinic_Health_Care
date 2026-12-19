import java.io.Console;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;

public final class AccountSetup {
    private enum Role {
        ADMIN("admin_login", "id"), DOCTOR("doc_signup", "ID"), PATIENT("pat_signup", "email");

        final String table;
        final String id;

        Role(String table, String id) {
            this.table = table;
            this.id = id;
        }
    }

    // SQL identifiers are restricted to the Role enum.
    private static void update(Connection db, Role role, String id, String hash) throws SQLException {
        String sql = "UPDATE " + role.table + " SET password=? WHERE " + role.id + "=?";
        try (PreparedStatement statement = db.prepareStatement(sql)) {
            statement.setString(1, hash);
            if (role == Role.PATIENT) statement.setString(2, id);
            else statement.setInt(2, Integer.parseInt(id));
            if (statement.executeUpdate() != 1) throw new SQLException("Account not found");
        }
    }

    private static void migrate(Connection db, Role role) throws SQLException {
        String sql = "SELECT " + role.id + ", password FROM " + role.table + " FOR UPDATE";
        try (PreparedStatement query = db.prepareStatement(sql);
             ResultSet rows = query.executeQuery()) {
            while (rows.next()) {
                String before = rows.getString(2);
                String after = Passwords.migrate(before);
                if (after != null && !after.equals(before)) {
                    update(db, role, rows.getString(1), after);
                }
            }
        }
    }

    public static void main(String[] args) throws SQLException {
        boolean migration = args.length == 1 && args[0].equals("migrate");
        if (!migration && (args.length != 3 || !args[0].equals("reset"))) {
            throw new IllegalArgumentException("Use migrate or reset ADMIN|DOCTOR|PATIENT identifier");
        }
        try (Connection db = ClinicDatabase.open()) {
            db.setAutoCommit(false);
            try {
                if (migration) {
                    for (Role role : Role.values()) migrate(db, role);
                } else {
                    Role role = Role.valueOf(args[1]);
                    Console console = System.console();
                    if (console == null) throw new IllegalStateException("Use an interactive terminal");
                    char[] password = console.readPassword("New demo password: ");
                    if (password == null) return;
                    try {
                        if (password.length < 10) throw new IllegalArgumentException("Use 10+ characters");
                        update(db, role, args[2], Passwords.hash(new String(password)));
                    } finally {
                        Arrays.fill(password, ' ');
                    }
                }
                db.commit();
                System.out.println("Account setup complete.");
            } catch (SQLException | RuntimeException failure) {
                db.rollback();
                throw failure;
            }
        }
    }
}
