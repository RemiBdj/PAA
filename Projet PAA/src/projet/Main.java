package projet;

import java.io.IOException;
import java.util.*;

/**
 * Programme principal : configuration du groupe puis
 * modification manuelle de l'affectation des chambres.
 */
public class Main {
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            if (args.length == 0) {
                modeManuel(sc);
            } else if (args.length == 1) {
                modeFichier(sc, args[0]);
            } else {
                System.out.println("Usage : java projet.Main [fichier]");
            }
        }
    }

    /**
     * Exécute le programme en mode manuel.
     */
    private static void modeManuel(Scanner sc) {
        System.out.println("Combien y a-t-il de personnes ?");
        int n = sc.nextInt();
        Groupe g = new Groupe(n);
        configurerGroupe(sc, g);
        Affectation a = new Affectation(g);
        a.naif();
        System.out.println("\nVoici une affectation naïve : ");
        System.out.println(a);
        menuAffectation(sc, g, a);
    }

    /**
     * Exécute le programme en mode fichier.
     */
    private static void modeFichier(Scanner sc, String chemin) {
        try {
            Groupe g = LectureFichier.lireFichier(chemin);

            Affectation a = new Affectation(g);
            a.naif();

            menuFichier(sc, g, a, chemin);

        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    /**
     * Premier menu : ajout de relations et de préférences.
     * Ne se termine que lorsque chaque personne a une liste de préférences.
     */
    private static void configurerGroupe(Scanner sc, Groupe g) {
        boolean fin = false;
        while (!fin) {
            System.out.println("\n====================================");
            System.out.println("Veuillez choisir la prochaine action:");
            System.out.println("1 : Ajouter une relation");
            System.out.println("2 : Ajouter les préférences d'une personne");
            System.out.println("3 : Fin");
            System.out.println("====================================\n");
            int choix = sc.nextInt();

            switch (choix) {
                case 1:
                    saisirRelation(sc, g);
                    break;
                case 2:
                    saisirPreferences(sc, g);
                    break;
                case 3:
                    fin = toutesPreferencesSaisies(g);
                    break;
                default:
                    System.out.println("Choix incorrect.\n");
            }
        }
    }

    /**
     * Demande deux personnes et ajoute une relation « ne s'aiment pas » entre
     * elles.
     */
    private static void saisirRelation(Scanner sc, Groupe g) {
        System.out.println("\nQuelle est la première personne à lier?");
        String p1 = sc.next();
        System.out.println("A qui est-elle liée?");
        String p2 = sc.next();
        if (!g.existe(p1) || !g.existe(p2) || p1.equals(p2)) {
            System.out.println("Erreur");
        } else {
            g.ajouterRelation(p1, p2);
        }
    }

    /**
     * Demande une personne puis sa liste de préférences, et l'enregistre si elle
     * est valide.
     */
    private static void saisirPreferences(Scanner sc, Groupe g) {
        System.out.println("\nAjouter les préférences de qui?");
        String p = sc.next();
        if (!g.existe(p)) {
            System.out.println("Erreur");
            return;
        }
        int n = g.getNombrePersonnes();
        System.out.println("Entrer sa liste de préférences");
        int[] liste = new int[n];
        for (int k = 1; k <= n; k++) {
            System.out.println("Chambre n° " + k);
            liste[k - 1] = sc.nextInt();
        }
        if (g.validerPreferences(liste)) {
            g.getPersonne(p).ajouterPref(liste);
            System.out.println("La liste a bien été enregistrée\n");
        } else {
            System.out.println("Chambres hors limites ou en double.");
        }
    }

    /**
     * Vérifie que chaque personne a une liste de préférences.
     * Affiche les personnes qui n'en ont pas.
     * 
     * @return true si tout le monde a une liste
     */
    private static boolean toutesPreferencesSaisies(Groupe g) {
        boolean ok = true;
        for (Personne x : g.getPersonnes()) {
            if (x.getPref()[0] == 0) {
                System.out.println("La personne " + x.getNom() + " n'a pas de liste");
                ok = false;
            }
        }
        return ok;
    }

    /** Second menu : échange de chambres et affichage du nombre de jaloux. */
    private static void menuAffectation(Scanner sc, Groupe g, Affectation a) {
        System.out.println("\n=====================================================================");
        System.out.println("Vous allez maintenant pouvoir affecter les chambres et calculer le cout");
        System.out.println("=======================================================================\n");

        boolean fin = false;
        while (!fin) {
            System.out.println("1: Echanger les chambres de deux personnes");
            System.out.println("2: Afficher le nombre de personnes jalouses");
            System.out.println("3: Fin\n");
            int choix = sc.nextInt();

            switch (choix) {
                case 1:
                    echanger(sc, g, a);
                    break;
                case 2:
                    System.out.println("Nombre de personnes jalouses : " + a.cout());
                    break;
                case 3:
                    fin = true;
                    break;
                default:
                    System.out.println("Choix incorrect.");
            }

            if (!fin) {
                System.out.println(a.toString());
            }
        }
    }

    /**
     * Menu principal du mode fichier.
     */
    private static void menuFichier(Scanner sc, Groupe g, Affectation a, String chemin) {
        while (true) {
            System.out.println("\n==============================");
            System.out.println("1 : Afficher l'affectation actuelle");
            System.out.println("2 : Résolution automatique");
            System.out.println("3 : Sauvegarder la solution actuelle");
            System.out.println("4 : Fin");
            System.out.println("==============================");
            if (!sc.hasNextLine()) {
                return;
            }
            int choix;
            try {
                choix = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Veuillez saisir un nombre entier.");
                continue;
            }
            switch (choix) {
                case 1:
                    System.out.println(a);
                    System.out.println("Coût : " + a.cout());
                    break;
                case 2:
                    a.rechercheV3(20,1000*g.getNombrePersonnes());
                    System.out.println("Coût de la solution : " + a.cout());
                    break;
                case 3:
                    sauvegarderSolution(sc, g, a, chemin);
                    break;
                case 4:
                    return;
                default:
                    System.out.println("Choix incorrect.");
            }
        }
    }

    /** Demande deux personnes et échange leurs chambres. */
    private static void echanger(Scanner sc, Groupe g, Affectation a) {
        System.out.println("De quelle personne faut-il échanger la chambre?");
        String p1 = sc.next();
        System.out.println("Avec qui?");
        String p2 = sc.next();
        if (!g.existe(p1) || !g.existe(p2) || p1.equals(p2)) {
            System.out.println("Erreur");
        } else {
            a.echangerChambre(p1, p2);
        }
    }

    /**
     * Demande le chemin de sauvegarde
     * et enregistre la solution.
     */
    private static void sauvegarderSolution(
            Scanner sc, Groupe g, Affectation a, String chemin) {

        System.out.println("Nom du fichier de sauvegarde :");

        if (!sc.hasNextLine()) {
            return;
        }

        String destination = sc.nextLine().trim();

        if (destination.isEmpty()) {
            System.out.println("Le nom du fichier ne peut pas être vide.");
            return;
        }

        try {
            SauvegardeFichier.sauvegarder(g, a, chemin, destination);
            System.out.println("Solution sauvegardée avec succès.");

        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }
}