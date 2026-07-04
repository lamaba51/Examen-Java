package sn.l2gl.lama.daara.view;

import sn.l2gl.lama.daara.controller.ClasseController;
import sn.l2gl.lama.daara.controller.MaitreController;
import sn.l2gl.lama.daara.controller.ProgressionController;
import sn.l2gl.lama.daara.controller.TalibeController;

import javax.swing.*;
import java.awt.*;


public class AppDaara extends JFrame {


    private JPanel panneauPrincipal;


    public AppDaara() {



        setTitle("Gestion de la Daara - Système d'école coranique");

        // Fermeture de l'application quand on clique sur la croix
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Taille de la fenêtre : 1000px de large, 700px de haut
        setSize(1000, 700);

        // Centre la fenêtre sur l'écran
        setLocationRelativeTo(null);

        // Layout principal : BorderLayout (Nord, Sud, Est, Ouest, Centre)
        setLayout(new BorderLayout());

        // ==========================================================
        // CRÉATION DE LA BARRE DE MENU
        // ==========================================================
        JMenuBar menuBar = new JMenuBar();

        // Menu "Affichage"
        JMenu menuAffichage = new JMenu("Affichage");

        // Élément "Maîtres" du menu
        JMenuItem itemMaitre = new JMenuItem("Maîtres");
        itemMaitre.addActionListener(e -> afficherMaitres());
        menuAffichage.add(itemMaitre);

        // Élément "Classes" du menu
        JMenuItem itemClasse = new JMenuItem("Classes");
        itemClasse.addActionListener(e -> afficherClasses());
        menuAffichage.add(itemClasse);

        // Élément "Talibés" du menu
        JMenuItem itemTalibe = new JMenuItem("Talibés");
        itemTalibe.addActionListener(e -> afficherTalibes());
        menuAffichage.add(itemTalibe);

        // Élément "Progressions" du menu
        JMenuItem itemProgression = new JMenuItem("Progressions");
        itemProgression.addActionListener(e -> afficherProgressions());
        menuAffichage.add(itemProgression);

        // Ajout du menu à la barre de menu
        menuBar.add(menuAffichage);

        // Ajout de la barre de menu à la fenêtre
        setJMenuBar(menuBar);


        panneauPrincipal = new JPanel();
        panneauPrincipal.setLayout(new BorderLayout());

        // Label de bienvenue
        JLabel labelAccueil = new JLabel(
                "Bienvenue dans le système de gestion de la Daara",
                SwingConstants.CENTER
        );
        labelAccueil.setFont(new Font("Arial", Font.BOLD, 24));
        labelAccueil.setForeground(new Color(0, 102, 204)); // Bleu

        // Ajout du label au centre du panneau
        panneauPrincipal.add(labelAccueil, BorderLayout.CENTER);

        // Ajout du panneau principal à la fenêtre
        add(panneauPrincipal, BorderLayout.CENTER);
    }




    private void afficherMaitres() {
        // 1. Créer la vue
        MaitreView vue = new MaitreView();

        // 2. Créer le contrôleur (il s'occupe de tout)
        new MaitreController(vue);

        // 3. Remplacer le panneau central par la vue
        remplacerPanneau(vue);
    }

    /**
     * Affiche la vue de gestion des classes.
     */
    private void afficherClasses() {
        ClasseView vue = new ClasseView();
        new ClasseController(vue);
        remplacerPanneau(vue);
    }

    /**
     * Affiche la vue de gestion des talibés.
     */
    private void afficherTalibes() {
        TalibeView vue = new TalibeView();
        new TalibeController(vue);
        remplacerPanneau(vue);
    }

    /**
     * Affiche la vue de gestion des progressions.
     */
    private void afficherProgressions() {
        ProgressionView vue = new ProgressionView();
        new ProgressionController(vue);
        remplacerPanneau(vue);
    }




    private void remplacerPanneau(JPanel nouveauPanneau) {
        // 1. Supprimer tous les composants du panneau principal
        panneauPrincipal.removeAll();

        // 2. Ajouter le nouveau panneau au centre
        panneauPrincipal.add(nouveauPanneau, BorderLayout.CENTER);

        // 3. Recalculer la disposition des composants
        panneauPrincipal.revalidate();

        // 4. Redessiner le panneau
        panneauPrincipal.repaint();
    }


    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            // Créer et afficher la fenêtre principale
            new AppDaara().setVisible(true);
        });
    }
}