package projet;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Enregistre le groupe et son affectation actuelle dans un fichier texte
 * au format demandé. Les données d'origine et les noms des chambres sont
 * conservés, et les affectations sont ajoutées à la fin du fichier.
 */
public class SauvegardeFichier {

    /**
     * Sauvegarde le groupe et la solution actuelle.
     *
     * @param g groupe de personnes
     * @param a affectation actuelle
     * @param cheminSource chemin du fichier d'origine
     * @param cheminDestination chemin du fichier à créer
     * @throws IOException si le fichier ne peut pas être créé
     * @throws IllegalArgumentException si les chemins sont identiques
     */
    public static void sauvegarder(Groupe g, Affectation a,
            String cheminSource, String cheminDestination)
            throws IOException {

        Path source = Path.of(cheminSource)
                .toAbsolutePath().normalize();

        Path destination = Path.of(cheminDestination)
                .toAbsolutePath().normalize();

        if (source.equals(destination)) {
            throw new IllegalArgumentException(
                "Le fichier de destination doit être différent du fichier d'origine."
            );
        }

        List<String> lignes = new ArrayList<>();
        int n = g.getNombrePersonnes();

        // 1. Personnes
        for (int i = 0; i < n; i++) {
            lignes.add("personne(" 
                + g.getPersonne(i).getNom() + ").");
        }

        // 2. Chambres
        for (int i = 1; i <= n; i++) {
            lignes.add("chambre(" 
                + g.getNomChambre(i) + ").");
        }

        // 3. Relations
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (g.sontEnConflit(i, j)) {
                    lignes.add("deteste("
                        + g.getPersonne(i).getNom()
                        + "," 
                        + g.getPersonne(j).getNom()
                        + ").");
                }
            }
        }

        // 4. Préférences
        for (int i = 0; i < n; i++) {
            Personne p = g.getPersonne(i);

            StringBuilder ligne =
                new StringBuilder("preferences(");

            ligne.append(p.getNom());

            for (int numero : p.getPref()) {
                ligne.append(",")
                    .append(g.getNomChambre(numero));
            }

            ligne.append(").");
            lignes.add(ligne.toString());
        }

        // 5. Affectation actuelle
        for (int i = 0; i < n; i++) {
            lignes.add("affectation("
                + g.getPersonne(i).getNom()
                + ","
                + g.getNomChambre(a.getChambreAttribuee(i))
                + ").");
        }

        // Écriture du fichier
        try {
            Files.write(destination, lignes,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW,
                StandardOpenOption.WRITE);

        } catch (FileAlreadyExistsException e) {
            throw new IOException(
                "Ce fichier existe déjà. Choisissez un autre nom.", e
            );
        }
    }
}