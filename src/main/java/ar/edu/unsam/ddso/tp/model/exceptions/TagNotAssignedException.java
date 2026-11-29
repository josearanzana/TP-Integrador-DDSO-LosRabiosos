package ar.edu.unsam.ddso.tp.model.exceptions;

public class TagNotAssignedException extends RuntimeException {

    public TagNotAssignedException(String tagName) {
        super("The digitization does not have the tag '" + tagName + "'");
    }
}
