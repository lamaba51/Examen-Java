package sn.l2gl.lama.daara.controller;

import sn.l2gl.lama.daara.model.dao.ClasseDao;
import sn.l2gl.lama.daara.model.models.Classe;
import sn.l2gl.lama.daara.model.models.Maitre;
import sn.l2gl.lama.daara.model.models.Niveau;
import sn.l2gl.lama.daara.view.ClasseView;

import javax.swing.*;
import java.util.List;

public class ClasseController {

    private final ClasseDao dao = new ClasseDao();
    private final ClasseView vue;
    private Classe enCours;

    public ClasseController(ClasseView vue) {
        this.vue = vue;
        this.enCours = null;

        vue.getBtnEnregistrer().addActionListener(e -> enregistrer());
        vue.getBtnSupprimer().addActionListener(e -> supprimer());
        vue.getBtnChercher().addActionListener(e -> rechercher());
        vue.getBtnToutAfficher().addActionListener(e -> rafraichir());
        vue.getBtnExporter().addActionListener(e -> exporter());

        vue.getTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                chargerFormulaire();
            }
        });

        rafraichir();
        vue.reinitialiser();
    }

    private void enregistrer() {
        try {
            String code = vue.getTxtCode().getText().trim();
            String libelle = vue.getTxtLibelle().getText().trim();
            Niveau niveau = (Niveau) vue.getCmbNiveau().getSelectedItem();
            Maitre maitre = (Maitre) vue.getCmbMaitre().getSelectedItem();

            if (code.isEmpty() || libelle.isEmpty() || maitre == null) {
                JOptionPane.showMessageDialog(vue,
                        "Code, libellé et maître sont obligatoires.",
                        "Erreur", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (enCours == null) {
                Classe c = new Classe(code, libelle, niveau, maitre);
                dao.inserer(c);
                JOptionPane.showMessageDialog(vue, "Classe ajoutée !");
            } else {
                enCours.setLibelle(libelle);
                enCours.setNiveau(niveau);
                enCours.setMaitre(maitre);
                dao.modifier(enCours);
                JOptionPane.showMessageDialog(vue, "Classe modifiée !");
                enCours = null;
                vue.getBtnEnregistrer().setText("Enregistrer");
            }

            rafraichir();
            vue.reinitialiser();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(vue,
                    "Erreur : " + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void supprimer() {
        int ligne = vue.getTable().getSelectedRow();
        if (ligne == -1) {
            JOptionPane.showMessageDialog(vue,
                    "Sélectionnez une classe.",
                    "Avertissement", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String code = (String) vue.getTable().getValueAt(ligne, 0);
        int confirmation = JOptionPane.showConfirmDialog(vue,
                "Supprimer la classe " + code + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);

        if (confirmation == JOptionPane.YES_OPTION) {
            try {
                dao.supprimer(code);
                JOptionPane.showMessageDialog(vue, "Classe supprimée !");
                rafraichir();
                vue.reinitialiser();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(vue,
                        "Erreur : " + e.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void rechercher() {
        String texte = vue.getTxtRecherche().getText().trim();
        if (texte.isEmpty()) {
            rafraichir();
        } else {
            List<Classe> resultats = dao.rechercherParLibelle(texte);
            vue.afficher(resultats);
        }
    }

    private void chargerFormulaire() {
        int ligne = vue.getTable().getSelectedRow();
        if (ligne == -1) return;

        String code = (String) vue.getTable().getValueAt(ligne, 0);
        dao.trouver(code).ifPresent(classe -> {
            enCours = classe;
            vue.getTxtCode().setText(classe.getCode());
            vue.getTxtCode().setEditable(false);
            vue.getTxtLibelle().setText(classe.getLibelle());
            vue.getCmbNiveau().setSelectedItem(classe.getNiveau());
            vue.getCmbMaitre().setSelectedItem(classe.getMaitre());
            vue.getBtnEnregistrer().setText("Modifier");
        });
    }

    private void exporter() {
        JFileChooser choix = new JFileChooser();
        choix.setDialogTitle("Exporter les classes");
        if (choix.showSaveDialog(vue) == JFileChooser.APPROVE_OPTION) {
            JOptionPane.showMessageDialog(vue, "Export CSV (à implémenter)");
        }
    }

    private void rafraichir() {
        List<Classe> liste = dao.listerTous();
        vue.afficher(liste);
    }
}