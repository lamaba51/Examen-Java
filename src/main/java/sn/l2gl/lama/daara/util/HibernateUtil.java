package sn.l2gl.lama.daara.util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HibernateUtil {

    private static final Logger logger = LoggerFactory.getLogger(HibernateUtil.class);
    private static SessionFactory sessionFactory;

    static {
        try {
            logger.info("===== DÉMARRAGE DE HIBERNATE =====");

            Configuration configuration = new Configuration();
            configuration.configure();
            sessionFactory = configuration.buildSessionFactory();

            logger.info("✅ SessionFactory créée avec succès !");

        } catch (Exception e) {
            logger.error("❌ Échec de l'initialisation de Hibernate", e);
            throw new ExceptionInInitializerError(
                    "Impossible de créer la SessionFactory. Vérifie hibernate.cfg.xml"
            );
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public static void shutdown() {
        if (sessionFactory != null) {
            logger.info("Fermeture de la SessionFactory...");
            sessionFactory.close();
            logger.info("✅ SessionFactory fermée.");
        }
    }
}