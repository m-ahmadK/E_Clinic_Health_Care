import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

final class ClinicDatabase {
    private ClinicDatabase() {}

    private static String required(String name) throws SQLException {
        String value = System.getenv(name);
        if (value == null || value.trim().isEmpty()) {
            throw new SQLException("Missing configuration: " + name);
        }
        return value;
    }

    static Connection open() throws SQLException {
        return DriverManager.getConnection(required("CLINIC_DB_URL"),
                required("CLINIC_DB_USER"), required("CLINIC_DB_PASSWORD"));
    }
}
