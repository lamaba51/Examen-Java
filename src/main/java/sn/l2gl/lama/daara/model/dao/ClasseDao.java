package sn.l2gl.lama.daara.model.dao;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import sn.l2gl.lama.daara.exception.ClasseDejaExistanteException;
import sn.l2gl.lama.daara.exception.ClasseIntrouvableException;
import sn.l2gl.lama.daara.exception.SuppressionImpossibleException;
import sn.l2gl.lama.daara.model.models.Classe;
import sn.l2gl.lama.daara.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

public class ClasseDao implements Dao<Classe, String> {

    private final SessionFactory sessionFactory = HibernateUtil.getSessionFactory();

    private Session ouvrirSession() {
        return sessionFactory.openSession();
    }

    @Override
    public Classe inserer(Classe entity) {
        if (trouver(entity.getCode()).isPresent()) {
            throw new ClasseDejaExistanteException(entity.getCode());
        }
        try (Session session = ouvrirSession()) {
            session.beginTransaction();
            session.persist(entity);
            session.getTransaction().commit();
            return entity;
        }
    }

    @Override
    public Optional<Classe> trouver(String id) {
        try (Session session = ouvrirSession()) {
            Classe classe = session.get(Classe.class, id);
            return Optional.ofNullable(classe);
        }
    }

    @Override
    public List<Classe> listerTous() {
        try (Session session = ouvrirSession()) {
            String hql = "FROM Classe ORDER BY libelle";
            return session.createQuery(hql, Classe.class).list();
        }
    }

    @Override
    public Optional<Classe> modifier(Classe entity) {
        if (trouver(entity.getCode()).isEmpty()) {
            throw new ClasseIntrouvableException(entity.getCode());
        }
        try (Session session = ouvrirSession()) {
            session.beginTransaction();
            Classe merged = session.merge(entity);
            session.getTransaction().commit();
            return Optional.of(merged);
        }
    }

    @Override
    public boolean supprimer(String id) {
        Classe classe = trouver(id)
                .orElseThrow(() -> new ClasseIntrouvableException(id));
        try (Session session = ouvrirSession()) {
            session.beginTransaction();
            session.remove(classe);
            session.getTransaction().commit();
            return true;
        } catch (Exception e) {
            if (e.getMessage().contains("foreign key constraint")) {
                throw new SuppressionImpossibleException(
                        "La classe " + id + " contient des talibés. " +
                                "Supprimez d'abord les talibés associés."
                );
            }
            throw new RuntimeException("Erreur lors de la suppression de la classe", e);
        }
    }



    public List<Classe> rechercherParLibelle(String libelle) {
        try (Session session = ouvrirSession()) {
            String hql = "FROM Classe c WHERE LOWER(c.libelle) LIKE LOWER(:libelle) ORDER BY c.libelle";
            return session.createQuery(hql, Classe.class)
                    .setParameter("libelle", "%" + libelle + "%")
                    .list();
        }
    }

    public Classe trouverObligatoire(String code) {
        return trouver(code)
                .orElseThrow(() -> new ClasseIntrouvableException(code));
    }
}