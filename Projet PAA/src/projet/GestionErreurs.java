package projet;

import java.util.List;

public class GestionErreurs {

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
     * @param ligne       contenu de la ligne à vérifier
     * @param numeroLigne numéro de la ligne dans le fichier
     */
    public static void verifierSyntaxe(
            String ligne, int numeroLigne) {
        // TODO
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
     * @param etape         étape actuelle
     * @param nouvelleEtape étape de la nouvelle ligne
     * @param numeroLigne   numéro de la ligne dans le fichier
     */
    public static void verifierOrdre(
            int etape, int nouvelleEtape,
            int numeroLigne) {
        // TODO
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
     * @param parametres    tableau des paramètres lus
     * @param nombreAttendu nombre de paramètres attendu
     * @param numeroLigne   numéro de la ligne dans le fichier
     */
    public static void verifierNombreParametres(
            String[] parametres, int nombreAttendu,
            int numeroLigne) {
        // TODO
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
     * @param nom           nom de la nouvelle personne
     * @param numeroLigne   numéro de la ligne dans le fichier
     */
    public static void verifierPersonneUnique(
            List<Character> nomsPersonnes, char nom,
            int numeroLigne) {
        // TODO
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
     * @param chambres    liste des chambres déjà définies
     * @param chambre     numéro de la nouvelle chambre
     * @param numeroLigne numéro de la ligne dans le fichier
     */
    public static void verifierChambreUnique(
            List<Integer> chambres, int chambre,
            int numeroLigne) {
        // TODO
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
     * @param groupe      groupe contenant les personnes
     *                    et les relations déjà définies
     * @param nom1        nom de la première personne
     * @param nom2        nom de la deuxième personne
     * @param numeroLigne numéro de la ligne dans le fichier
     */
    public static void verifierRelation(
            Groupe groupe, char nom1, char nom2,
            int numeroLigne) {
        // TODO
    }

    /**
     * 7. Vérifie que le nombre de personnes est égal
     * au nombre de chambres et que le groupe n'est pas vide.
     *
     * Exemple valide : 3 personnes et 3 chambres.
     * Exemple invalide : 3 personnes et 2 chambres.
     *
     * @param nomsPersonnes liste des personnes définies
     * @param chambres      liste des chambres définies
     * @param numeroLigne   numéro de la ligne où la
     *                      vérification est effectuée
     */
    public static void verifierNombrePersonnesChambres(
            List<Character> nomsPersonnes,
            List<Integer> chambres,
            int numeroLigne) {
        // TODO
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
     * @param groupe      groupe contenant les personnes définies
     * @param nom         nom de la personne recherchée
     * @param numeroLigne numéro de la ligne dans le fichier
     */
    public static void verifierPersonneExistante(
            Groupe groupe, char nom,
            int numeroLigne) {
        // TODO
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
     * @param nom                 nom de la personne concernée
     * @param numeroLigne         numéro de la ligne dans le fichier
     */
    public static void verifierPreferencesUniques(
            List<Character> preferencesDefinies,
            char nom, int numeroLigne) {
        // TODO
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
     * @param numero      résultat de groupe.chercherChambre()
     * @param nomChambre  numéro original de la chambre
     * @param numeroLigne numéro de la ligne dans le fichier
     */
    public static void verifierChambreExistante(
            int numero, int nomChambre,
            int numeroLigne) {
        // TODO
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
     * @param nomChambre        numéro de la chambre à vérifier
     * @param nom               nom de la personne concernée
     * @param numeroLigne       numéro de la ligne dans le fichier
     */
    public static void verifierChambreNonRepetee(
            List<Integer> chambresUtilisees,
            int nomChambre, char nom,
            int numeroLigne) {
        // TODO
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
     * @param groupe              groupe contenant toutes les personnes
     * @param preferencesDefinies liste des personnes dont
     *                            les préférences sont définies
     * @param numeroLigne         position de fin du fichier
     */
    public static void verifierPreferencesCompletes(
            Groupe groupe,
            List<Character> preferencesDefinies,
            int numeroLigne) {
        // TODO
    }

    /**
     * 13. Vérifie le format du nom d'une personne.
     *
     * Pour notre implémentation actuelle, le nom doit
     * être constitué d'une seule lettre.
     *
     * Exemple valide : "A".
     * Exemples invalides : "AB", "12", "".
     *
     * Cette restriction est provisoire et pourra être
     * modifiée si nous utilisons String au lieu de char.
     *
     * @param nom         nom lu dans le fichier avant conversion
     * @param numeroLigne numéro de la ligne dans le fichier
     */
    public static void verifierNom(
            String nom, int numeroLigne) {
        // TODO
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
     * @param chambre     numéro lu avant conversion en int
     * @param numeroLigne numéro de la ligne dans le fichier
     */
    public static void verifierNumeroChambre(
            String chambre, int numeroLigne) {
        // TODO
    }

    /**
     * Construit une exception avec un message compréhensible
     * indiquant l'origine et la position de l'erreur.
     *
     * Exemple de message :
     * Erreur à la ligne 5 : la personne A est déjà définie.
     *
     * @param numeroLigne numéro de la ligne concernée
     * @param message     description du problème
     * @return exception à lancer
     */
    public static IllegalArgumentException erreur(
            int numeroLigne, String message) {
        // TODO
        throw new UnsupportedOperationException(
                "Méthode non implémentée.");
    }

}