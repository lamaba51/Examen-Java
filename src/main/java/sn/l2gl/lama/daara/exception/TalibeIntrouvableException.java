package sn.l2gl.lama.daara.exception;


public class TalibeIntrouvableException extends DaaraException {


    public TalibeIntrouvableException(String matricule) {
        super("Aucun talibé trouvé avec le matricule : " + matricule);
    }
}