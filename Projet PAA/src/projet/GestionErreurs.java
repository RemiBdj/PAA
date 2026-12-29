package projet;

import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;


public class GestionErreurs {

	private static final Set<String> MOTS_CLES_AUTORISES =
	        Set.of("personne", "chambre", "deteste", "preferences");

	private static final Pattern ARGUMENT_AUTORISE =
	        Pattern.compile("^[a-zA-Z0-9_]+$");
    /**
     * 1. Vérifie la syntaxe d'une ligne du fichier.
     *
     * Vérifie le mot-clé, les parenthèses, les virgules,
     * les caractères autorisés et le point final.
     *
     * Mots-clés autorisés :
     * personne, chambre, deteste, preferences.
     *
     * Exemple valide : personne(A).
     * Exemple invalide : personne(A)
     *
     * @param ligne contenu de la ligne à vérifier
     * @param numeroLigne numéro de la ligne dans le fichier
     */
    public static void verifierSyntaxe(
        String ligne, int numeroLigne) {
        if (ligne == null || ligne.isBlank()) {
        	throw new IllegalArgumentException(
        			"Ligne" + numeroLigne + " : la ligne est vide.");
        }
        String s = ligne.trim();
        
     // 1. Point final
        if (!s.endsWith(".")) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : point final '.' manquant.");
        }

        // 2. Parenthèses (présence, ordre, unicité, position avant le point)
        int debutPar = s.indexOf('(');
        int finPar = s.indexOf(')');

        if (debutPar == -1 || finPar == -1) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : parenthèse ouvrante ou fermante manquante.");
        }
        if (finPar < debutPar) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : parenthèses inversées.");
        }
        if (s.indexOf('(', debutPar + 1) != -1 || s.indexOf(')', finPar + 1) != -1) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : parenthèses multiples ou imbriquées interdites.");
        }
        if (finPar != s.length() - 2) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : caractère(s) inattendu(s) entre ')' et '.'.");
        }

        // 3. Mot-clé autorisé (aucun espace autorisé entre le mot-clé et '(')
        String motCle = s.substring(0, debutPar);
        if (!MOTS_CLES_AUTORISES.contains(motCle)) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : mot-clé invalide ou non autorisé ('" + motCle + "').");
        }

        // 4. Arguments, virgules et caractères autorisés
        String contenu = s.substring(debutPar + 1, finPar);
        if (contenu.isEmpty()) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : aucun argument entre les parenthèses.");
        }

        String[] arguments = contenu.split(",", -1);
        for (String brut : arguments) {
            String arg = brut.trim();
            if (arg.isEmpty()) {
                throw new IllegalArgumentException(
                        "Ligne " + numeroLigne + " : virgule mal placée ou argument vide.");
            }
            if (!ARGUMENT_AUTORISE.matcher(arg).matches()) {
                throw new IllegalArgumentException(
                        "Ligne " + numeroLigne + " : caractère non autorisé dans '" + arg + "'.");
            }
        }
    }


    /**
     * 2. Vérifie l'ordre des définitions dans le fichier.
     *
     * 0 : début du fichier
     * 1 : personne
     * 2 : chambre
     * 3 : deteste
     * 4 : preferences
     *
     * Il est possible de passer directement des chambres
     * aux préférences si aucune relation n'est définie.
     *
     * Exemple valide : étape 1 puis étape 2.
     * Exemple invalide : étape 3 puis étape 1.
     *
     * @param etape étape actuelle
     * @param nouvelleEtape étape de la nouvelle ligne
     * @param numeroLigne numéro de la ligne dans le fichier
     */
    private static final String[] NOMS_ETAPES = {
        "début du fichier", "personne", "chambre", "deteste", "preferences"
        };
    
    public static void verifierOrdre(
        int etape, int nouvelleEtape,
        int numeroLigne) {
    	// Vérification des bornes
        if (etape < 0 || etape > 4) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : étape actuelle invalide (" + etape + ").");
        }
        if (nouvelleEtape < 1 || nouvelleEtape > 4) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : nouvelle étape invalide (" + nouvelleEtape + ").");
        }

        // 1. Interdiction de revenir à une étape précédente
        if (nouvelleEtape < etape) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : ordre invalide, '"
                    + NOMS_ETAPES[nouvelleEtape] + "' (étape " + nouvelleEtape
                    + ") ne peut pas apparaître après '"
                    + NOMS_ETAPES[etape] + "' (étape " + etape + ").");
        }

        // 2. Rester sur la même étape ou passer à la suivante
        if (nouvelleEtape == etape || nouvelleEtape == etape + 1) {
            return;
        }

        // 3. Seul saut autorisé : chambre (2) directement vers preferences (4)
        if (etape == 2 && nouvelleEtape == 4) {
            return;
        }

        // 4. Tout autre saut d'étape est interdit (0→2, 0→3, 0→4, 1→3, 1→4)
        String message = (etape == 0)
                ? "le fichier doit commencer par 'personne' (étape 1), trouvé '"
                  + NOMS_ETAPES[nouvelleEtape] + "' (étape " + nouvelleEtape + ")."
                : "étape manquante entre '"
                  + NOMS_ETAPES[etape] + "' (étape " + etape + ") et '"
                  + NOMS_ETAPES[nouvelleEtape] + "' (étape " + nouvelleEtape + ").";

        throw new IllegalArgumentException("Ligne " + numeroLigne + " : " + message);
    }


    /**
     * 3. Vérifie le nombre de paramètres d'une définition.
     *
     * personne : 1 paramètre
     * chambre : 1 paramètre
     * deteste : 2 paramètres
     * preferences : n + 1 paramètres
     *
     * Exemple valide : deteste(A,B).
     * Exemple invalide : deteste(A,B,C).
     *
     * @param parametres tableau des paramètres lus
     * @param nombreAttendu nombre de paramètres attendu
     * @param numeroLigne numéro de la ligne dans le fichier
     */
    public static void verifierNombreParametres(
        String[] parametres, int nombreAttendu,
        int numeroLigne) {
    	if (parametres == null) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : le tableau des paramètres est null.");
        }
        if (nombreAttendu < 0) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : le nombre de paramètres attendu ne peut pas être négatif ("
                    + nombreAttendu + ").");
        }

        if (parametres.length != nombreAttendu) {
            String detail = (parametres.length < nombreAttendu)
                    ? "pas assez de paramètres"
                    : "trop de paramètres";
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : " + detail
                    + " (" + nombreAttendu + " attendu(s), "
                    + parametres.length + " trouvé(s)).");
        }
    }


    /**
     * 4. Vérifie qu'une personne n'est pas définie
     * plusieurs fois.
     *
     * Exemple valide :
     * personne(A).
     * personne(B).
     *
     * Exemple invalide :
     * personne(A).
     * personne(A).
     *
     * @param nomsPersonnes liste des personnes déjà définies
     * @param nom nom de la nouvelle personne
     * @param numeroLigne numéro de la ligne dans le fichier
     */
    public static void verifierPersonneUnique(
        List<String> nomsPersonnes, String nom,
        int numeroLigne) {
    	if (nomsPersonnes == null) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : la liste des personnes est null.");
        }

        if (nomsPersonnes.contains(nom)) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : la personne '" + nom + "' est déjà définie.");
        }
    }


    /**
     * 5. Vérifie qu'une chambre n'est pas définie
     * plusieurs fois.
     *
     * Exemple valide :
     * chambre(1).
     * chambre(2).
     *
     * Exemple invalide :
     * chambre(1).
     * chambre(1).
     *
     * @param chambres liste des chambres déjà définies
     * @param chambre numéro de la nouvelle chambre
     * @param numeroLigne numéro de la ligne dans le fichier
     */
    public static void verifierChambreUnique(
        List<Integer> chambres, int chambre,
        int numeroLigne) {
    	if (chambres == null) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : la liste des chambres est null.");
        }

        if (chambres.contains(chambre)) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : la chambre " + chambre + " est déjà définie.");
        }
    }


    /**
     * 6. Vérifie la validité d'une relation deteste.
     *
     * Les deux personnes doivent exister.
     * Une personne ne peut pas se détester elle-même.
     * Une relation ne doit pas être définie plusieurs fois.
     * La relation est symétrique.
     *
     * Exemple valide :
     * deteste(A,B).
     *
     * Exemples invalides :
     * deteste(A,A).
     * deteste(A,Z). si Z n'existe pas.
     *
     * Autre exemple invalide :
     * deteste(A,B).
     * deteste(B,A).
     *
     * @param groupe groupe contenant les personnes
     *               et les relations déjà définies
     * @param nom1 nom de la première personne
     * @param nom2 nom de la deuxième personne
     * @param numeroLigne numéro de la ligne dans le fichier
     */
    public static void verifierRelation(
        Groupe groupe, String nom1, String nom2,
        int numeroLigne) {

    if (groupe == null) {
        throw new IllegalArgumentException(
            "Ligne " + numeroLigne
            + " : le groupe est null.");
    }

    // 1. Vérifier l'existence des deux personnes
    int i = groupe.getIndice(nom1);
    int j = groupe.getIndice(nom2);

    if (i == -1) {
        throw new IllegalArgumentException(
            "Ligne " + numeroLigne
            + " : la personne '" + nom1
            + "' n'existe pas.");
    }

    if (j == -1) {
        throw new IllegalArgumentException(
            "Ligne " + numeroLigne
            + " : la personne '" + nom2
            + "' n'existe pas.");
    }

    // 2. Interdire une relation avec soi-même
    if (nom1.equals(nom2)) {
        throw new IllegalArgumentException(
            "Ligne " + numeroLigne
            + " : une personne ne peut pas se détester elle-même.");
    }

    // 3. Vérifier que la relation n'existe pas déjà
    if (groupe.sontEnConflit(i, j)) {
        throw new IllegalArgumentException(
            "Ligne " + numeroLigne
            + " : la relation entre '" + nom1
            + "' et '" + nom2
            + "' est déjà définie.");
    }
}


    /**
     * 7. Vérifie que le nombre de personnes est égal
     * au nombre de chambres et que le groupe n'est pas vide.
     *
     * Exemple valide : 3 personnes et 3 chambres.
     * Exemple invalide : 3 personnes et 2 chambres.
     *
     * @param nomsPersonnes liste des personnes définies
     * @param chambres liste des chambres définies
     * @param numeroLigne numéro de la ligne où la
     *                   vérification est effectuée
     */
    public static void verifierNombrePersonnesChambres(
        List<String> nomsPersonnes,
        List<Integer> chambres,
        int numeroLigne) {
    	if (nomsPersonnes == null) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : la liste des personnes est null.");
        }
        if (chambres == null) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : la liste des chambres est null.");
        }

        if (nomsPersonnes.isEmpty()) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne
                    + " : le groupe ne peut pas être vide (aucune personne définie).");
        }

        if (nomsPersonnes.size() != chambres.size()) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne
                    + " : le nombre de personnes (" + nomsPersonnes.size()
                    + ") doit être égal au nombre de chambres (" + chambres.size() + ").");
        }
        if (nomsPersonnes.isEmpty()) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne
                    + " : le groupe ne peut pas être vide (aucune personne définie).");
        }

        if (nomsPersonnes.size() != chambres.size()) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne
                    + " : le nombre de personnes (" + nomsPersonnes.size()
                    + ") doit être égal au nombre de chambres (" + chambres.size() + ").");
        }
    }


    /**
     * 8. Vérifie qu'une personne existe dans le groupe.
     *
     * Exemple valide :
     * preferences(A,1,2,3).
     * si A a été définie.
     *
     * Exemple invalide :
     * preferences(Z,1,2,3).
     * si Z n'a pas été définie.
     *
     * @param groupe groupe contenant les personnes définies
     * @param nom nom de la personne recherchée
     * @param numeroLigne numéro de la ligne dans le fichier
     */
    public static void verifierPersonneExistante(
        Groupe groupe, String nom,
        int numeroLigne) {
    	if (groupe == null) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : le groupe est null.");
        }

        if (!groupe.existe(nom)) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : la personne '" + nom + "' n'existe pas.");
        }
    }


    /**
     * 9. Vérifie que les préférences d'une personne
     * ne sont pas définies plusieurs fois.
     *
     * Exemple valide :
     * preferences(A,1,2,3).
     * preferences(B,2,3,1).
     *
     * Exemple invalide :
     * preferences(A,1,2,3).
     * preferences(A,3,2,1).
     *
     * @param preferencesDefinies liste des personnes dont
     *                            les préférences sont définies
     * @param nom nom de la personne concernée
     * @param numeroLigne numéro de la ligne dans le fichier
     */
    public static void verifierPreferencesUniques(
        List<String> preferencesDefinies,
        String nom, int numeroLigne) {
    	if (preferencesDefinies == null) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : la liste des préférences définies est null.");
        }

        if (preferencesDefinies.contains(nom)) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne
                    + " : les préférences de la personne '" + nom + "' sont déjà définies.");
        }
    }


    /**
     * 10. Vérifie qu'une chambre utilisée dans les
     * préférences a bien été définie.
     *
     * La méthode chercherChambre de Groupe retourne -1
     * lorsque la chambre recherchée n'existe pas.
     *
     * Exemple valide :
     * preferences(A,1,2,3).
     * si les chambres 1, 2 et 3 existent.
     *
     * Exemple invalide :
     * preferences(A,1,2,9).
     * si la chambre 9 n'existe pas.
     *
     * @param numero résultat de groupe.chercherChambre()
     * @param nomChambre numéro original de la chambre
     * @param numeroLigne numéro de la ligne dans le fichier
     */
    public static void verifierChambreExistante(
        int numero, int nomChambre,
        int numeroLigne) {
    	if (numero == -1) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne
                    + " : la chambre " + nomChambre + " n'existe pas.");
        }
    }


    /**
     * 11. Vérifie qu'une chambre n'apparaît pas plusieurs
     * fois dans les préférences d'une même personne.
     *
     * Exemple valide :
     * preferences(A,1,2,3).
     *
     * Exemple invalide :
     * preferences(A,1,1,3).
     *
     * @param chambresUtilisees chambres déjà rencontrées
     *                          dans les préférences actuelles
     * @param nomChambre numéro de la chambre à vérifier
     * @param nom nom de la personne concernée
     * @param numeroLigne numéro de la ligne dans le fichier
     */
    public static void verifierChambreNonRepetee(
        List<Integer> chambresUtilisees,
        int nomChambre, String nom,
        int numeroLigne) {
    	if (chambresUtilisees == null) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : la liste des chambres utilisées est null.");
        }

        if (chambresUtilisees.contains(nomChambre)) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne
                    + " : la chambre " + nomChambre
                    + " apparaît plusieurs fois dans les préférences de la personne '" + nom + "'.");
        }
    }


    /**
     * 12. Vérifie que toutes les personnes du groupe
     * possèdent une définition de leurs préférences.
     *
     * Cette vérification est effectuée à la fin du fichier.
     *
     * Exemple valide :
     * A, B et C existent et ont tous leurs préférences.
     *
     * Exemple invalide :
     * A, B et C existent, mais seules A et B
     * ont leurs préférences définies.
     *
     * @param groupe groupe contenant toutes les personnes
     * @param preferencesDefinies liste des personnes dont
     *                            les préférences sont définies
     * @param numeroLigne position de fin du fichier
     */
    public static void verifierPreferencesCompletes(
        Groupe groupe,
        List<String> preferencesDefinies,
        int numeroLigne) {
    	if (groupe == null) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : le groupe est null.");
        }
        if (preferencesDefinies == null) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : la liste des préférences définies est null.");
        }

        for (Personne p : groupe.getPersonnes()) {
            String nom = p.getNom();
            if (!preferencesDefinies.contains(nom)) {
                throw new IllegalArgumentException(
                        "Ligne " + numeroLigne
                        + " : les préférences de la personne '" + nom
                        + "' ne sont pas définies.");
            }
        }
    }


    /**
     * 13. Vérifie le format du nom d'une personne.
     * Vérifie que le nom de la personne est alphanumérique.
     * @param nom nom lu dans le fichier avant conversion
     * @param numeroLigne numéro de la ligne dans le fichier
     */
    public static void verifierNom(String nom, int numeroLigne) {
    if (nom == null || !nom.matches("[a-zA-Z0-9]+")) {
        throw new IllegalArgumentException(
            "Ligne " + numeroLigne
            + " : le nom de la personne doit être alphanumérique.");
    }
}


    /**
     * 14. Vérifie le format du numéro d'une chambre.
     *
     * Pour notre implémentation actuelle, le numéro
     * doit être un entier strictement positif et
     * représentable par le type int.
     *
     * Exemple valide : "3".
     * Exemples invalides : "abc", "0", "-2", "1.5".
     *
     * La vérification doit être effectuée avant
     * la conversion avec Integer.parseInt().
     *
     * @param chambre numéro lu avant conversion en int
     * @param numeroLigne numéro de la ligne dans le fichier
     */
    public static void verifierNumeroChambre(
        String chambre, int numeroLigne) {
    	if (chambre == null) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : le numéro de chambre est null.");
        }

        if (chambre.isBlank()) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne + " : le numéro de chambre est vide.");
        }

        // 1. Chiffres ASCII uniquement (rejette "abc", "-2", "+3", "1.5", espaces...)
        for (int i = 0; i < chambre.length(); i++) {
            char c = chambre.charAt(i);
            if (c < '0' || c > '9') {
                throw new IllegalArgumentException(
                        "Ligne " + numeroLigne
                        + " : le numéro de chambre doit être un entier strictement positif ('"
                        + chambre + "').");
            }
        }

        // 2. Ignorer les zéros initiaux pour vérifier > 0
        int premierNonZero = 0;
        while (premierNonZero < chambre.length() && chambre.charAt(premierNonZero) == '0') {
            premierNonZero++;
        }
        if (premierNonZero == chambre.length()) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne
                    + " : le numéro de chambre doit être strictement positif ('"
                    + chambre + "').");
        }

        // 3. Vérifier la borne maximale du type int (2147483647) sans appeler parseInt()
        String normalise = chambre.substring(premierNonZero);
        String maxInt = String.valueOf(Integer.MAX_VALUE);
        if (normalise.length() > maxInt.length()
                || (normalise.length() == maxInt.length() && normalise.compareTo(maxInt) > 0)) {
            throw new IllegalArgumentException(
                    "Ligne " + numeroLigne
                    + " : le numéro de chambre dépasse la limite du type int ("
                    + maxInt + ") ('" + chambre + "').");
        }
    }


    /**
     * Construit une exception avec un message compréhensible
     * indiquant l'origine et la position de l'erreur.
     *
     * Exemple de message :
     * Erreur à la ligne 5 : la personne A est déjà définie.
     *
     * @param numeroLigne numéro de la ligne concernée
     * @param message description du problème
     * @return exception à lancer
     */
    public static IllegalArgumentException erreur(
            int numeroLigne, String message) {
    	String detail = (message == null || message.isBlank())
                ? "erreur inconnue."
                : message.trim();

        return new IllegalArgumentException(
                "Erreur à la ligne " + numeroLigne + " : " + detail);
    }

}
