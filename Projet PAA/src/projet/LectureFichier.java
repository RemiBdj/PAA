package projet;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Lit un fichier texte décrivant les personnes, les chambres, les relations
 * et les préférences, vérifie les données et construit le groupe correspondant.
 * Les noms originaux des chambres sont conservés et associés à des numéros internes.
 */
public class LectureFichier {
     /**
     * Lit et vérifie le fichier décrivant un groupe, en respectant l'ordre
     * des définitions, puis construit le groupe et ses préférences.
     * @param chemin chemin relatif ou absolu du fichier à lire
     * @return groupe construit à partir des données du fichier
     * @throws IOException si le fichier ne peut pas être ouvert ou lu
     * @throws IllegalArgumentException si le contenu du fichier est invalide
     */
    public static Groupe lireFichier(String chemin)
            throws IOException {
        List<String> nomsPersonnes = new ArrayList<>();
        List<String> chambres = new ArrayList<>();
        List<String> preferencesDefinies = new ArrayList<>();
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
                        String nom = convertirNom(parametres[0], numeroLigne);
                        GestionErreurs.verifierPersonneUnique(nomsPersonnes, nom, numeroLigne); //
                        nomsPersonnes.add(nom);
                        break;
                    case "chambre":
                        GestionErreurs.verifierNombreParametres(parametres, 1, numeroLigne); //
                        String chambre = convertirChambre(parametres[0], numeroLigne);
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
                        String nom1 = convertirNom(parametres[0], numeroLigne);
                        String nom2 = convertirNom(parametres[1], numeroLigne);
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
     * Extrait le mot-clé situé avant la parenthèse ouvrante d'une ligne valide.
     * @param ligne ligne du fichier dont la syntaxe a été vérifiée
     * @return type de définition (personne, chambre, deteste ou preferences)
     */
    private static String extraireType(String ligne) {
        int debut = ligne.indexOf("(");
        return ligne.substring(0, debut);
    }

    /**
     * Extrait les paramètres séparés par des virgules entre les parenthèses.
     * @param ligne ligne du fichier dont la syntaxe a été vérifiée
     * @return tableau contenant les paramètres dans leur ordre d'apparition
     */
    private static String[] extraireParametres(
            String ligne) {
        int debut = ligne.indexOf("(");
        int fin = ligne.indexOf(")");
        String contenu = ligne.substring(debut + 1, fin);
        return contenu.split(",", -1);
    }

   /**
     * Associe un type de définition à son étape dans l'ordre de lecture.
     * @param type mot-clé de la définition
     * @return 1 pour personne, 2 pour chambre, 3 pour deteste, 4 pour preferences,
     *         ou -1 si le type est inconnu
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
     * Construit le groupe à partir des personnes et des chambres déjà définies,
     * après avoir vérifié que leurs nombres sont égaux.
     * @param nomsPersonnes liste des noms des personnes
     * @param chambres liste des noms originaux des chambres
     * @param numeroLigne numéro de la ligne utilisé dans les messages d'erreur
     * @return groupe contenant les personnes et les chambres, sans relation initiale
     * @throws IllegalArgumentException si le groupe est vide ou si les listes sont invalides
     */
    private static Groupe creerGroupe(
            List<String> nomsPersonnes,
            List<String> chambres,
            int numeroLigne) {
        GestionErreurs.verifierNombrePersonnesChambres(nomsPersonnes, chambres, numeroLigne);//
        int n = nomsPersonnes.size();
        List<Personne> personnes = new ArrayList<>();
        for (String nom : nomsPersonnes) {
            Personne p = new Personne(nom, n);
            personnes.add(p);
        }
        return new Groupe(personnes, chambres);
    }

   /**
     * Vérifie puis enregistre les préférences d'une personne. Les noms de
     * chambres sont convertis en numéros internes, sans modifier leur ordre.
     * @param groupe groupe contenant les personnes et les chambres
     * @param parametres nom de la personne suivi des noms des chambres par préférence décroissante
     * @param preferencesDefinies liste des personnes dont les préférences sont déjà enregistrées
     * @param numeroLigne numéro de la ligne dans le fichier
     * @throws IllegalArgumentException si les préférences sont invalides
     */
    private static void ajouterPreferences(
            Groupe groupe,
            String[] parametres,
            List<String> preferencesDefinies,
            int numeroLigne) {
        int n = groupe.getNombrePersonnes();
        GestionErreurs.verifierNombreParametres(parametres, n + 1, numeroLigne);//
        String nom = convertirNom(parametres[0], numeroLigne);
        GestionErreurs.verifierPersonneExistante(groupe, nom, numeroLigne);//
        GestionErreurs.verifierPreferencesUniques(preferencesDefinies, nom, numeroLigne);//
        int[] liste = new int[n];
        List<String> chambresUtilisees = new ArrayList<>();
        for (int i = 1; i < parametres.length; i++) {
            String nomChambre = convertirChambre(parametres[i], numeroLigne);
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
     * Vérifie que le nom d'une personne est alphanumérique et le conserve.
     * @param nom nom de la personne lu dans le fichier
     * @param numeroLigne numéro de la ligne dans le fichier
     * @return nom vérifié de la personne
     * @throws IllegalArgumentException si le nom n'est pas valide
     */
    private static String convertirNom(
            String nom, int numeroLigne) {
        GestionErreurs.verifierNom(nom, numeroLigne);//
        return nom;
    }

   /**
     * Vérifie que le nom d'une chambre est alphanumérique et le conserve,
     * y compris les éventuels zéros initiaux et les majuscules.
     * @param chambre nom de la chambre lu dans le fichier
     * @param numeroLigne numéro de la ligne dans le fichier
     * @return nom vérifié de la chambre
     * @throws IllegalArgumentException si le nom de la chambre n'est pas valide
     */
private static String convertirChambre(
        String chambre, int numeroLigne) {
    GestionErreurs.verifierNumeroChambre(chambre, numeroLigne);
    return chambre;
}
}
