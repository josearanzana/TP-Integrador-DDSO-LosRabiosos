package ar.edu.unsam.ddso.tp.model.exceptions;

public class TagInUseException extends RuntimeException {

    public TagInUseException(String tagName) {
        super("The tag '" + tagName + "' is assigned to digitizations and cannot be deleted");
    }
}
