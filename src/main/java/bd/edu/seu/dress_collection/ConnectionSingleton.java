package bd.edu.seu.dress_collection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Lazily-created singleton MySQL connection.
 *
 * <p>Credentials are read from environment variables so no secret is ever
 * committed to the repository:</p>
 * <ul>
 *   <li>{@code DB_URL}      – e.g. {@code jdbc:mysql://localhost:3306/dressdb}</li>
 *   <li>{@code DB_USER}     – database user</li>
 *   <li>{@code DB_PASSWORD} – database password</li>
 * </ul>
 *
 * <p>When {@code DB_PASSWORD} is not set the app runs in file-only mode
 * (see {@link DressFileStore}), so the assignment can be demoed without
 * a MySQL server.</p>
 */
public final class ConnectionSingleton {

    private static Connection connection;

    private ConnectionSingleton() {
    }

    /** @return true when database credentials are configured. */
    public static boolean isConfigured() {
        String password = System.getenv("DB_PASSWORD");
        return password != null && !password.isBlank();
    }

    /**
     * @return a live connection, reconnecting if the previous one died,
     *         or {@code null} when the database is not configured / unreachable.
     */
    public static synchronized Connection getConnection() {
        if (!isConfigured()) {
            return null;
        }
        try {
            if (connection == null || connection.isClosed() || !connection.isValid(2)) {
                String url = envOrDefault("DB_URL",
                        "jdbc:mysql://localhost:3306/dressdb"
                                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Dhaka");
                String user = envOrDefault("DB_USER", "root");
                connection = DriverManager.getConnection(url, user, System.getenv("DB_PASSWORD"));
            }
            return connection;
        } catch (SQLException e) {
            System.err.println("Database unavailable, falling back to file storage: " + e.getMessage());
            connection = null;
            return null;
        }
    }

    private static String envOrDefault(String name, String fallback) {
        String value = System.getenv(name);
        return (value == null || value.isBlank()) ? fallback : value.trim();
    }
}
