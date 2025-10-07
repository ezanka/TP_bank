package connector;

import java.sql.*;
import java.util.ArrayList;
import model.CLIENT;

public class mainConnector {
    private static String BDD = "bank";
    private static String url = "jdbc:mysql://localhost:3306/" + BDD;
    private static String user = "root";
    private static String password = "";
    private static ArrayList<CLIENT> clients;

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(url, user, password);
            System.out.println("Connexion réussie !");
            return conn;
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Échec de la connexion.");
            return null;
        }
    }

    public static void loadClient() {
        clients = new ArrayList<>();
        Connection conn = getConnection();
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM client");
            while (rs.next()) {
                CLIENT l = new CLIENT(
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getInt("genre"),
                        rs.getString("date"),
                        rs.getString("adresse"),
                        rs.getString("tel"),
                        rs.getString("email")
                );
                clients.add(l);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {

        // Étape 1
        getConnection();
        loadClient();

        for(CLIENT c : clients) {
            System.out.println("-------------------");
            System.out.println("Prénom : " + c.getPrenom());
            System.out.println("Nom : " + c.getNom());
            System.out.println("Email : " + c.getEmail());
            System.out.println("Téléphone : " + c.getTel());
            System.out.println("Adresse : " + c.getAdresse());
            System.out.println("Date : " + c.getDate());
            System.out.println("Genre : " + c.getGenre());
        }

        System.out.println("-------------------");

        clients.get(0).setTel("0612345678");

        System.out.println("Nouveau téléphone du client n1 : " + clients.get(0).getTel());

    }
}