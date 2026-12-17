import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class TestConnection {

    public static void main(String[] args) {

        String url = "jdbc:sqlserver://localhost:61247;"
                + "databaseName=taekwondoshop;"
                + "integratedSecurity=true;"
                + "encrypt=true;"
                + "trustServerCertificate=true;";

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT * FROM equipment")) {

            System.out.println("Connection successful!");

            while (result.next()) {
                System.out.println(
                    result.getInt("id") + " | "
                    + result.getString("name") + " | "
                    + result.getString("brand") + " | "
                    + result.getDouble("price") + " | "
                    + result.getInt("qty")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}