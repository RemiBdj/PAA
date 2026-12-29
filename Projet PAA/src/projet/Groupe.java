package projet;
import java.util.List;
import java.util.ArrayList;

/**
 * Représente un groupe de personnes, les chambres disponibles et les relations
 * de non-affinité entre les membres du groupe.
 * Les personnes sont repérées par un indice de 0 à n - 1 et les chambres par
 * un numéro interne de 1 à n, distinct de leur nom dans le fichier.
 */
public class Groupe {
    // Liste des personnes du groupe dans leur ordre de définition.
    private List<Personne> groupe;
    // Matrice symétrique des relations : 1 si deux personnes se détestent, 0 sinon.
    private int[][] relations;
    //Noms des chambres, dans l'ordre de leurs numéros internes.
    private List<String> nomsChambres;

    /**
     * Construit un groupe à partir d'une liste de personnes et crée les chambres
     * par défaut. Aucune relation de non-affinité n'est définie initialement.
     * @param groupe liste des personnes à intégrer au groupe
     */
    public Groupe(List<Personne> groupe) {
        this.groupe = new ArrayList<>(groupe);
        int n = groupe.size();
        this.relations = new int[n][n];
        this.nomsChambres = chambresParDefaut(n);
    }

    /**
     * Construit un groupe pour la saisie manuelle. Les personnes sont nommées
     * P1, P2, etc., et les chambres portent les noms de 1 à n.
     * @param n nombre de personnes et de chambres à créer (strictement positif)
     */
    public Groupe(int n){
        this.groupe=new ArrayList<>();
        for(int i=0;i<n;i++){
            String nom= "P"+(i+1);
            Personne p=new Personne(nom,n);
            this.groupe.add(p);
        }
        this.relations=new int[n][n];
        this.nomsChambres = chambresParDefaut(n);
    }

    /**
     * Construit un groupe avec les personnes et les noms de chambres fournis.
     * Les deux listes doivent correspondre à un même nombre de personnes et de chambres.
     * @param personnes liste des personnes du groupe
     * @param nomsChambres liste des noms de chambres dans l'ordre de définition
     */
    public Groupe(List<Personne> personnes, List<String> nomsChambres) {
        this.groupe = new ArrayList<>(personnes);
        int n = personnes.size();
        this.relations = new int[n][n];
        this.nomsChambres = new ArrayList<>(nomsChambres);
    }

    /**
     * Ajoute une relation de non-affinité entre deux personnes.
     * La relation est symétrique.
     * @param nom1 nom de la première personne
     * @param nom2 nom de la deuxième personne
     * @throws IllegalArgumentException si une personne n'existe pas ou si les noms sont identiques
     */
    public void ajouterRelation(String nom1, String nom2) {
        int i = getIndice(nom1);
        int j = getIndice(nom2);

        if (i == -1 || j == -1) {
            throw new IllegalArgumentException(
                "Personne inexistante."
            );
        }

        if (i == j) {
            throw new IllegalArgumentException(
                "Une personne ne peut pas avoir "
                + "une relation avec elle-même."
            );
        }

        relations[i][j] = 1;
        relations[j][i] = 1;
    }

   /**
     * Vérifie si une personne portant le nom indiqué appartient au groupe.
     * @param nom nom de la personne recherchée
     * @return true si la personne existe, false sinon
     */
    public boolean existe(String nom) {
        return getIndice(nom) != -1;
    }

    /**
     * Vérifie qu'une liste de préférences de taille n contient uniquement des
     * numéros internes de chambres valides, sans doublons.
     * @param prefs liste des préférences à vérifier, de taille égale au nombre de personnes
     * @return true si les numéros sont valides et distincts, false sinon
     */
    public boolean validerPreferences(int[] prefs) {
        boolean[] vu = new boolean[prefs.length + 1];
        for (int c : prefs) {
            if (c < 1 || c > groupe.size() || vu[c]) return false;
            vu[c] = true;
        }
        return true;
    }

    /**
     * Génère les noms des chambres utilisées en mode manuel.
     * @param n nombre de chambres à créer
     * @return liste des noms de chambres, de "1" à "n", sous forme de chaînes
     */
   private static List<String> chambresParDefaut(int n) {
    List<String> l = new ArrayList<>();
    for (int c = 1; c <= n; c++) {
        l.add(String.valueOf(c));
    }
    return l;
}

    /**
     * Recherche le numéro interne associé au nom d'une chambre.
     * @param nom nom original de la chambre
     * @return numéro interne de 1 à n, ou -1 si la chambre n'existe pas
     */
    public int chercherChambre(String nom) {
        int k = nomsChambres.indexOf(nom);
        return (k == -1) ? -1 : k + 1;
    }

     /**
     * Retrouve le nom original d'une chambre à partir de son numéro interne.
     * @param numero numéro interne de la chambre, de 1 à n
     * @return nom original de la chambre
     * @throws IndexOutOfBoundsException si le numéro ne correspond à aucune chambre
     */
    public String getNomChambre(int numero) {
        return nomsChambres.get(numero - 1);
    }

    /**
     * Recherche les voisins d'une personne dans le graphe de non-affinité.
     * @param i indice de la personne dans le groupe
     * @return liste des indices des personnes avec lesquelles elle est en conflit
     */
    public List<Integer> getVoisins(int i) {
        List<Integer> voisins = new ArrayList<>();
        for (int j = 0; j < groupe.size(); j++) {
            if (relations[i][j] == 1) voisins.add(j);
        }
        return voisins;
    }

     /**
     * Donne la taille du groupe.
     * @return nombre de personnes du groupe
     */
    public int getNombrePersonnes() {
        return groupe.size();
    }

     /**
     * Recherche l'indice d'une personne à partir de son nom.
     * @param nom nom de la personne recherchée
     * @return indice de 0 à n - 1, ou -1 si la personne n'existe pas
     */
    public int getIndice(String nom) {
        for (int i = 0; i < groupe.size(); i++) {
            if (groupe.get(i).getNom().equals(nom)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Retrouve la personne correspondant au nom indiqué.
     * @param nom nom de la personne recherchée
     * @return personne portant ce nom
     * @throws IllegalArgumentException si aucune personne ne porte ce nom
     */
    public Personne getPersonne(String nom) {
        int i = getIndice(nom);
        if (i == -1) {
        throw new IllegalArgumentException(
            "Personne inexistante."
            );
        }
        return groupe.get(i);
    }

    /**
     * Donne accès aux personnes du groupe dans leur ordre de définition.
     * @return liste des personnes du groupe
     */
    public List<Personne> getPersonnes(){
        return this.groupe;
    }

     /**
     * Retrouve une personne à partir de son indice dans le groupe.
     * @param index indice de la personne, de 0 à n - 1
     * @return personne située à cet indice
     * @throws IndexOutOfBoundsException si l'indice est hors limites
     */
    public Personne getPersonne(int index){
        return groupe.get(index);
    }

     /**
     * Vérifie si deux personnes sont reliées par une relation de non-affinité.
     * @param i indice de la première personne
     * @param j indice de la deuxième personne
     * @return true si les deux personnes sont en conflit, false sinon
     */
    public boolean sontEnConflit(int i, int j) {
        return relations[i][j] == 1;
    }
}

