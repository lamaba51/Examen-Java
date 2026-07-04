package sn.l2gl.lama.daara.exception;


public class MaitreIntrouvableException extends DaaraException {


    public MaitreIntrouvableException(String matricule) {
        super("Aucun maître trouvé avec le matricule : " + matricule);
    }
}