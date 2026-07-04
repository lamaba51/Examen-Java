package sn.l2gl.lama.daara.controller;

import sn.l2gl.lama.daara.model.dao.TalibeDao;
import sn.l2gl.lama.daara.model.models.Talibe;
import sn.l2gl.lama.daara.model.models.Classe;
import sn.l2gl.lama.daara.view.TalibeView;

import javax.swing.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TalibeController {

    private final TalibeDao dao = new TalibeDao();
    private final TalibeView vue;
    private Talibe enCours;
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public TalibeController(TalibeView vue) {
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
            String prenom = vue.getTxtPrenom().getText().trim();
            String nom = vue.getTxtNom().getText().trim();
            String dateStr = vue.getTxtDateNaissance().getText().trim();
            String nomTuteur = vue.getTxtNomTuteur().getText().trim();
            String telTuteur = vue.getTxtTelephoneTuteur().getText().trim();
            Classe classe = (Classe) vue.getCmbClasse().getSelectedItem();

            if (matricule.isEmpty() || prenom.isEmpty() || nom.isEmpty() || classe == null) {
                JOptionPane.showMessageDialog(vue,
                        "Matricule, prénom, nom et classe sont obligatoires.",
                        "Erreur", JOptionPane.WARNING_MESSAGE);
                return;
            }

            LocalDate dateNaissance = null;
            if (!dateStr.isEmpty()) {
                dateNaissance = LocalDate.parse(dateStr, FORMAT_DATE);
            }

            if (enCours == null) {
                Talibe t = new Talibe(matricule, prenom, nom, dateNaissance,
                        nomTuteur, telTuteur, classe);
                dao.inserer(t);
                JOptionPane.showMessageDialog(vue, "Talibé ajouté !");
            } else {
                enCours.setPrenom(prenom);
                enCours.setNom(nom);
                enCours.setDateNaissance(dateNaissance);
                enCours.setNomTuteur(nomTuteur);
                enCours.setTelephoneTuteur(telTuteur);
                enCours.setClasse(classe);
                dao.modifier(enCours);
                JOptionPane.showMessageDialog(vue, "Talibé modifié !");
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
                    "Sélectionnez un talibé.",
                    "Avertissement", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String matricule = (String) vue.getTable().getValueAt(ligne, 0);
        int confirmation = JOptionPane.showConfirmDialog(vue,
                "Supprimer le talibé " + matricule + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);

        if (confirmation == JOptionPane.YES_OPTION) {
            try {
                dao.supprimer(matricule);
                JOptionPane.showMessageDialog(vue, "Talibé supprimé !");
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
            List<Talibe> resultats = dao.rechercherParNom(texte);
            vue.afficher(resultats);
        }
    }

    private void chargerFormulaire() {
        int ligne = vue.getTable().getSelectedRow();
        if (ligne == -1) return;

        String matricule = (String) vue.getTable().getValueAt(ligne, 0);
        dao.trouver(matricule).ifPresent(talibe -> {
            enCours = talibe;
            vue.getTxtMatricule().setText(talibe.getMatricule());
            vue.getTxtMatricule().setEditable(false);
            vue.getTxtPrenom().setText(talibe.getPrenom());
            vue.getTxtNom().setText(talibe.getNom());
            if (talibe.getDateNaissance() != null) {
                vue.getTxtDateNaissance().setText(talibe.getDateNaissance().format(FORMAT_DATE));
            }
            vue.getTxtNomTuteur().setText(talibe.getNomTuteur());
            vue.getTxtTelephoneTuteur().setText(talibe.getTelephoneTuteur());
            vue.getCmbClasse().setSelectedItem(talibe.getClasse());
            vue.getBtnEnregistrer().setText("Modifier");
        });
    }

    private void exporter() {
        JFileChooser choix = new JFileChooser();
        choix.setDialogTitle("Exporter les talibés");
        if (choix.showSaveDialog(vue) == JFileChooser.APPROVE_OPTION) {
            JOptionPane.showMessageDialog(vue, "Export CSV (à implémenter)");
        }
    }

    private void rafraichir() {
        List<Talibe> liste = dao.listerTous();
        vue.afficher(liste);
    }
}