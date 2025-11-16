package com.s4m.poo.basics.test;

import com.s4m.poo.basics.DatabaseManager;
import com.s4m.poo.basics.Etudiant;
import com.s4m.poo.basics.Notation;
import java.sql.SQLException;


public class TestEtudiant {

    public static void main(String[] args) {
        try {

            // on initialise la base de donnees
            System.out.println(" Initialisation de la base de données...");
            DatabaseManager.initDatabase();
            
            // on supprime les donnees existantes pour eviter les doublons
            DatabaseManager.supprimerToutesLesDonnees();

            // ajouter un etudiant et ses notes


            // on cree un etudiant
            Etudiant etudiant1 = new Etudiant("Alice Martin", 10);
            System.out.println("Étudiant créé: " + etudiant1.getNom());

            // on ajoute l'etudiant dans la base de donnees

            etudiant1.ajouterEnBase();
            
            // on ajoute les notes (elles seront automatiquement sauvegardees en base)
            System.out.println("Ajout des notes dans la base de données...");
            etudiant1.ajouterNotation(new Notation(15.5, 2.0));  // mathematiques
            etudiant1.ajouterNotation(new Notation(14.0, 1.5));  // physique
            etudiant1.ajouterNotation(new Notation(16.0, 2.0));  // informatique
            etudiant1.ajouterNotation(new Notation(13.5, 1.0));  // anglais
            System.out.println("✓ " + etudiant1.getNbNotations() + " notes ajoutées en base");

            // calculer la moyenne

            etudiant1.calculerEtMettreAJourMoyenne();

            // afficher les infos depuis la base de donnees

            Etudiant etudiantRecupere = Etudiant.recupererParNom("Alice Martin");
            if (etudiantRecupere != null) {
                System.out.println("✓ Étudiant récupéré depuis la base de données");
                etudiantRecupere.afficher();
            } else {
                System.out.println("❌ Erreur: Étudiant non trouvé dans la base");
            }

            

        } catch (SQLException e) {
            System.err.println("❌ Erreur SQL: " + e.getMessage());
            System.err.println("Détails: " + e.getSQLState());
        } finally {
            // on ferme la connexion
            DatabaseManager.closeConnection();
        }
    }
}

