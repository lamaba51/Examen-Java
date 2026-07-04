package sn.l2gl.lama.daara.view;

import lombok.Getter;
import sn.l2gl.lama.daara.model.models.Talibe;
import sn.l2gl.lama.daara.model.models.Classe;
import sn.l2gl.lama.daara.model.dao.ClasseDao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Getter
public class TalibeView extends JPanel {

    // Composants de saisie
    private JTextField txtMatricule;
    private JTextField txtPrenom;
    private JTextField txtNom;
    private JTextField txtDateNaissance;
    private JTextField txtNomTuteur;
    private JTextField txtTelephoneTuteur;
    private JComboBox<Classe> cmbClasse;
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

    public TalibeView() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Charger les classes pour la combo box
        ClasseDao classeDao = new ClasseDao();
        List<Classe> classes = classeDao.listerTous();

        // ==========================================================
        // PANEL DE SAISIE
        // ==========================================================
        JPanel panelFormulaire = new JPanel(new GridBagLayout());
        panelFormulaire.setBorder(BorderFactory.createTitledBorder("Saisie des informations"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Ligne 1 : Matricule
        gbc.gridx = 0; gbc.gridy = 0;
        panelFormulaire.add(new JLabel("Matricule :"), gbc);
        gbc.gridx = 1;
        txtMatricule = new JTextField(15);
        panelFormulaire.add(txtMatricule, gbc);

        // Ligne 2 : Prénom
        gbc.gridx = 0; gbc.gridy = 1;
        panelFormulaire.add(new JLabel("Prénom :"), gbc);
        gbc.gridx = 1;
        txtPrenom = new JTextField(15);
        panelFormulaire.add(txtPrenom, gbc);

        // Ligne 3 : Nom
        gbc.gridx = 0; gbc.gridy = 2;
        panelFormulaire.add(new JLabel("Nom :"), gbc);
        gbc.gridx = 1;
        txtNom = new JTextField(15);
        panelFormulaire.add(txtNom, gbc);

        // Ligne 4 : Date de naissance
        gbc.gridx = 0; gbc.gridy = 3;
        panelFormulaire.add(new JLabel("Date naissance (yyyy-MM-dd) :"), gbc);
        gbc.gridx = 1;
        txtDateNaissance = new JTextField(15);
        panelFormulaire.add(txtDateNaissance, gbc);

        // Ligne 5 : Nom du tuteur
        gbc.gridx = 0; gbc.gridy = 4;
        panelFormulaire.add(new JLabel("Nom du tuteur :"), gbc);
        gbc.gridx = 1;
        txtNomTuteur = new JTextField(15);
        panelFormulaire.add(txtNomTuteur, gbc);

        // Ligne 6 : Téléphone du tuteur
        gbc.gridx = 0; gbc.gridy = 5;
        panelFormulaire.add(new JLabel("Tél. tuteur :"), gbc);
        gbc.gridx = 1;
        txtTelephoneTuteur = new JTextField(15);
        panelFormulaire.add(txtTelephoneTuteur, gbc);

        // Ligne 7 : Classe
        gbc.gridx = 0; gbc.gridy = 6;
        panelFormulaire.add(new JLabel("Classe :"), gbc);
        gbc.gridx = 1;
        cmbClasse = new JComboBox<>();
        for (Classe c : classes) {
            cmbClasse.addItem(c);
        }
        cmbClasse.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                if (value instanceof Classe) {
                    Classe c = (Classe) value;
                    value = c.getCode() + " - " + c.getLibelle();
                }
                return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            }
        });
        panelFormulaire.add(cmbClasse, gbc);

        // Ligne 8 : Boutons
        gbc.gridx = 0; gbc.gridy = 7;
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

        String[] colonnes = {"Matricule", "Prénom", "Nom", "Date naiss.", "Classe"};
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

    public void afficher(List<Talibe> liste) {
        modeleTable.setRowCount(0);
        for (Talibe t : liste) {
            String dateStr = t.getDateNaissance() != null ?
                    t.getDateNaissance().format(FORMAT_DATE) : "";
            String classeStr = t.getClasse() != null ?
                    t.getClasse().getLibelle() : "";
            modeleTable.addRow(new Object[]{
                    t.getMatricule(),
                    t.getPrenom(),
                    t.getNom(),
                    dateStr,
                    classeStr
            });
        }
    }

    public void reinitialiser() {
        txtMatricule.setText("");
        txtPrenom.setText("");
        txtNom.setText("");
        txtDateNaissance.setText("");
        txtNomTuteur.setText("");
        txtTelephoneTuteur.setText("");
        txtRecherche.setText("");
        if (cmbClasse.getItemCount() > 0) {
            cmbClasse.setSelectedIndex(0);
        }
        txtMatricule.requestFocus();
    }
}