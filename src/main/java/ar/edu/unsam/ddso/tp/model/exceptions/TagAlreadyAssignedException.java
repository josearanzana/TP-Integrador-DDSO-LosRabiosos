package ar.edu.unsam.ddso.tp.model.exceptions;

public class TagAlreadyAssignedException extends RuntimeException {

    public TagAlreadyAssignedException(String tagName) {
        super("The digitization already has the tag '" + tagName + "'");
    }
}
