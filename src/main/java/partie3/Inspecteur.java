package partie3;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class Inspecteur {

    public static String getNomTable(Class<?> clazz) {
        if (!clazz.isAnnotationPresent(Entite.class)) {
            throw new IllegalArgumentException("La classe " + clazz.getSimpleName() + " n'est pas annotée avec @Entite.");
        }
        Entite entite = clazz.getAnnotation(Entite.class);
        String table = entite.table();
        return (table == null || table.isBlank()) ? clazz.getSimpleName().toLowerCase() : table;
    }

    public static List<String> getColonnes(Class<?> clazz) {
        return Arrays.stream(clazz.getDeclaredFields())
                .filter(f -> f.isAnnotationPresent(Colonne.class))
                .map(f -> {
                    String nom = f.getAnnotation(Colonne.class).nom();
                    return (nom == null || nom.isBlank()) ? f.getName() : nom;
                })
                .collect(Collectors.toList());
    }

    public static List<String> getColonnesObligatoires(Class<?> clazz) {
        return Arrays.stream(clazz.getDeclaredFields())
                .filter(f -> f.isAnnotationPresent(Colonne.class) && !f.getAnnotation(Colonne.class).nullable())
                .map(f -> {
                    String nom = f.getAnnotation(Colonne.class).nom();
                    return (nom == null || nom.isBlank()) ? f.getName() : nom;
                })
                .collect(Collectors.toList());
    }

    public static List<String> getMethodesLoggables(Class<?> clazz, String niveau) {
        return Arrays.stream(clazz.getDeclaredMethods())
                .filter(m -> m.isAnnotationPresent(Loggable.class) && m.getAnnotation(Loggable.class).niveau().equals(niveau))
                .map(Method::getName)
                .collect(Collectors.toList());
    }
}
