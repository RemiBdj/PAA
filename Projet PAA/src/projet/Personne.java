package projet;

public class Personne {
	//définition des attributs
	private char nom;
	private int[] pref;
	
	//constructeurs
	
	public Personne(char nom, int n) {
		this.nom = nom;
		this.pref = new int[n];
	}
	
	public char getNom() {
		return this.nom;
	}
	
	public int[] getPref() {
		return this.pref;
	}
	
	//methodes
	
	public int getPos(int chambre) {
		int pos = -1;
		for (int i=0;i<pref.length;i++) {
			if (chambre == pref[i]) {
				pos = i;
			}
		}
		return pos;
		
	}

    public void ajouterPref(int[] liste) {
        this.pref = liste;
    }
}
