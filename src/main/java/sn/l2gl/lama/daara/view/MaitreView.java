package sn.l2gl.lama.daara.view;

import lombok.Getter;
import sn.l2gl.lama.daara.model.models.Maitre;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

@Getter
public class MaitreView extends JPanel {

    // Composants de saisie
    private JTextField txtMatricule;
    private JTextField txtNomComplet;
    private JTextField txtTelephone;
    private JTextField txtRecherche;

    // Boutons
    private JButton btnEnregistrer;
    private JButton btnSupprimer;
    private JButton btnChercher;
    private JButton btnExporter;
    private JButton btnToutAfficher;

    // Table
    private JTable table;
    private DefaultTableModel modeleTable;

    public MaitreView() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ==========================================================
        // PANEL DE SAISIE (Formulaire)
        // ==========================================================
        JPanel panelFormulaire = new JPanel(new GridBagLayout());
        panelFormulaire.setBorder(BorderFactory.createTitledBorder("Saisie des informations"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Ligne 1 : Matricule
        gbc.gridx = 0;
        gbc.gridy = 0;
        panelFormulaire.add(new JLabel("Matricule :"), gbc);
        gbc.gridx = 1;
        txtMatricule = new JTextField(15);
        panelFormulaire.add(txtMatricule, gbc);

        // Ligne 2 : Nom complet
        gbc.gridx = 0;
        gbc.gridy = 1;
        panelFormulaire.add(new JLabel("Nom complet :"), gbc);
        gbc.gridx = 1;
        txtNomComplet = new JTextField(15);
        panelFormulaire.add(txtNomComplet, gbc);

        // Ligne 3 : Téléphone
        gbc.gridx = 0;
        gbc.gridy = 2;
        panelFormulaire.add(new JLabel("Téléphone :"), gbc);
        gbc.gridx = 1;
        txtTelephone = new JTextField(15);
        panelFormulaire.add(txtTelephone, gbc);

        // Ligne 4 : Boutons
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;

        JPanel panelBoutonsFormulaire = new JPanel(new FlowLayout());
        btnEnregistrer = new JButton("Enregistrer");
        btnSupprimer = new JButton("Supprimer");
        panelBoutonsFormulaire.add(btnEnregistrer);
        panelBoutonsFormulaire.add(btnSupprimer);
        panelFormulaire.add(panelBoutonsFormulaire, gbc);

        // ==========================================================
        // PANEL DE RECHERCHE
        // ==========================================================
        JPanel panelRecherche = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelRecherche.setBorder(BorderFactory.createTitledBorder("Recherche"));
        panelRecherche.add(new JLabel("Rechercher par nom :"));
        txtRecherche = new JTextField(20);
        panelRecherche.add(txtRecherche);
        btnChercher = new JButton("Chercher");
        btnToutAfficher = new JButton("Tout afficher");
        panelRecherche.add(btnChercher);
        panelRecherche.add(btnToutAfficher);

        // ==========================================================
        // PANEL DE TABLE + EXPORT
        // ==========================================================
        JPanel panelTable = new JPanel(new BorderLayout());

        // Création de la table
        String[] colonnes = {"Matricule", "Nom complet", "Téléphone"};
        modeleTable = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Table en lecture seule
            }
        };
        table = new JTable(modeleTable);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(table);
        panelTable.add(scrollPane, BorderLayout.CENTER);

        // Bouton Exporter
        JPanel panelExport = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnExporter = new JButton("Exporter CSV");
        panelExport.add(btnExporter);
        panelTable.add(panelExport, BorderLayout.SOUTH);

        // ==========================================================
        // ASSEMBLAGE FINAL
        // ==========================================================
        JPanel panelNord = new JPanel(new BorderLayout());
        panelNord.add(panelFormulaire, BorderLayout.CENTER);
        panelNord.add(panelRecherche, BorderLayout.SOUTH);

        add(panelNord, BorderLayout.NORTH);
        add(panelTable, BorderLayout.CENTER);
    }

    // ==========================================================
    // MÉTHODES DE LA VUE
    // ==========================================================

    public void afficher(List<Maitre> liste) {
        modeleTable.setRowCount(0); // Vider la table
        for (Maitre m : liste) {
            modeleTable.addRow(new Object[]{
                    m.getMatricule(),
                    m.getNomComplet(),
                    m.getTelephone()
            });
        }
    }

    public void reinitialiser() {
        txtMatricule.setText("");
        txtNomComplet.setText("");
        txtTelephone.setText("");
        txtRecherche.setText("");
        txtMatricule.requestFocus();
    }
}