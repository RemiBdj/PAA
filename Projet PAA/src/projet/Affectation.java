package projet;
import java.util.*;

/**
 * Représente la répartition des chambres entre les personnes d'un groupe.
 * Permet de calculer le nombre de personnes jalouses et de rechercher une
 * affectation de coût réduit au moyen d'échanges de chambres.
 */
public class Affectation{
    //Groupe auquel cette affectation est associée.
    private Groupe groupe;
    // Numéro interne de la chambre attribuée à chaque personne, selon son
    // indice dans le groupe. Une case vaut 0 avant l'initialisation.
    private int[] chambres;

    /**
     * Crée une affectation non initialisée pour le groupe indiqué.
     * @param groupe groupe dont les chambres doivent être réparties
     */
    public Affectation(Groupe groupe){
        this.groupe=groupe;
        this.chambres = new int[groupe.getNombrePersonnes()];
    }

     /**
     * Calcule le coût de l'affectation actuelle, supposée initialisée.
     * Une personne est jalouse si elle préfère la chambre d'une personne
     * avec laquelle elle est en conflit. Chaque personne jalouse est comptée une seule fois.
     * @return nombre de personnes jalouses
     */
    public int cout() {
        int cout = 0;
        for (int i = 0; i < chambres.length; i++) {
            Personne p = groupe.getPersonne(i);
            for (int j = 0; j < chambres.length; j++) {
                if (groupe.sontEnConflit(i, j) && p.getPos(chambres[j]) < p.getPos(chambres[i])) {
                    cout++;
                    break;
                }
            }
        }
        return cout;
    }

    public void naif(){                        //Affectation naive qui affecte à chaque personne la première chambre disponible dans sa liste de préférences
        int n=groupe.getNombrePersonnes();
        ArrayList<Integer> occupees= new ArrayList<>();
        for(int i=0;i<n;i++){
            Personne p=groupe.getPersonne(i);
            for(int x : p.getPref()){
                if(!occupees.contains(x)){
                    chambres[i] = x;
                    occupees.add(x);
                    break;
                }
            }
        }
    }

    public void echangerChambre(String a, String b){        //Echange les chambres de deux personnes
        int tmp=chambres[groupe.getIndice(a)];
        chambres[groupe.getIndice(a)] = chambres[groupe.getIndice(b)];
        chambres[groupe.getIndice(b)] = tmp;
    }

    public void echanger(int i, int j) {
        int tmp = chambres[i];
        chambres[i] = chambres[j];
        chambres[j] = tmp;
    }

    public void rechercheNaive(int k) {  //Implémentation de l'algorithme en pseudo-code
        Random rnd = new Random();
        int n = chambres.length;
        int coutActuel = cout();

        for (int it = 0; it < k; it++) {
            int p = rnd.nextInt(n);
            List<Integer> voisins = groupe.getVoisins(p);
            if (voisins.isEmpty()) continue;
            int q = voisins.get(rnd.nextInt(voisins.size()));

            echanger(p, q);
            int coutNouveau = cout();
            if (coutNouveau < coutActuel) {
                coutActuel = coutNouveau;
            } else {
                echanger(p, q);
            }
        }
    }

    /**
     * Meilleur algorithme de recherche pour réduire le cout.
     * @param k nombre de tentatives
     */
    public void rechercheV2(int k) {
        Random rnd = new Random();
        int n = chambres.length;
        int coutActuel = cout();

        for (int i = 0; i < k && coutActuel > 0; i++) {
            int p = rnd.nextInt(n);
            int q = rnd.nextInt(n);    // on choisit q aléatoirement parmi toutes les personnes, pas seulement les voisins

            echanger(p, q);
            int coutNouveau = cout();
            if (coutNouveau <= coutActuel) {
                coutActuel = coutNouveau;   // on garde S'
            } else {
                echanger(p, q);             // on annule
            }
        }
    }

    /**
     * Lance rechercheV2 plusieurs fois et garde la meilleure affectation.
     * @param essais nombre de redémarrages
     * @param k      nombre de tentatives par essai
     */
    public void rechercheV3(int essais, int k) {
        Random rnd = new Random();
        int[] meilleur = chambres.clone();
        int coutMeilleur = cout();

        for (int e = 0; e < essais && coutMeilleur > 0; e++) {
            if (e > 0) melanger(rnd);
            rechercheV2(k);
            int c = cout();
            if (c < coutMeilleur) {
                coutMeilleur = c;
                meilleur = chambres.clone();
            }
        }
        chambres = meilleur;
    }

    /** Mélange les chambres au hasard (Fisher-Yates). */
    private void melanger(Random rnd) {
        for (int i = chambres.length - 1; i > 0; i--) {
            echanger(i, rnd.nextInt(i + 1));
        }
    }

    /**
     * Donne le numéro interne de la chambre attribuée à une personne.
     * @param i indice de la personne dans le groupe
     * @return numéro interne de la chambre attribuée, ou 0 avant initialisation
     */
    public int getChambreAttribuee(int i) {
        return chambres[i];
    }

    @Override
    public String toString(){                   //Redéfinition de toString() pour l'affichage demandé
        StringBuffer sb=new StringBuffer();
        for(int i=0;i<groupe.getNombrePersonnes();i++){
            Personne p=groupe.getPersonne(i);
            sb.append(p.getNom() + " : " + groupe.getNomChambre(chambres[i]) + "\n");
        }
        return sb.toString();
    }
}