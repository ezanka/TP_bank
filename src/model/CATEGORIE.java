package model;

public class CATEGORIE {
    private int id;
    private String nom;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {}

    public CATEGORIE(String nom) {
        this.nom = nom;
    }
}
