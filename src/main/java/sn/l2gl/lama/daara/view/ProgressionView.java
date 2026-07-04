package sn.l2gl.lama.daara.view;

import lombok.Getter;
import sn.l2gl.lama.daara.model.models.Progression;
import sn.l2gl.lama.daara.model.models.Talibe;
import sn.l2gl.lama.daara.model.dao.TalibeDao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Getter
public class ProgressionView extends JPanel {

    // Composants de saisie
    private JComboBox<Talibe> cmbTalibe;
    private JTextField txtSourate;
    private JTextField txtNombreVersets;
    private JTextField txtDateEvaluation;
    private JTextField txtAppreciation;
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

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public ProgressionView() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Charger les talibés pour la combo box
        TalibeDao talibeDao = new TalibeDao();
        List<Talibe> talibes = talibeDao.listerTous();

        // ==========================================================
        // PANEL DE SAISIE
        // ==========================================================
        JPanel panelFormulaire = new JPanel(new GridBagLayout());
        panelFormulaire.setBorder(BorderFactory.createTitledBorder("Saisie des informations"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Ligne 1 : Talibé
        gbc.gridx = 0; gbc.gridy = 0;
        panelFormulaire.add(new JLabel("Talibé :"), gbc);
        gbc.gridx = 1;
        cmbTalibe = new JComboBox<>();
        for (Talibe t : talibes) {
            cmbTalibe.addItem(t);
        }
        cmbTalibe.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                if (value instanceof Talibe) {
                    Talibe t = (Talibe) value;
                    value = t.getMatricule() + " - " + t.getPrenom() + " " + t.getNom();
                }
                return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            }
        });
        panelFormulaire.add(cmbTalibe, gbc);

        // Ligne 2 : Sourate
        gbc.gridx = 0; gbc.gridy = 1;
        panelFormulaire.add(new JLabel("Sourate :"), gbc);
        gbc.gridx = 1;
        txtSourate = new JTextField(15);
        panelFormulaire.add(txtSourate, gbc);

        // Ligne 3 : Nombre de versets
        gbc.gridx = 0; gbc.gridy = 2;
        panelFormulaire.add(new JLabel("Nb versets :"), gbc);
        gbc.gridx = 1;
        txtNombreVersets = new JTextField(15);
        panelFormulaire.add(txtNombreVersets, gbc);

        // Ligne 4 : Date d'évaluation
        gbc.gridx = 0; gbc.gridy = 3;
        panelFormulaire.add(new JLabel("Date (yyyy-MM-dd) :"), gbc);
        gbc.gridx = 1;
        txtDateEvaluation = new JTextField(15);
        txtDateEvaluation.setText(LocalDate.now().format(FORMAT_DATE));
        panelFormulaire.add(txtDateEvaluation, gbc);

        // Ligne 5 : Appréciation
        gbc.gridx = 0; gbc.gridy = 4;
        panelFormulaire.add(new JLabel("Appréciation :"), gbc);
        gbc.gridx = 1;
        txtAppreciation = new JTextField(15);
        panelFormulaire.add(txtAppreciation, gbc);

        // Ligne 6 : Boutons
        gbc.gridx = 0; gbc.gridy = 5;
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
        panelRecherche.add(new JLabel("Rechercher par matricule talibé :"));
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

        String[] colonnes = {"ID", "Talibé", "Sourate", "Nb versets", "Date", "Appréciation"};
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

    public void afficher(List<Progression> liste) {
        modeleTable.setRowCount(0);
        for (Progression p : liste) {
            String nomTalibe = p.getTalibe() != null ?
                    p.getTalibe().getPrenom() + " " + p.getTalibe().getNom() : "";
            String dateStr = p.getDateEvaluation() != null ?
                    p.getDateEvaluation().format(FORMAT_DATE) : "";
            modeleTable.addRow(new Object[]{
                    p.getId(),
                    nomTalibe,
                    p.getSourate(),
                    p.getNombreVersets(),
                    dateStr,
                    p.getAppreciation()
            });
        }
    }

    public void reinitialiser() {
        txtSourate.setText("");
        txtNombreVersets.setText("");
        txtDateEvaluation.setText(LocalDate.now().format(FORMAT_DATE));
        txtAppreciation.setText("");
        txtRecherche.setText("");
        if (cmbTalibe.getItemCount() > 0) {
            cmbTalibe.setSelectedIndex(0);
        }
        txtSourate.requestFocus();
    }
}