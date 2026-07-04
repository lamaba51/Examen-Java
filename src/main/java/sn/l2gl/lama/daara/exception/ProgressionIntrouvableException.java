package sn.l2gl.lama.daara.exception;


public class ProgressionIntrouvableException extends DaaraException {


    public ProgressionIntrouvableException(Long id) {
        super("Aucune progression trouvée avec l'ID : " + id);
    }
}