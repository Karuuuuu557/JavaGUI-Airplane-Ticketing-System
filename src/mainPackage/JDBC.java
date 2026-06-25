package mainPackage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Database utility - handles MySQL connection
public class JDBC {

    // Database connection settings
    // Priority: JVM system properties -> environment variables -> safe defaults.
    private static final String URL = resolveConfig("db.url", "CPG_DB_URL", "jdbc:mysql://localhost:3306/cpgfinals");
    private static final String USERNAME = resolveConfig("db.user", "CPG_DB_USER", "root");
    private static final String PASSWORD = resolveConfig("db.password", "CPG_DB_PASSWORD", "");
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    private static String resolveConfig(String propertyKey, String envKey, String fallback) {
        String value = System.getProperty(propertyKey);
        if (value != null && !value.trim().isEmpty()) {
            return value.trim();
        }
        value = System.getenv(envKey);
        if (value != null && !value.trim().isEmpty()) {
            return value.trim();
        }
        return fallback;
    }

    // Open MySQL connection
    public static Connection getConnection() {
        try {
            // Load JDBC Driver
            Class.forName(DRIVER);

            // Establish connection
            Connection connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            System.out.println("✅ Database connection established successfully!");
            return connection;

        } catch (ClassNotFoundException e) {
            System.out.println("\n❌ JDBC DRIVER ERROR:");
            System.out.println("   Problem: Driver class not found");
            System.out.println("   Solution: Check if mysql-connector-java JAR is in classpath");
            System.out.println("   Required driver: " + DRIVER);
            System.out.println("   Error: " + e.getMessage());
            e.printStackTrace();
            return null;

        } catch (SQLException e) {
            System.out.println("\n❌ DATABASE CONNECTION FAILED:");
            System.out.println("   URL: " + URL);
            System.out.println("   Username: " + USERNAME);
            System.out.println("   Possible causes:");
            System.out.println("     - MySQL server is not running");
            System.out.println("     - Database credentials are incorrect");
            System.out.println("     - Database does not exist");
            System.out.println("     - Network connectivity issue");
            System.out.println("   Error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // Close database connection safely
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
                System.out.println("✅ Database connection closed properly.");
            } catch (SQLException e) {
                System.out.println("⚠️  WARNING: Failed to close connection");
                System.out.println("   Error: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    // Test if database connection is working
    public static void testConnection() {
        System.out.println("\n" + repeat("=", 50));
        System.out.println("   TESTING DATABASE CONNECTION");
        System.out.println(repeat("=", 50));
        System.out.println("Target Database URL: " + URL);
        System.out.println("Username: " + USERNAME);
        System.out.println("Driver: " + DRIVER);
        System.out.println(repeat("-", 50));

        Connection conn = getConnection();

        if (conn != null) {
            System.out.println("\n✅ CONNECTION STATUS: ACTIVE");
            System.out.println("✅ DATABASE VALIDATION: SUCCESSFUL");
            System.out.println("✅ All checks passed - Ready to use!");
            closeConnection(conn);
        } else {
            System.out.println("\n❌ CONNECTION STATUS: FAILED");
            System.out.println("❌ DATABASE VALIDATION: UNSUCCESSFUL");
            System.out.println("❌ Cannot connect to database");
        }

        System.out.println(repeat("=", 50) + "\n");
    }

    private static String repeat(String text, int count) {
        StringBuilder builder = new StringBuilder(text.length() * count);
        for (int i = 0; i < count; i++) {
            builder.append(text);
        }
        return builder.toString();
    }

    // Run database connection test
    public static void main(String[] args) {
        testConnection();
    }
}