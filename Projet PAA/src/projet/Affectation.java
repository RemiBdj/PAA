package projet;
import java.util.ArrayList;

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

    public void echangerChambre(char a, char b){        //Echange les chambres de deux personnes
        int tmp=chambres[groupe.getIndice(a)];
        chambres[groupe.getIndice(a)] = chambres[groupe.getIndice(b)];
        chambres[groupe.getIndice(b)] = tmp;
    }

    @Override
    public String toString(){                   //Redéfinition de toString() pour l'affichage demandé
        StringBuffer sb=new StringBuffer();
        for(int i=0;i<groupe.getNombrePersonnes();i++){
            Personne p=groupe.getPersonne(i);
            sb.append(p.getNom() + " : " + chambres[i] +"\n");
        }
        return sb.toString();
    }
}