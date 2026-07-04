package sn.l2gl.lama.daara.exception;


public class SuppressionImpossibleException extends DaaraException {


    public SuppressionImpossibleException(String message) {
        super("Suppression impossible : " + message);
    }
}