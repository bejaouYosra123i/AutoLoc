package tn.esprit.autoloc.exception;

public class MultiplesChoicesException extends RuntimeException {

    public MultiplesChoicesException(String ressource, String field, String value) {
        super(ressource + " trouvé plusieurs fois  avec  " + field + " '" + value + "'");
    }

}
