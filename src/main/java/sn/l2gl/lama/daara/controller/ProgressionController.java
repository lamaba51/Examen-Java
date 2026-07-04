package sn.l2gl.lama.daara.controller;

import sn.l2gl.lama.daara.model.dao.ProgressionDao;
import sn.l2gl.lama.daara.model.models.Progression;
import sn.l2gl.lama.daara.model.models.Talibe;
import sn.l2gl.lama.daara.view.ProgressionView;

import javax.swing.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ProgressionController {

    private final ProgressionDao dao = new ProgressionDao();
    private final ProgressionView vue;
    private Progression enCours;
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public ProgressionController(ProgressionView vue) {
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
            Talibe talibe = (Talibe) vue.getCmbTalibe().getSelectedItem();
            String sourate = vue.getTxtSourate().getText().trim();
            String nbStr = vue.getTxtNombreVersets().getText().trim();
            String dateStr = vue.getTxtDateEvaluation().getText().trim();
            String appreciation = vue.getTxtAppreciation().getText().trim();

            if (talibe == null || sourate.isEmpty() || nbStr.isEmpty() || dateStr.isEmpty()) {
                JOptionPane.showMessageDialog(vue,
                        "Talibé, sourate, nb versets et date sont obligatoires.",
                        "Erreur", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int nbVersets = Integer.parseInt(nbStr);
            if (nbVersets < 0) {
                JOptionPane.showMessageDialog(vue,
                        "Le nombre de versets ne peut pas être négatif.",
                        "Erreur", JOptionPane.WARNING_MESSAGE);
                return;
            }

            LocalDate dateEvaluation = LocalDate.parse(dateStr, FORMAT_DATE);

            if (enCours == null) {
                Progression p = new Progression(null, talibe, sourate, nbVersets,
                        dateEvaluation, appreciation);
                dao.inserer(p);
                JOptionPane.showMessageDialog(vue, "Progression ajoutée !");
            } else {
                enCours.setTalibe(talibe);
                enCours.setSourate(sourate);
                enCours.setNombreVersets(nbVersets);
                enCours.setDateEvaluation(dateEvaluation);
                enCours.setAppreciation(appreciation);
                dao.modifier(enCours);
                JOptionPane.showMessageDialog(vue, "Progression modifiée !");
                enCours = null;
                vue.getBtnEnregistrer().setText("Enregistrer");
            }

            rafraichir();
            vue.reinitialiser();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(vue,
                    "Le nombre de versets doit être un nombre valide.",
                    "Erreur", JOptionPane.WARNING_MESSAGE);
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
                    "Sélectionnez une progression.",
                    "Avertissement", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Long id = (Long) vue.getTable().getValueAt(ligne, 0);
        int confirmation = JOptionPane.showConfirmDialog(vue,
                "Supprimer cette progression ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);

        if (confirmation == JOptionPane.YES_OPTION) {
            try {
                dao.supprimer(id);
                JOptionPane.showMessageDialog(vue, "Progression supprimée !");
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
            List<Progression> resultats = dao.listerParTalibe(texte);
            vue.afficher(resultats);
        }
    }

    private void chargerFormulaire() {
        int ligne = vue.getTable().getSelectedRow();
        if (ligne == -1) return;

        Long id = (Long) vue.getTable().getValueAt(ligne, 0);
        dao.trouver(id).ifPresent(progression -> {
            enCours = progression;
            vue.getCmbTalibe().setSelectedItem(progression.getTalibe());
            vue.getTxtSourate().setText(progression.getSourate());
            vue.getTxtNombreVersets().setText(String.valueOf(progression.getNombreVersets()));
            if (progression.getDateEvaluation() != null) {
                vue.getTxtDateEvaluation().setText(progression.getDateEvaluation().format(FORMAT_DATE));
            }
            vue.getTxtAppreciation().setText(progression.getAppreciation());
            vue.getBtnEnregistrer().setText("Modifier");
        });
    }

    private void exporter() {
        JFileChooser choix = new JFileChooser();
        choix.setDialogTitle("Exporter les progressions");
        if (choix.showSaveDialog(vue) == JFileChooser.APPROVE_OPTION) {
            JOptionPane.showMessageDialog(vue, "Export CSV (à implémenter)");
        }
    }

    private void rafraichir() {
        List<Progression> liste = dao.listerTous();
        vue.afficher(liste);
    }
}