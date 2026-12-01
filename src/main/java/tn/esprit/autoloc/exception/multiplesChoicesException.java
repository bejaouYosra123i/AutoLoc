package tn.esprit.autoloc.exception;

public class multiplesChoicesException extends RuntimeException {


    public multiplesChoicesException(String ressource, String field , String value ) {
        super(ressource + " trouvé plusieurs fois  avec  " + field + " '" + value + "'" );
    }


}