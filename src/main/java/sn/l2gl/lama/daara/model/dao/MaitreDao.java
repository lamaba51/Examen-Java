package sn.l2gl.lama.daara.model.dao;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import sn.l2gl.lama.daara.exception.MaitreDejaExistantException;
import sn.l2gl.lama.daara.exception.MaitreIntrouvableException;
import sn.l2gl.lama.daara.exception.SuppressionImpossibleException;
import sn.l2gl.lama.daara.model.models.Maitre;
import sn.l2gl.lama.daara.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

public class MaitreDao implements Dao<Maitre, String> {

    private final SessionFactory sessionFactory = HibernateUtil.getSessionFactory();

    private Session ouvrirSession() {
        return sessionFactory.openSession();
    }

    @Override
    public Maitre inserer(Maitre entity) {
        if (trouver(entity.getMatricule()).isPresent()) {
            throw new MaitreDejaExistantException(entity.getMatricule());
        }
        try (Session session = ouvrirSession()) {
            session.beginTransaction();
            session.persist(entity);
            session.getTransaction().commit();
            return entity;
        }
    }

    @Override
    public Optional<Maitre> trouver(String id) {
        try (Session session = ouvrirSession()) {
            Maitre maitre = session.get(Maitre.class, id);
            return Optional.ofNullable(maitre);
        }
    }

    @Override
    public List<Maitre> listerTous() {
        try (Session session = ouvrirSession()) {
            String hql = "FROM Maitre ORDER BY nomComplet";
            return session.createQuery(hql, Maitre.class).list();
        }
    }

    @Override
    public Optional<Maitre> modifier(Maitre entity) {
        if (trouver(entity.getMatricule()).isEmpty()) {
            throw new MaitreIntrouvableException(entity.getMatricule());
        }
        try (Session session = ouvrirSession()) {
            session.beginTransaction();
            Maitre merged = session.merge(entity);
            session.getTransaction().commit();
            return Optional.of(merged);
        }
    }

    @Override
    public boolean supprimer(String id) {
        Maitre maitre = trouver(id)
                .orElseThrow(() -> new MaitreIntrouvableException(id));
        try (Session session = ouvrirSession()) {
            session.beginTransaction();
            session.remove(maitre);
            session.getTransaction().commit();
            return true;
        } catch (Exception e) {
            if (e.getMessage().contains("foreign key constraint")) {
                throw new SuppressionImpossibleException(
                        "Le maître " + id + " encadre des classes. " +
                                "Supprimez d'abord les classes associées."
                );
            }
            throw new RuntimeException("Erreur lors de la suppression du maître", e);
        }
    }

    public List<Maitre> rechercherParNom(String nom) {
        try (Session session = ouvrirSession()) {
            String hql = "FROM Maitre m WHERE LOWER(m.nomComplet) LIKE LOWER(:nom) ORDER BY m.nomComplet";
            return session.createQuery(hql, Maitre.class)
                    .setParameter("nom", "%" + nom + "%")
                    .list();
        }
    }

    public Maitre trouverObligatoire(String matricule) {
        return trouver(matricule)
                .orElseThrow(() -> new MaitreIntrouvableException(matricule));
    }
}