package com.s4m.poo.basics;

import java.sql.ResultSet;
import java.sql.SQLException;

public class Etudiant {
    private int id; 
    private String nom;
    private double moyenne;
    private String avis;
    private Notation[] notations; 
    private int nbNotations; 
    private static final double SEUIL_PASSAGE = 10.0;

    public Etudiant(String nom, int tailleTableau) {
        this.id = 0;
        this.nom = nom;
        this.moyenne = 0.0;
        this.avis = "";
        this.notations = new Notation[tailleTableau];
        this.nbNotations = 0;
    }
    
    private Etudiant(int id, String nom, double moyenne, String avis) {
        this.id = id;
        this.nom = nom;
        this.moyenne = moyenne;
        this.avis = avis;
        this.notations = new Notation[100];
        this.nbNotations = 0;
    }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public double getMoyenne() { return moyenne; }
    public String getAvis() { return avis; }
    public Notation[] getNotations() { return notations; }
    public int getNbNotations() { return nbNotations; }
    
    public void setId(int id) { this.id = id; }
    public void setNom(String nom) { this.nom = nom; }
    public void setMoyenne(double moyenne) { this.moyenne = moyenne; }
    public void setAvis(String avis) { this.avis = avis; }
    public void setNotations(Notation[] notations) { this.notations = notations; }
    public void setNbNotations(int nbNotations) { this.nbNotations = nbNotations; }

    private void ajouterNotationEnMemoire(Notation notation) {
        if (nbNotations < notations.length) {
            notations[nbNotations] = notation;
            nbNotations++;
        }
    }
    
    public void ajouterNotation(Notation notation) throws SQLException {
        ajouterNotationEnMemoire(notation);
        if (id > 0) {
            DatabaseManager.executeUpdate("INSERT INTO notations (etudiant_id, note, coef) VALUES (?, ?, ?)", 
                id, notation.getNote(), notation.getCoef());
        }
    }

    private double calculerSommeNotesPonderees() {
        double somme = 0.0;
        for (int i = 0; i < nbNotations; i++) {
            somme += notations[i].getNote() * notations[i].getCoef();
        }
        return somme;
    }

    private double calculerSommeCoefficients() {
        double somme = 0.0;
        for (int i = 0; i < nbNotations; i++) {
            somme += notations[i].getCoef();
        }
        return somme;
    }

    public void moyenne() {
        if (nbNotations == 0) {
            this.moyenne = 0.0;
            return;
        }
        double sommeCoef = calculerSommeCoefficients();
        this.moyenne = sommeCoef > 0 ? calculerSommeNotesPonderees() / sommeCoef : 0.0;
    }

    public void avis() {
        this.avis = moyenne >= SEUIL_PASSAGE ? "Admis" : "Ajourné";
    }

    public void afficher() {
        System.out.println("INFORMATIONS DE L'ETUDIANT");
        System.out.println("Nom: " + nom);
        System.out.println("\nListe des notes:");
        if (nbNotations == 0) {
            System.out.println("  Aucune note enregistrée");
        } else {
            for (int i = 0; i < nbNotations; i++) {
                System.out.print("  " + (i + 1) + ". ");
                notations[i].afficher();
            }
        }
        System.out.println("\nMoyenne: " + String.format("%.2f", moyenne) + "/20");
        System.out.println("Avis: " + avis);
    }
    
    public void ajouterEnBase() throws SQLException {
        this.id = DatabaseManager.executeInsert("INSERT INTO etudiants (nom, moyenne, avis) VALUES (?, ?, ?)", 
            nom, moyenne, avis);
        System.out.println("✓ Étudiant ajouté en base avec l'ID: " + id);
    }
    
    public void mettreAJourEnBase() throws SQLException {
        if (id <= 0) {
            throw new SQLException("L'étudiant n'a pas d'ID");
        }
        DatabaseManager.executeUpdate("UPDATE etudiants SET nom=?, moyenne=?, avis=? WHERE id=?", 
            nom, moyenne, avis, id);
        System.out.println("✓ Étudiant mis à jour en base");
    }
    
    public void calculerEtMettreAJourMoyenne() throws SQLException {
        moyenne();
        avis();
        if (id > 0) {
            mettreAJourEnBase();
        }
    }
    
    public static Etudiant recupererParNom(String nom) throws SQLException {
        ResultSet rs = DatabaseManager.executeQuery("SELECT * FROM etudiants WHERE nom=?", nom);
        if (rs.next()) {
            Etudiant etudiant = new Etudiant(rs.getInt("id"), rs.getString("nom"), 
                rs.getDouble("moyenne"), rs.getString("avis"));
            
            ResultSet rsNotations = DatabaseManager.executeQuery("SELECT * FROM notations WHERE etudiant_id=?", 
                etudiant.id);
            while (rsNotations.next()) {
                etudiant.ajouterNotationEnMemoire(new Notation(rsNotations.getDouble("note"), 
                    rsNotations.getDouble("coef")));
            }
            rsNotations.close();
            rs.close();
            return etudiant;
        }
        rs.close();
        return null;
    }
}