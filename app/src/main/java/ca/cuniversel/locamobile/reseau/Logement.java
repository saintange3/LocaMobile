package ca.cuniversel.locamobile.reseau;

// Modèle : un attribut par clé du JSON, avec EXACTEMENT le même nom
public class Logement {
    public int id;
    public String titre;
    public String ville;
    public double prixParNuit;
    public int nbVoyageurs;
    public boolean disponible;
    public String proprietaireNom;
}