package projet;

public class Personne {
	//définition des attributs
	private String nom;
	private int[] pref;
	
	//constructeurs
	
	public Personne(String nom, int n) {
		this.nom = nom;
		this.pref = new int[n];
	}
	
	public String getNom() {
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
