import java.sql.*;
import java.util.UUID;

public class AccountSetupTest {
    private static String stored(Statement statement, String table) throws SQLException {
        try (ResultSet rows = statement.executeQuery("SELECT password FROM " + table)) {
            if (!rows.next()) throw new AssertionError("Missing fixture");
            return rows.getString(1);
        }
    }

    public static void main(String[] args) throws SQLException {
        if (!"jdbc:h2:mem:clinic;MODE=MySQL;DB_CLOSE_DELAY=-1".equals(System.getenv("CLINIC_DB_URL")))
            throw new IllegalStateException("Test requires the dedicated in-memory H2 URL");
        String[] migrate = {"migrate"};
        String legacy = UUID.randomUUID().toString();
        String[] tables = {"admin_login", "doc_signup", "pat_signup"};
        String[] columns = {"id INT", "ID INT", "email VARCHAR(255)"};
        try (Connection db = ClinicDatabase.open(); Statement sql = db.createStatement()) {
            for (int i = 0; i < tables.length; i++) {
                sql.execute("CREATE TABLE " + tables[i] + "(" + columns[i] +
                        " PRIMARY KEY, password VARCHAR(255))");
                try (PreparedStatement insert = db.prepareStatement(
                        "INSERT INTO " + tables[i] + " VALUES (?, ?)")) {
                    insert.setString(1, i == 2 ? "test@example.invalid" : "1");
                    insert.setString(2, legacy);
                    insert.executeUpdate();
                }
                if (i == 0) {
                    try {
                        AccountSetup.main(migrate);
                        throw new AssertionError("Missing table should abort migration");
                    } catch (SQLException expected) {
                        if (!expected.getMessage().contains("DOC_SIGNUP")) throw expected;
                        assert legacy.equals(stored(sql, tables[0]));
                    }
                }
            }
            AccountSetup.main(migrate);
            String[] hashes = new String[tables.length];
            for (int i = 0; i < tables.length; i++) {
                hashes[i] = stored(sql, tables[i]);
                assert !legacy.equals(hashes[i]) && Passwords.verify(legacy, hashes[i]);
            }
            AccountSetup.main(migrate);
            for (int i = 0; i < tables.length; i++) assert hashes[i].equals(stored(sql, tables[i]));
            System.out.println("Rollback, all three roles and repeat migration passed.");
        }
    }
}
