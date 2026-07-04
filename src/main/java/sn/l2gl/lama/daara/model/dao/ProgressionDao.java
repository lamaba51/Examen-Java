package sn.l2gl.lama.daara.model.dao;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import sn.l2gl.lama.daara.exception.ProgressionIntrouvableException;
import sn.l2gl.lama.daara.exception.ProgressionInvalideException;
import sn.l2gl.lama.daara.model.models.Progression;
import sn.l2gl.lama.daara.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

public class ProgressionDao implements Dao<Progression, Long> {

    private final SessionFactory sessionFactory = HibernateUtil.getSessionFactory();

    private Session ouvrirSession() {
        return sessionFactory.openSession();
    }

    @Override
    public Progression inserer(Progression entity) {
        // 1. Valider les données
        validerProgression(entity);

        // 2. Insérer la progression
        try (Session session = ouvrirSession()) {
            session.beginTransaction();
            session.persist(entity);
            session.getTransaction().commit();
            return entity;
        }
    }

    @Override
    public Optional<Progression> trouver(Long id) {
        try (Session session = ouvrirSession()) {
            Progression progression = session.get(Progression.class, id);
            return Optional.ofNullable(progression);
        }
    }

    @Override
    public List<Progression> listerTous() {
        try (Session session = ouvrirSession()) {
            String hql = "FROM Progression ORDER BY dateEvaluation DESC";
            return session.createQuery(hql, Progression.class).list();
        }
    }

    @Override
    public Optional<Progression> modifier(Progression entity) {
        // 1. Vérifier que la progression existe
        if (trouver(entity.getId()).isEmpty()) {
            throw new ProgressionIntrouvableException(entity.getId());
        }

        // 2. Valider les données
        validerProgression(entity);

        // 3. Mettre à jour
        try (Session session = ouvrirSession()) {
            session.beginTransaction();
            Progression merged = session.merge(entity);
            session.getTransaction().commit();
            return Optional.of(merged);
        }
    }

    @Override
    public boolean supprimer(Long id) {
        Progression progression = trouver(id)
                .orElseThrow(() -> new ProgressionIntrouvableException(id));
        try (Session session = ouvrirSession()) {
            session.beginTransaction();
            session.remove(progression);
            session.getTransaction().commit();
            return true;
        }
    }

    // ==========================================================
    // RECHERCHES PAR CRITÈRE (SPÉCIFIQUES À Progression)
    // ==========================================================

    public List<Progression> listerParTalibe(String matriculeTalibe) {
        try (Session session = ouvrirSession()) {
            String hql = "FROM Progression p WHERE p.talibe.matricule = :matricule ORDER BY p.dateEvaluation DESC";
            return session.createQuery(hql, Progression.class)
                    .setParameter("matricule", matriculeTalibe)
                    .list();
        }
    }

    public Progression trouverObligatoire(Long id) {
        return trouver(id)
                .orElseThrow(() -> new ProgressionIntrouvableException(id));
    }

    // ==========================================================
    // MÉTHODE PRIVÉE DE VALIDATION
    // ==========================================================

    private void validerProgression(Progression progression) {
        // Règle 1 : La sourate ne doit pas être vide
        if (progression.getSourate() == null || progression.getSourate().trim().isEmpty()) {
            throw new ProgressionInvalideException("La sourate ne peut pas être vide.");
        }

        // Règle 2 : Le nombre de versets doit être >= 0
        if (progression.getNombreVersets() < 0) {
            throw new ProgressionInvalideException("Le nombre de versets ne peut pas être négatif.");
        }

        // Règle 3 : La date d'évaluation ne doit pas être nulle
        if (progression.getDateEvaluation() == null) {
            throw new ProgressionInvalideException("La date d'évaluation est obligatoire.");
        }

        // Règle 4 : Le talibé ne doit pas être nul
        if (progression.getTalibe() == null) {
            throw new ProgressionInvalideException("Un talibé doit être associé à la progression.");
        }
    }
}