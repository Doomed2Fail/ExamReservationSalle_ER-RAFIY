import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    public static Connection getConnection() throws SQLException {
        String url = System.getenv("DB_URL");
        String utilisateur = System.getenv("DB_USER");
        String motDePasse = System.getenv("DB_PASSWORD");

        if (url == null || url.isBlank()) {
            url = "jdbc:mysql://localhost:3306/ReservationDB";
        }
        if (utilisateur == null || utilisateur.isBlank()) {
            utilisateur = "root";
        }

        return DriverManager.getConnection(url, utilisateur, motDePasse);
    }
}
