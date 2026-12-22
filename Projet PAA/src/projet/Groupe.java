package projet;
import java.util.List;
import java.util.ArrayList;

/**
 * Représente un groupe de personnes et les relations
 * de non-affinité entre les membres du groupe.
 */
public class Groupe {
    private List<Personne> groupe;
    private int[][] relations;

    /*Constructeur */
    public Groupe(List<Personne> groupe) {
        this.groupe = new ArrayList<>(groupe);
        int n = groupe.size();
        this.relations = new int[n][n];
    }

    public Groupe(int n){
        this.groupe=new ArrayList<>();
        for(int i=0;i<n;i++){
            char nom=(char)('A'+i);
            Personne p=new Personne(nom,n);
            this.groupe.add(p);
        }
        this.relations=new int[n][n];
    }

    /**
     * Ajoute une relation de non-affinité entre deux personnes.
     * La relation est symétrique.
     * @param nom1 nom de la première personne
     * @param nom2 nom de la deuxième personne
     * @throws IllegalArgumentException si une personne n'existe pas ou si les noms sont identiques
     */
    public void ajouterRelation(char nom1, char nom2) {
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

    /** @return true si une personne porte ce nom */
    public boolean existe(char nom) {
        return getIndice(nom) != -1;
    }

    /** @return true si prefs contient exactement chaque chambre de 1 à n une seule fois */
    public boolean validerPreferences(int[] prefs) {
        boolean[] vu = new boolean[prefs.length + 1];
        for (int c : prefs) {
            if (c < 1 || c > groupe.size() || vu[c]) return false;
            vu[c] = true;
        }
        return true;
    }

    /** @return les indices des personnes que la personne d'indice i n'aime pas */
    public List<Integer> getVoisins(int i) {
        List<Integer> voisins = new ArrayList<>();
        for (int j = 0; j < groupe.size(); j++) {
            if (relations[i][j] == 1) voisins.add(j);
        }
        return voisins;
    }

    public int getNombrePersonnes() {
        return groupe.size();
    }

    public int getIndice(char nom) {
        for (int i = 0; i < groupe.size(); i++) {
            if (groupe.get(i).getNom()==nom) {
                return i;
            }
        }
        return -1;
    }

    public Personne getPersonne(char nom) {
        int i = getIndice(nom);
        if (i == -1) {
        throw new IllegalArgumentException(
            "Personne inexistante."
            );
        }
        return groupe.get(i);
    }

    public List<Personne> getPersonnes(){
        return this.groupe;
    }

    public Personne getPersonne(int index){
        return groupe.get(index);
    }

    public boolean sontEnConflit(int i, int j) {
        return relations[i][j] == 1;
    }
}

