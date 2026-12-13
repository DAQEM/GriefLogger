import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Opens a database through the relocated SQLite driver of a shaded mod jar.
 * Runs in its own JVM, because a broken native library takes the whole process down.
 */
public class VerifyShadedSqlite {

    public static void main(String[] args) throws Exception {
        Class.forName("grieflogdb.JDBC");

        try (Connection connection = DriverManager.getConnection("jdbc:grieflogdb::memory:");
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE test (id INTEGER PRIMARY KEY)");
            statement.execute("INSERT INTO test VALUES (1)");

            try (ResultSet result = statement.executeQuery("SELECT count(*), sqlite_version() FROM test")) {
                if (!result.next() || result.getInt(1) != 1) {
                    throw new IllegalStateException("The shaded SQLite driver returned a wrong result");
                }
                System.out.println("Shaded SQLite " + result.getString(2) + " works");
            }

            // Errors are thrown from native code, which looks up relocated class names.
            try {
                statement.execute("INSERT INTO test VALUES (1)");
                throw new IllegalStateException("The shaded SQLite driver ignored a constraint violation");
            } catch (SQLException expected) {
            }
        }
    }
}
