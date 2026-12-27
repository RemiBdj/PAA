package projet;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Permet de lire un fichier, de vérifier sa validité
 * et de construire le groupe correspondant.
 */
public class LectureFichier {
    /**
     * Lire le fichier et retourne le groupe correspondant.
     */
    public static Groupe lireFichier(String chemin)
            throws IOException {
        List<Character> nomsPersonnes = new ArrayList<>();
        List<Integer> chambres = new ArrayList<>();
        List<Character> preferencesDefinies = new ArrayList<>();
        Groupe groupe = null;
        int numeroLigne = 0;
        int etape = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(chemin))) {
            String ligne;
            while ((ligne = br.readLine()) != null) {
                numeroLigne++;
                ligne = ligne.trim();
                // Ignorer les lignes vides
                if (ligne.isEmpty()) {
                    continue;
                }
                GestionErreurs.verifierSyntaxe(ligne, numeroLigne); //
                String type = extraireType(ligne);
                String[] parametres = extraireParametres(ligne);
                int nouvelleEtape = getEtape(type);
                GestionErreurs.verifierOrdre(etape, nouvelleEtape, numeroLigne); //
                etape = nouvelleEtape;
                switch (type) {
                    case "personne":
                        GestionErreurs.verifierNombreParametres(parametres, 1, numeroLigne);
                        char nom = convertirNom(parametres[0], numeroLigne);
                        GestionErreurs.verifierPersonneUnique(nomsPersonnes, nom, numeroLigne); //
                        nomsPersonnes.add(nom);
                        break;
                    case "chambre":
                        GestionErreurs.verifierNombreParametres(parametres, 1, numeroLigne); //
                        int chambre = convertirChambre(parametres[0], numeroLigne);
                        GestionErreurs.verifierChambreUnique(chambres, chambre, numeroLigne); //
                        chambres.add(chambre);
                        break;
                    case "deteste":
                        GestionErreurs.verifierNombreParametres(parametres, 2, numeroLigne);//
                        if (groupe == null) {
                            groupe = creerGroupe(
                                    nomsPersonnes,
                                    chambres,
                                    numeroLigne);
                        }
                        char nom1 = convertirNom(parametres[0], numeroLigne);
                        char nom2 = convertirNom(parametres[1], numeroLigne);
                        GestionErreurs.verifierRelation(groupe, nom1, nom2, numeroLigne);//
                        groupe.ajouterRelation(nom1, nom2);
                        break;
                    case "preferences":
                        if (groupe == null) {
                            groupe = creerGroupe(
                                    nomsPersonnes,
                                    chambres,
                                    numeroLigne);
                        }
                        ajouterPreferences(
                                groupe,
                                parametres,
                                preferencesDefinies,
                                numeroLigne);
                        break;
                    default:
                        throw GestionErreurs.erreur(numeroLigne, "Type de définition inconnu.");//
                }
            }
        }

        // Création du groupe si nécessaire
        if (groupe == null) {
            groupe = creerGroupe(
                    nomsPersonnes,
                    chambres,
                    numeroLigne + 1);
        }
        GestionErreurs.verifierPreferencesCompletes(groupe, preferencesDefinies, numeroLigne + 1);//
        return groupe;
    }

    /**
     * Extrait le mot-clé situé avant la parenthèse.
     */
    private static String extraireType(String ligne) {
        int debut = ligne.indexOf("(");
        return ligne.substring(0, debut);
    }

    /**
     * Extrait les paramètres entre les parenthèses.
     */
    private static String[] extraireParametres(
            String ligne) {
        int debut = ligne.indexOf("(");
        int fin = ligne.indexOf(")");
        String contenu = ligne.substring(debut + 1, fin);
        return contenu.split(",", -1);
    }

    /**
     * Retourne l'étape correspondant au type de définition.
     */
    private static int getEtape(String type) {
        switch (type) {
            case "personne":
                return 1;
            case "chambre":
                return 2;
            case "deteste":
                return 3;
            case "preferences":
                return 4;
            default:
                return -1;
        }
    }

    /**
     * Crée un groupe à partir des personnes et des chambres.
     */
    private static Groupe creerGroupe(
            List<Character> nomsPersonnes,
            List<Integer> chambres,
            int numeroLigne) {
        GestionErreurs.verifierNombrePersonnesChambres(nomsPersonnes, chambres, numeroLigne);//
        int n = nomsPersonnes.size();
        List<Personne> personnes = new ArrayList<>();
        for (char nom : nomsPersonnes) {
            Personne p = new Personne(nom, n);
            personnes.add(p);
        }
        return new Groupe(personnes, chambres);
    }

    /**
     * Ajoute les préférences d'une personne.
     */
    private static void ajouterPreferences(
            Groupe groupe,
            String[] parametres,
            List<Character> preferencesDefinies,
            int numeroLigne) {
        int n = groupe.getNombrePersonnes();
        GestionErreurs.verifierNombreParametres(parametres, n + 1, numeroLigne);//
        char nom = convertirNom(parametres[0], numeroLigne);
        GestionErreurs.verifierPersonneExistante(groupe, nom, numeroLigne);//
        GestionErreurs.verifierPreferencesUniques(preferencesDefinies, nom, numeroLigne);//
        int[] liste = new int[n];
        List<Integer> chambresUtilisees = new ArrayList<>();
        for (int i = 1; i < parametres.length; i++) {
            int nomChambre = convertirChambre(parametres[i], numeroLigne);
            int numero = groupe.chercherChambre(nomChambre);
            GestionErreurs.verifierChambreExistante(numero, nomChambre, numeroLigne);//
            GestionErreurs.verifierChambreNonRepetee(chambresUtilisees, nomChambre, nom, numeroLigne);//
            chambresUtilisees.add(nomChambre);
            liste[i - 1] = numero;
        }
        groupe.getPersonne(nom).ajouterPref(liste);
        preferencesDefinies.add(nom);
    }

    /**
     * Convertit un nom de personne en caractère.
     */
    private static char convertirNom(
            String nom, int numeroLigne) {
        GestionErreurs.verifierNom(nom, numeroLigne);//
        return nom.charAt(0);
    }

    /**
     * Convertit un numéro de chambre en entier.
     */
    private static int convertirChambre(
            String chambre, int numeroLigne) {
        GestionErreurs.verifierNumeroChambre(chambre, numeroLigne);//
        return Integer.parseInt(chambre);
    }
}
