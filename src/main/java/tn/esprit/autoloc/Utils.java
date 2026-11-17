package tn.esprit.autoloc;

public final class Utils {

    private Utils() {
        // Constructeur privé pour masquer le constructeur public implicite dans une classe utilitaire
    }

    public static boolean isNotEmpty(String str) {
        return str != null && !str.trim().isEmpty();
    }
}
