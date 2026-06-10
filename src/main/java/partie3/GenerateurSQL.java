package partie3;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class GenerateurSQL {

    public static String genererSelect(Class<?> clazz) {
        if (!clazz.isAnnotationPresent(Entite.class)) {
            throw new IllegalArgumentException("La classe " + clazz.getSimpleName() + " n'est pas annotée avec @Entite.");
        }
        String table = Inspecteur.getNomTable(clazz);
        List<String> colonnes = Inspecteur.getColonnes(clazz);
        String colonnesStr = String.join(", ", colonnes);
        return "SELECT " + colonnesStr + " FROM " + table;
    }

    public static String genererInsert(Object objet) throws Exception {
        if (objet == null) {
            throw new IllegalArgumentException("L'objet ne peut pas être null.");
        }
        Class<?> clazz = objet.getClass();
        if (!clazz.isAnnotationPresent(Entite.class)) {
            throw new IllegalArgumentException("La classe " + clazz.getSimpleName() + " n'est pas annotée avec @Entite.");
        }
        String table = Inspecteur.getNomTable(clazz);

        List<String> colonnes = new ArrayList<>();
        List<String> valeurs = new ArrayList<>();

        for (Field field : clazz.getDeclaredFields()) {
            if (!field.isAnnotationPresent(Colonne.class)) continue;

            Colonne colonne = field.getAnnotation(Colonne.class);
            field.setAccessible(true);
            Object valeur = field.get(objet);

            if (!colonne.nullable() && valeur == null) {
                String nomColonne = colonne.nom().isBlank() ? field.getName() : colonne.nom();
                throw new IllegalStateException("Le champ obligatoire '" + nomColonne + "' est null.");
            }

            String nomColonne = colonne.nom().isBlank() ? field.getName() : colonne.nom();
            colonnes.add(nomColonne);

            if (valeur instanceof String) {
                valeurs.add("'" + valeur + "'");
            } else {
                valeurs.add(String.valueOf(valeur));
            }
        }

        return "INSERT INTO " + table + " (" + String.join(", ", colonnes) + ") VALUES (" + String.join(", ", valeurs) + ")";
    }
}
