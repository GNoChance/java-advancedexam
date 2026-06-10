package partie1;

public abstract class Forgeron {

    public abstract Arme forger();

    public final String presenterArme() {
        Arme a = forger();
        return "Arme forgee: " + a.nom() + " (" + a.degats() + " degats)";
    }
}
