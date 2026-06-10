package partie2;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

public class OutilsGeneriques {

    public static <T extends Comparable<T>> T max(List<T> liste) {
        if (liste == null || liste.isEmpty()) {
            throw new NoSuchElementException("La liste est vide.");
        }
        return liste.stream().max(Comparable::compareTo).get();
    }

    public static <T> String concat(List<T> liste, String sep) {
        return liste.stream()
                .map(Object::toString)
                .collect(Collectors.joining(sep));
    }
}
