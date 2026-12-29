package projet;
import java.util.*;


public class Affectation{
    private Groupe groupe;
    private int[] chambres;

    public Affectation(Groupe groupe){
        this.groupe=groupe;
        this.chambres = new int[groupe.getNombrePersonnes()];
    }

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

    /** @return le numéro interne de la chambre de la personne d'indice i */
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