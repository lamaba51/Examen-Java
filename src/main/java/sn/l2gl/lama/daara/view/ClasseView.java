package sn.l2gl.lama.daara.view;

import lombok.Getter;
import sn.l2gl.lama.daara.model.models.Classe;
import sn.l2gl.lama.daara.model.models.Maitre;
import sn.l2gl.lama.daara.model.models.Niveau;
import sn.l2gl.lama.daara.model.dao.MaitreDao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

@Getter
public class ClasseView extends JPanel {

    // Composants de saisie
    private JTextField txtCode;
    private JTextField txtLibelle;
    private JComboBox<Niveau> cmbNiveau;
    private JComboBox<Maitre> cmbMaitre;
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

    public ClasseView() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Charger les maîtres pour la combo box
        MaitreDao maitreDao = new MaitreDao();
        List<Maitre> maitres = maitreDao.listerTous();

        // ==========================================================
        // PANEL DE SAISIE
        // ==========================================================
        JPanel panelFormulaire = new JPanel(new GridBagLayout());
        panelFormulaire.setBorder(BorderFactory.createTitledBorder("Saisie des informations"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Ligne 1 : Code
        gbc.gridx = 0; gbc.gridy = 0;
        panelFormulaire.add(new JLabel("Code :"), gbc);
        gbc.gridx = 1;
        txtCode = new JTextField(15);
        panelFormulaire.add(txtCode, gbc);

        // Ligne 2 : Libellé
        gbc.gridx = 0; gbc.gridy = 1;
        panelFormulaire.add(new JLabel("Libellé :"), gbc);
        gbc.gridx = 1;
        txtLibelle = new JTextField(15);
        panelFormulaire.add(txtLibelle, gbc);

        // Ligne 3 : Niveau
        gbc.gridx = 0; gbc.gridy = 2;
        panelFormulaire.add(new JLabel("Niveau :"), gbc);
        gbc.gridx = 1;
        cmbNiveau = new JComboBox<>(Niveau.values());
        panelFormulaire.add(cmbNiveau, gbc);

        // Ligne 4 : Maître
        gbc.gridx = 0; gbc.gridy = 3;
        panelFormulaire.add(new JLabel("Maître :"), gbc);
        gbc.gridx = 1;
        cmbMaitre = new JComboBox<>();
        for (Maitre m : maitres) {
            cmbMaitre.addItem(m);
        }
        // Affichage personnalisé dans la combo
        cmbMaitre.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                if (value instanceof Maitre) {
                    Maitre m = (Maitre) value;
                    value = m.getMatricule() + " - " + m.getNomComplet();
                }
                return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            }
        });
        panelFormulaire.add(cmbMaitre, gbc);

        // Ligne 5 : Boutons
        gbc.gridx = 0; gbc.gridy = 4;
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
        panelRecherche.add(new JLabel("Rechercher par libellé :"));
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

        String[] colonnes = {"Code", "Libellé", "Niveau", "Maître"};
        modeleTable = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(modeleTable);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(table);
        panelTable.add(scrollPane, BorderLayout.CENTER);

        JPanel panelExport = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnExporter = new JButton("Exporter CSV");
        panelExport.add(btnExporter);
        panelTable.add(panelExport, BorderLayout.SOUTH);

        // ==========================================================
        // ASSEMBLAGE
        // ==========================================================
        JPanel panelNord = new JPanel(new BorderLayout());
        panelNord.add(panelFormulaire, BorderLayout.CENTER);
        panelNord.add(panelRecherche, BorderLayout.SOUTH);

        add(panelNord, BorderLayout.NORTH);
        add(panelTable, BorderLayout.CENTER);
    }

    public void afficher(List<Classe> liste) {
        modeleTable.setRowCount(0);
        for (Classe c : liste) {
            String nomMaitre = c.getMaitre() != null ?
                    c.getMaitre().getNomComplet() : "Aucun";
            modeleTable.addRow(new Object[]{
                    c.getCode(),
                    c.getLibelle(),
                    c.getNiveau(),
                    nomMaitre
            });
        }
    }

    public void reinitialiser() {
        txtCode.setText("");
        txtLibelle.setText("");
        txtRecherche.setText("");
        cmbNiveau.setSelectedIndex(0);
        if (cmbMaitre.getItemCount() > 0) {
            cmbMaitre.setSelectedIndex(0);
        }
        txtCode.requestFocus();
    }
}