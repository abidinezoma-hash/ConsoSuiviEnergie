import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

// Classe principale de l'application
public class SuiviConsoEnergie extends JFrame {
    private GestionAppareils gestionAppareils;
    private GestionConsommation gestionConsommation;
    private Utilisateur utilisateur;

    // Composants de l'interface
    private JTabbedPane onglets;
    private JTable tableAppareils;
    private JTable tableConso;
    private DefaultTableModel modeleAppareils;
    private DefaultTableModel modeleConso;
    private JTextField champNom, champPuissance, champType, champTemps;
    private JTextField champDate, champConso, champTypeAppareilConso;
    private JTextArea zoneRecommandations;

    public SuiviConsoEnergie() {
        super("Suivi de Consommation Énergétique");
        initialiserApplication();
        creerInterface();
    }

    private void initialiserApplication() {
        utilisateur = new Utilisateur("Dupont", "12 Rue de l'Économie, 75000 Paris");
        gestionAppareils = new GestionAppareils();
        gestionConsommation = new GestionConsommation();

        // Ajout de quelques appareils et données de démonstration
        try {
            gestionAppareils.ajouterAppareil(new AppareilElectromenager("Réfrigérateur", 150, "Froid", 24));
            gestionAppareils.ajouterAppareil(new AppareilElectromenager("Lave-linge", 2000, "Lave-linge", 2));
            gestionAppareils.ajouterAppareil(new AppareilElectromenager("Télévision", 100, "Audio-visuel", 4));

            LocalDate aujourdhui = LocalDate.now();
            gestionConsommation.ajouterReleve(new ReleveConsommation(aujourdhui, "Froid", 3.6));
            gestionConsommation.ajouterReleve(new ReleveConsommation(aujourdhui.minusDays(1), "Froid", 3.6));
            gestionConsommation.ajouterReleve(new ReleveConsommation(aujourdhui, "Lave-linge", 4.0));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur d'initialisation: " + e.getMessage());
        }
    }

    private void creerInterface() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        onglets = new JTabbedPane();

        // Onglet Appareils
        onglets.addTab("Appareils", creerOngletAppareils());

        // Onglet Consommation
        onglets.addTab("Consommation", creerOngletConsommation());

        // Onglet Analyse
        onglets.addTab("Analyse", creerOngletAnalyse());

        add(onglets);
        mettreAJourTables();
    }

    private JPanel creerOngletAppareils() {
        JPanel panel = new JPanel(new BorderLayout());

        // Tableau des appareils
        String[] colonnes = { "Nom", "Puissance (W)", "Type", "Temps d'utilisation (h)" };
        modeleAppareils = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableAppareils = new JTable(modeleAppareils);
        JScrollPane scrollPane = new JScrollPane(tableAppareils);

        // Panel de formulaire pour ajouter un appareil
        JPanel formulairePanel = new JPanel(new GridLayout(5, 2, 5, 5));
        formulairePanel.setBorder(BorderFactory.createTitledBorder("Ajouter un nouvel appareil"));

        formulairePanel.add(new JLabel("Nom:"));
        champNom = new JTextField();
        formulairePanel.add(champNom);

        formulairePanel.add(new JLabel("Puissance (W):"));
        champPuissance = new JTextField();
        formulairePanel.add(champPuissance);

        formulairePanel.add(new JLabel("Type:"));
        champType = new JTextField();
        formulairePanel.add(champType);

        formulairePanel.add(new JLabel("Temps utilisation (h/j):"));
        champTemps = new JTextField();
        formulairePanel.add(champTemps);

        JButton btnAjouter = new JButton("Ajouter");
        btnAjouter.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ajouterAppareil();
            }
        });
        formulairePanel.add(btnAjouter);

        // Panel avec boutons de contrôle
        JPanel controlePanel = new JPanel(new FlowLayout());
        JButton btnSupprimer = new JButton("Supprimer");
        btnSupprimer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                supprimerAppareil();
            }
        });
        controlePanel.add(btnSupprimer);

        // Assemblage du panel principal
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(formulairePanel, BorderLayout.NORTH);
        panel.add(controlePanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel creerOngletConsommation() {
        JPanel panel = new JPanel(new BorderLayout());

        // Tableau de consommation
        String[] colonnes = { "Date", "Type d'appareil", "Consommation (kWh)" };
        modeleConso = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableConso = new JTable(modeleConso);
        JScrollPane scrollPane = new JScrollPane(tableConso);

        // Panel de formulaire pour ajouter un relevé
        JPanel formulairePanel = new JPanel(new GridLayout(4, 2, 5, 5));
        formulairePanel.setBorder(BorderFactory.createTitledBorder("Ajouter un relevé de consommation"));

        formulairePanel.add(new JLabel("Date (jj/mm/aaaa):"));
        champDate = new JTextField();
        formulairePanel.add(champDate);

        formulairePanel.add(new JLabel("Type d'appareil:"));
        champTypeAppareilConso = new JTextField();
        formulairePanel.add(champTypeAppareilConso);

        formulairePanel.add(new JLabel("Consommation (kWh):"));
        champConso = new JTextField();
        formulairePanel.add(champConso);

        JButton btnAjouter = new JButton("Ajouter");
        btnAjouter.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ajouterReleve();
            }
        });
        formulairePanel.add(btnAjouter);

        // Panel avec boutons de contrôle
        JPanel controlePanel = new JPanel(new FlowLayout());
        JButton btnCalculerTotal = new JButton("Calculer consommation totale");
        btnCalculerTotal.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                calculerConsommationTotale();
            }
        });
        controlePanel.add(btnCalculerTotal);

        // Assemblage du panel principal
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(formulairePanel, BorderLayout.NORTH);
        panel.add(controlePanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel creerOngletAnalyse() {
        JPanel panel = new JPanel(new BorderLayout());

        // Zone de recommandations
        zoneRecommandations = new JTextArea(10, 50);
        zoneRecommandations.setEditable(false);
        zoneRecommandations.setLineWrap(true);
        zoneRecommandations.setWrapStyleWord(true);
        JScrollPane scrollRecommandations = new JScrollPane(zoneRecommandations);
        scrollRecommandations.setBorder(BorderFactory.createTitledBorder("Recommandations"));

        // Panel de boutons
        JPanel boutonsPanel = new JPanel(new FlowLayout());
        JButton btnGenererRecommandations = new JButton("Générer des recommandations");
        btnGenererRecommandations.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                genererRecommandations();
            }
        });
        boutonsPanel.add(btnGenererRecommandations);

        JButton btnSimulerEconomies = new JButton("Simuler des économies");
        btnSimulerEconomies.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                simulerEconomies();
            }
        });
        boutonsPanel.add(btnSimulerEconomies);

        panel.add(scrollRecommandations, BorderLayout.CENTER);
        panel.add(boutonsPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void mettreAJourTables() {
        // Mettre à jour la table des appareils
        modeleAppareils.setRowCount(0);
        for (AppareilElectromenager appareil : gestionAppareils.getAppareils()) {
            modeleAppareils.addRow(new Object[] {
                    appareil.getNom(),
                    appareil.getPuissanceWatts(),
                    appareil.getType(),
                    appareil.getTempsUtilisationQuotidien()
            });
        }

        // Mettre à jour la table de consommation
        modeleConso.setRowCount(0);
        for (ReleveConsommation releve : gestionConsommation.getReleves()) {
            modeleConso.addRow(new Object[] {
                    releve.getDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    releve.getTypeAppareil(),
                    releve.getConsommationKWh()
            });
        }
    }

    private void ajouterAppareil() {
        try {
            String nom = champNom.getText();
            double puissance = Double.parseDouble(champPuissance.getText());
            String type = champType.getText();
            double temps = Double.parseDouble(champTemps.getText());

            if (nom.isEmpty() || type.isEmpty()) {
                throw new IllegalArgumentException("Le nom et le type doivent être renseignés");
            }

            AppareilElectromenager nouvelAppareil = new AppareilElectromenager(nom, puissance, type, temps);
            gestionAppareils.ajouterAppareil(nouvelAppareil);

            // Réinitialiser les champs
            champNom.setText("");
            champPuissance.setText("");
            champType.setText("");
            champTemps.setText("");

            mettreAJourTables();
            JOptionPane.showMessageDialog(this, "Appareil ajouté avec succès!");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Erreur: La puissance et le temps doivent être des nombres valides",
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void supprimerAppareil() {
        int ligneSelectionnee = tableAppareils.getSelectedRow();
        if (ligneSelectionnee == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un appareil à supprimer", "Information",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(this, "Êtes-vous sûr de vouloir supprimer cet appareil?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirmation == JOptionPane.YES_OPTION) {
            String nomAppareil = (String) tableAppareils.getValueAt(ligneSelectionnee, 0);
            gestionAppareils.supprimerAppareil(nomAppareil);
            mettreAJourTables();
            JOptionPane.showMessageDialog(this, "Appareil supprimé avec succès!");
        }
    }

    private void ajouterReleve() {
        try {
            String dateStr = champDate.getText();
            String typeAppareil = champTypeAppareilConso.getText();
            double consommation = Double.parseDouble(champConso.getText());

            if (dateStr.isEmpty() || typeAppareil.isEmpty()) {
                throw new IllegalArgumentException("La date et le type d'appareil doivent être renseignés");
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate date = LocalDate.parse(dateStr, formatter);

            ReleveConsommation nouveauReleve = new ReleveConsommation(date, typeAppareil, consommation);
            gestionConsommation.ajouterReleve(nouveauReleve);

            // Réinitialiser les champs
            champDate.setText("");
            champTypeAppareilConso.setText("");
            champConso.setText("");

            mettreAJourTables();
            JOptionPane.showMessageDialog(this, "Relevé ajouté avec succès!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void calculerConsommationTotale() {
        double total = gestionConsommation.calculerConsommationTotale();
        JOptionPane.showMessageDialog(this,
                String.format("Consommation totale: %.2f kWh", total),
                "Consommation totale",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void genererRecommandations() {
        List<String> recommandations = gestionConsommation.genererRecommandations(gestionAppareils);
        StringBuilder sb = new StringBuilder();

        if (recommandations.isEmpty()) {
            sb.append("Félicitations! Votre consommation énergétique semble optimale.\n");
            sb.append("Continuez à suivre vos habitudes de consommation.");
        } else {
            sb.append("Recommandations pour réduire votre consommation:\n\n");
            for (String recommandation : recommandations) {
                sb.append("• ").append(recommandation).append("\n");
            }
        }

        zoneRecommandations.setText(sb.toString());
    }

    private void simulerEconomies() {
        String reduction = JOptionPane.showInputDialog(this,
                "Réduction de consommation envisagée (%):", "20");

        if (reduction != null && !reduction.trim().isEmpty()) {
            try {
                double pourcentage = Double.parseDouble(reduction);
                double economie = gestionConsommation.simulerEconomies(pourcentage);

                JOptionPane.showMessageDialog(this,
                        String.format("Avec une réduction de %.1f%%, vous économiseriez %.2f kWh par période.",
                                pourcentage, economie),
                        "Simulation d'économies",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Veuillez entrer un pourcentage valide", "Erreur",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception e) {
                    e.printStackTrace();
                }

                SuiviConsoEnergie app = new SuiviConsoEnergie();
                app.setVisible(true);
            }
        });
    }
}

// Classe représentant un appareil électroménager
class AppareilElectromenager {
    private String nom;
    private double puissanceWatts;
    private String type;
    private double tempsUtilisationQuotidien; // en heures

    public AppareilElectromenager(String nom, double puissanceWatts, String type, double tempsUtilisationQuotidien) {
        this.nom = nom;
        this.puissanceWatts = puissanceWatts;
        this.type = type;
        this.tempsUtilisationQuotidien = tempsUtilisationQuotidien;
    }

    // Getters et setters
    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public double getPuissanceWatts() {
        return puissanceWatts;
    }

    public void setPuissanceWatts(double puissanceWatts) {
        this.puissanceWatts = puissanceWatts;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getTempsUtilisationQuotidien() {
        return tempsUtilisationQuotidien;
    }

    public void setTempsUtilisationQuotidien(double tempsUtilisationQuotidien) {
        this.tempsUtilisationQuotidien = tempsUtilisationQuotidien;
    }

    public double calculerConsommationQuotidienne() {
        return (puissanceWatts * tempsUtilisationQuotidien) / 1000; // Conversion en kWh
    }

    @Override
    public String toString() {
        return String.format("%s (%.0fW, %.1fh/j)", nom, puissanceWatts, tempsUtilisationQuotidien);
    }
}

// Classe représentant un utilisateur
class Utilisateur {
    private String nom;
    private String adresse;
    private List<AppareilElectromenager> appareils;

    public Utilisateur(String nom, String adresse) {
        this.nom = nom;
        this.adresse = adresse;
        this.appareils = new ArrayList<>();
    }

    // Getters et setters
    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public List<AppareilElectromenager> getAppareils() {
        return appareils;
    }

    public void ajouterAppareil(AppareilElectromenager appareil) {
        appareils.add(appareil);
    }

    public void supprimerAppareil(AppareilElectromenager appareil) {
        appareils.remove(appareil);
    }
}

// Classe représentant un relevé de consommation
class ReleveConsommation {
    private LocalDate date;
    private String typeAppareil;
    private double consommationKWh;

    public ReleveConsommation(LocalDate date, String typeAppareil, double consommationKWh) {
        this.date = date;
        this.typeAppareil = typeAppareil;
        this.consommationKWh = consommationKWh;
    }

    // Getters et setters
    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getTypeAppareil() {
        return typeAppareil;
    }

    public void setTypeAppareil(String typeAppareil) {
        this.typeAppareil = typeAppareil;
    }

    public double getConsommationKWh() {
        return consommationKWh;
    }

    public void setConsommationKWh(double consommationKWh) {
        this.consommationKWh = consommationKWh;
    }

    @Override
    public String toString() {
        return String.format("%s: %.2f kWh pour %s", date, consommationKWh, typeAppareil);
    }
}

// Classe pour gérer les appareils électroménagers
class GestionAppareils {
    private List<AppareilElectromenager> appareils;

    public GestionAppareils() {
        this.appareils = new ArrayList<>();
    }

    public List<AppareilElectromenager> getAppareils() {
        return appareils;
    }

    public void ajouterAppareil(AppareilElectromenager appareil) {
        // Vérifier si l'appareil existe déjà
        for (AppareilElectromenager a : appareils) {
            if (a.getNom().equalsIgnoreCase(appareil.getNom())) {
                throw new IllegalArgumentException("Un appareil avec ce nom existe déjà");
            }
        }
        appareils.add(appareil);
    }

    public void supprimerAppareil(String nomAppareil) {
        AppareilElectromenager toRemove = null;
        for (AppareilElectromenager appareil : appareils) {
            if (appareil.getNom().equalsIgnoreCase(nomAppareil)) {
                toRemove = appareil;
                break;
            }
        }

        if (toRemove != null) {
            appareils.remove(toRemove);
        } else {
            throw new IllegalArgumentException("Appareil non trouvé: " + nomAppareil);
        }
    }

    public List<AppareilElectromenager> filtrerParType(String type) {
        List<AppareilElectromenager> resultat = new ArrayList<>();
        for (AppareilElectromenager appareil : appareils) {
            if (appareil.getType().equalsIgnoreCase(type)) {
                resultat.add(appareil);
            }
        }
        return resultat;
    }

    public AppareilElectromenager trouverAppareil(String nom) {
        for (AppareilElectromenager appareil : appareils) {
            if (appareil.getNom().equalsIgnoreCase(nom)) {
                return appareil;
            }
        }
        return null;
    }
}

// Classe pour gérer les relevés de consommation
class GestionConsommation {
    private List<ReleveConsommation> releves;

    public GestionConsommation() {
        this.releves = new ArrayList<>();
    }

    public List<ReleveConsommation> getReleves() {
        return releves;
    }

    public void ajouterReleve(ReleveConsommation releve) {
        // Validation des données
        if (releve.getConsommationKWh() < 0) {
            throw new IllegalArgumentException("La consommation ne peut pas être négative");
        }
        releves.add(releve);
    }

    public double calculerConsommationTotale() {
        double total = 0;
        for (ReleveConsommation releve : releves) {
            total += releve.getConsommationKWh();
        }
        return total;
    }

    public double calculerConsommationMoyenne() {
        if (releves.isEmpty())
            return 0;
        return calculerConsommationTotale() / releves.size();
    }

    public List<ReleveConsommation> filtrerParPeriode(LocalDate debut, LocalDate fin) {
        List<ReleveConsommation> resultat = new ArrayList<>();
        for (ReleveConsommation releve : releves) {
            if (!releve.getDate().isBefore(debut) && !releve.getDate().isAfter(fin)) {
                resultat.add(releve);
            }
        }
        return resultat;
    }

    public List<ReleveConsommation> filtrerParTypeAppareil(String typeAppareil) {
        List<ReleveConsommation> resultat = new ArrayList<>();
        for (ReleveConsommation releve : releves) {
            if (releve.getTypeAppareil().equalsIgnoreCase(typeAppareil)) {
                resultat.add(releve);
            }
        }
        return resultat;
    }

    public List<String> genererRecommandations(GestionAppareils gestionAppareils) {
        List<String> recommandations = new ArrayList<>();
        double consommationMoyenne = calculerConsommationMoyenne();

        // Analyser chaque type d'appareil
        Set<String> typesAppareils = new HashSet<>();
        for (ReleveConsommation releve : releves) {
            typesAppareils.add(releve.getTypeAppareil());
        }

        for (String type : typesAppareils) {
            double consoType = 0;
            int count = 0;

            for (ReleveConsommation releve : releves) {
                if (releve.getTypeAppareil().equals(type)) {
                    consoType += releve.getConsommationKWh();
                    count++;
                }
            }

            double moyenneType = count > 0 ? consoType / count : 0;

            // Générer des recommandations basées sur la consommation
            if (moyenneType > 5.0) {
                recommandations.add("Vos appareils de type " + type + " consomment beaucoup. " +
                        "Envisagez de les remplacer par des modèles plus économes.");
            } else if (moyenneType > 3.0) {
                recommandations.add("Pour les appareils " + type + ", essayez de réduire le temps d'utilisation.");
            }
        }

        // Recommandation générale si la consommation totale est élevée
        if (calculerConsommationTotale() > 30.0) {
            recommandations.add(
                    "Votre consommation globale est élevée. Pensez à décaler l'utilisation de certains appareils en heures creuses.");
        }

        return recommandations;
    }

    public double simulerEconomies(double pourcentageReduction) {
        if (pourcentageReduction < 0 || pourcentageReduction > 100) {
            throw new IllegalArgumentException("Le pourcentage de réduction doit être entre 0 et 100");
        }

        double consommationTotale = calculerConsommationTotale();
        return consommationTotale * (pourcentageReduction / 100);
    }
}