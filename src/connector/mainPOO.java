package connector;

import model.CATEGORIE;
import model.CLIENT;
import model.COMPTE;

import java.sql.*;
import java.util.ArrayList;

public class mainPOO {
    private static ArrayList<CATEGORIE> categories;
    private static ArrayList<COMPTE> comptes;
    private static ArrayList<CLIENT> clients;

    static mainConnector connector = new mainConnector();
    static Connection conn = connector.getConnection();

    private static int getGeneratedId(PreparedStatement pstmt) throws SQLException {
        try (ResultSet rs = pstmt.getGeneratedKeys()) {
            if (rs.next()) return rs.getInt(1);
            throw new SQLException("Aucune clé générée renvoyée par la BDD.");
        }
    }

    public static CATEGORIE newCategorie(String nom) {
        if (categories == null) categories = new ArrayList<>();

        String sql = "INSERT INTO categorie (nom) VALUES (?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, nom);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                int id = getGeneratedId(pstmt);
                CATEGORIE c = new CATEGORIE(nom);
                c.setId(id);
                categories.add(c);
                System.out.println("Catégorie (" + c.getNom() + ") ajoutée avec succès !");
                return c;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static CLIENT newClient(String nom, String prenom) {
        if (clients == null) clients = new ArrayList<>();

        String sql = "INSERT INTO client (nom, prenom) VALUES (?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, nom);
            pstmt.setString(2, prenom);

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                int id = getGeneratedId(pstmt);
                CLIENT cl = new CLIENT(nom, prenom);
                cl.setId(id);
                clients.add(cl);
                System.out.println("Client " + cl.getNom() + " " + cl.getPrenom() + " ajouté avec succès !");
                return cl;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return  null;
    }

    public static COMPTE newCompte(String numero, float solde, String devise, CLIENT titulaire) {
        if (comptes == null) comptes = new ArrayList<>();

        String sql = "INSERT INTO compte (numero, solde, devise, client) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, numero);
            pstmt.setFloat(2, solde);
            pstmt.setString(3, devise);

            if (titulaire != null && titulaire.getId() > 0) {
                pstmt.setInt(4, titulaire.getId());
            } else {
                pstmt.setNull(4, Types.INTEGER);
            }

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                COMPTE cp = new COMPTE(numero, solde, devise, titulaire);
                comptes.add(cp);
                System.out.println("Compte n°" + cp.getNumero() + " ajouté avec succès");
                return cp;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean assignCateg(int clientId, int categId) {
        String sql = "UPDATE client SET categorie = ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, categId);
            pstmt.setInt(2, clientId);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Catégorie " + categId + " ajoutée au client " + clientId + " avec succès !");
                return true;
            } else {
                System.out.println("Aucun client mis à jour (id inexistant ?).");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean assignCompte(int clientId, String compteNumber) {
        String sql = "UPDATE compte SET client = ? WHERE numero = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, clientId);
            pstmt.setString(2, compteNumber);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Compte " + compteNumber + " ajoutée au client " + clientId + " avec succès !");
                return true;
            } else {
                System.out.println("Aucun client mis à jour (id inexistant ?).");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void main(String[] args) {
        // Étape 2
        CATEGORIE categ1 = newCategorie("cadre");
        CATEGORIE categ2 = newCategorie("ouvrier");

        CLIENT client1 = newClient("Duck", "Donald");

        COMPTE compte1 = newCompte("C01", 1000f, "EUR", null);
        COMPTE compte2 = newCompte("C02", 2000f, "USD", null);

        if (client1 != null && categ2 != null) {
            assignCateg(client1.getId(), categ2.getId());
        }

        if (client1 != null && compte1 != null) {
            assignCompte(client1.getId(), compte1.getNumero());
        }

        if (client1 != null && compte2 != null) {
            assignCompte(client1.getId(), compte2.getNumero());
        }


        System.out.println(comptes == null ? 0 : comptes.size());


        System.out.println("Le client " + client1.getNom() + " " + client1.getPrenom() + " a pour compte : ");

    }
}
