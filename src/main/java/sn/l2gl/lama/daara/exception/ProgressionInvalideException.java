package sn.l2gl.lama.daara.exception;


public class ProgressionInvalideException extends DaaraException {


    public ProgressionInvalideException(String message) {
        super("Données de progression invalides : " + message);
    }
}