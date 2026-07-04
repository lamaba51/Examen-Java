package sn.l2gl.lama.daara.model.dao;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import sn.l2gl.lama.daara.exception.TalibeDejaExistantException;
import sn.l2gl.lama.daara.exception.TalibeIntrouvableException;
import sn.l2gl.lama.daara.exception.SuppressionImpossibleException;
import sn.l2gl.lama.daara.model.models.Talibe;
import sn.l2gl.lama.daara.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

public class TalibeDao implements Dao<Talibe, String> {

    private final SessionFactory sessionFactory = HibernateUtil.getSessionFactory();

    private Session ouvrirSession() {
        return sessionFactory.openSession();
    }

    @Override
    public Talibe inserer(Talibe entity) {
        if (trouver(entity.getMatricule()).isPresent()) {
            throw new TalibeDejaExistantException(entity.getMatricule());
        }
        try (Session session = ouvrirSession()) {
            session.beginTransaction();
            session.persist(entity);
            session.getTransaction().commit();
            return entity;
        }
    }

    @Override
    public Optional<Talibe> trouver(String id) {
        try (Session session = ouvrirSession()) {
            Talibe talibe = session.get(Talibe.class, id);
            return Optional.ofNullable(talibe);
        }
    }

    @Override
    public List<Talibe> listerTous() {
        try (Session session = ouvrirSession()) {
            String hql = "FROM Talibe ORDER BY nom, prenom";
            return session.createQuery(hql, Talibe.class).list();
        }
    }

    @Override
    public Optional<Talibe> modifier(Talibe entity) {
        if (trouver(entity.getMatricule()).isEmpty()) {
            throw new TalibeIntrouvableException(entity.getMatricule());
        }
        try (Session session = ouvrirSession()) {
            session.beginTransaction();
            Talibe merged = session.merge(entity);
            session.getTransaction().commit();
            return Optional.of(merged);
        }
    }

    @Override
    public boolean supprimer(String id) {
        Talibe talibe = trouver(id)
                .orElseThrow(() -> new TalibeIntrouvableException(id));
        try (Session session = ouvrirSession()) {
            session.beginTransaction();
            session.remove(talibe);
            session.getTransaction().commit();
            return true;
        } catch (Exception e) {
            if (e.getMessage().contains("foreign key constraint")) {
                throw new SuppressionImpossibleException(
                        "Le talibé " + id + " a des progressions. " +
                                "Supprimez d'abord les progressions associées."
                );
            }
            throw new RuntimeException("Erreur lors de la suppression du talibé", e);
        }
    }



    public List<Talibe> rechercherParNom(String nom) {
        try (Session session = ouvrirSession()) {
            String hql = "FROM Talibe t WHERE LOWER(t.nom) LIKE LOWER(:nom) ORDER BY t.nom, t.prenom";
            return session.createQuery(hql, Talibe.class)
                    .setParameter("nom", "%" + nom + "%")
                    .list();
        }
    }

    public List<Talibe> listerParClasse(String codeClasse) {
        try (Session session = ouvrirSession()) {
            String hql = "FROM Talibe t WHERE t.classe.code = :codeClasse ORDER BY t.nom, t.prenom";
            return session.createQuery(hql, Talibe.class)
                    .setParameter("codeClasse", codeClasse)
                    .list();
        }
    }

    public Talibe trouverObligatoire(String matricule) {
        return trouver(matricule)
                .orElseThrow(() -> new TalibeIntrouvableException(matricule));
    }
}