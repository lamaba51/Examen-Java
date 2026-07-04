package sn.l2gl.lama.daara.controller;

import sn.l2gl.lama.daara.model.dao.MaitreDao;
import sn.l2gl.lama.daara.model.models.Maitre;
import sn.l2gl.lama.daara.view.MaitreView;

import javax.swing.*;
import java.util.List;

public class MaitreController {

    private final MaitreDao dao = new MaitreDao();
    private final MaitreView vue;
    private Maitre enCours;

    public MaitreController(MaitreView vue) {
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
            String matricule = vue.getTxtMatricule().getText().trim();
            String nomComplet = vue.getTxtNomComplet().getText().trim();
            String telephone = vue.getTxtTelephone().getText().trim();

            if (matricule.isEmpty() || nomComplet.isEmpty()) {
                JOptionPane.showMessageDialog(vue,
                        "Matricule et nom complets sont obligatoires.",
                        "Erreur", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (enCours == null) {
                Maitre m = new Maitre(matricule, nomComplet, telephone);
                dao.inserer(m);
                JOptionPane.showMessageDialog(vue, "Maître ajouté avec succès !");
            } else {
                enCours.setNomComplet(nomComplet);
                enCours.setTelephone(telephone);
                dao.modifier(enCours);
                JOptionPane.showMessageDialog(vue, "Maître modifié avec succès !");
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
                    "Veuillez sélectionner un maître.",
                    "Avertissement", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String matricule = (String) vue.getTable().getValueAt(ligne, 0);
        int confirmation = JOptionPane.showConfirmDialog(vue,
                "Supprimer le maître " + matricule + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);

        if (confirmation == JOptionPane.YES_OPTION) {
            try {
                dao.supprimer(matricule);
                JOptionPane.showMessageDialog(vue, "Maître supprimé !");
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
            List<Maitre> resultats = dao.rechercherParNom(texte);
            vue.afficher(resultats);
        }
    }

    private void chargerFormulaire() {
        int ligne = vue.getTable().getSelectedRow();
        if (ligne == -1) return;

        String matricule = (String) vue.getTable().getValueAt(ligne, 0);
        dao.trouver(matricule).ifPresent(maitre -> {
            enCours = maitre;
            vue.getTxtMatricule().setText(maitre.getMatricule());
            vue.getTxtMatricule().setEditable(false);
            vue.getTxtNomComplet().setText(maitre.getNomComplet());
            vue.getTxtTelephone().setText(maitre.getTelephone());
            vue.getBtnEnregistrer().setText("Modifier");
        });
    }

    private void exporter() {
        JFileChooser choix = new JFileChooser();
        choix.setDialogTitle("Exporter les maîtres");
        if (choix.showSaveDialog(vue) == JFileChooser.APPROVE_OPTION) {
            JOptionPane.showMessageDialog(vue, "Export CSV (à implémenter)");
        }
    }

    private void rafraichir() {
        List<Maitre> liste = dao.listerTous();
        vue.afficher(liste);
    }
}