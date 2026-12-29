package projet;

/**
 * Représente une personne du groupe, identifiée par son nom et possédant
 * un ordre de préférence sur les chambres. L'affectation de la chambre est
 * gérée séparément par la classe Affectation.
 */
public class Personne {
	//définition des attributs
	private String nom;
	private int[] pref;
	
	/** Constructeur
	 * Crée une personne et initialise un tableau de préférences non renseigné.
	 * @param nom nom de la personne
	 * @param n nombre de chambres disponibles
	 */
	public Personne(String nom, int n) {
		this.nom = nom;
		this.pref = new int[n];
	}
	
	/**
	 * Donne le nom de la personne.
	 * @return nom de la personne
	 */
	public String getNom() {
		return this.nom;
	}
	
	/**
	 * Donne accès à la liste actuelle des préférences de la personne.
	 * @return tableau des numéros internes des chambres, classés par préférence décroissante
	 */
	public int[] getPref() {
		return this.pref;
	}
	
	/** Methodes
	 * Recherche la position d'une chambre dans la liste des préférences.
	 * Plus la position est petite, plus la chambre est préférée.
	 * @param chambre numéro interne de la chambre recherchée
	 * @return position de la chambre (à partir de 0), ou -1 si elle n'apparaît pas
	 */
	public int getPos(int chambre) {
		int pos = -1;
		for (int i=0;i<pref.length;i++) {
			if (chambre == pref[i]) {
				pos = i;
			}
		}
		return pos;
		
	}

	 /**
     * Remplace les préférences actuelles par une liste déjà vérifiée.
     * @param liste tableau des numéros internes des chambres, de la plus préférée à la moins préférée
     */
    public void ajouterPref(int[] liste) {
        this.pref = liste;
    }
}
