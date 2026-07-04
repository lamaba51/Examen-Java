package sn.l2gl.lama.daara;

import sn.l2gl.lama.daara.util.HibernateUtil;

public class TestConnexion {

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("        TEST DE CONNEXION HIBERNATE     ");
        System.out.println("========================================");
        System.out.println();

        try {
            var sessionFactory = HibernateUtil.getSessionFactory();

            if (sessionFactory != null) {
                System.out.println("✅ SessionFactory obtenue avec succès !");

                try (var session = sessionFactory.openSession()) {
                    System.out.println("✅ Session ouverte avec succès !");
                    System.out.println("💡 La connexion à la base de données est active !");
                }
            }

            System.out.println();
            System.out.println("========================================");
            System.out.println("        ✅ TEST RÉUSSI !               ");
            System.out.println("========================================");

        } catch (Exception e) {
            System.err.println("========================================");
            System.err.println("        ❌ TEST ÉCHOUÉ !                ");
            System.err.println("========================================");
            System.err.println();
            System.err.println("Erreur : " + e.getMessage());
            e.printStackTrace();
        } finally {
            HibernateUtil.shutdown();
        }
    }
}