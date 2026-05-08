import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.Scanner;

public class Client extends JFrame {

    // Champs et labels
    JTextField nomField, codeField, montantField;
    JLabel soldeLabel;
    double solde = 0;
    String nom, code;

    public Client() {
        setTitle("Banque - Client");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Panneau inscription / connexion
        JPanel panelTop = new JPanel(new GridLayout(3, 2, 5, 5));
        panelTop.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panelTop.add(new JLabel("Nom :"));
        nomField = new JTextField();
        panelTop.add(nomField);

        panelTop.add(new JLabel("Code :"));
        codeField = new JTextField();
        panelTop.add(codeField);

        JButton inscriptionBtn = new JButton("Inscription");
        JButton connexionBtn = new JButton("Connexion");
        panelTop.add(inscriptionBtn);
        panelTop.add(connexionBtn);

        add(panelTop, BorderLayout.NORTH);

        // Panneau actions après connexion
        JPanel panelActions = new JPanel(new GridLayout(4, 1, 5, 5));
        panelActions.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        soldeLabel = new JLabel("Solde : 0.0");
        panelActions.add(soldeLabel);

        montantField = new JTextField();
        panelActions.add(montantField);

        JButton depotBtn = new JButton("Dépôt");
        JButton retraitBtn = new JButton("Retrait");
        panelActions.add(depotBtn);
        panelActions.add(retraitBtn);

        add(panelActions, BorderLayout.CENTER);

        // Désactiver actions tant que pas connecté
        setActionsEnabled(false, depotBtn, retraitBtn, montantField);

        // Listeners
        inscriptionBtn.addActionListener(e -> inscription());
        connexionBtn.addActionListener(e -> {
            if (connexion()) {
                setActionsEnabled(true, depotBtn, retraitBtn, montantField);
            }
        });
        depotBtn.addActionListener(e -> depot());
        retraitBtn.addActionListener(e -> retrait());

        setVisible(true);
    }

    private void setActionsEnabled(boolean enabled, JButton depot, JButton retrait, JTextField montant) {
        depot.setEnabled(enabled);
        retrait.setEnabled(enabled);
        montant.setEnabled(enabled);
    }

    private void inscription() {
        nom = nomField.getText();
        code = codeField.getText();
        solde = 0;

        try (FileWriter fw = new FileWriter("client.txt", true)) {
            fw.write(nom + "\n" + code + "\n" + solde + "\n");
            JOptionPane.showMessageDialog(this, "Inscription réussie !");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Erreur inscription !");
        }
    }

    private boolean connexion() {
        String n = nomField.getText();
        String c = codeField.getText();
        boolean trouve = false;

        try (Scanner sc = new Scanner(new File("client.txt"))) {
            while (sc.hasNextLine()) {
                String nomF = sc.nextLine();
                if (!sc.hasNextLine()) break;
                String codeF = sc.nextLine();
                if (!sc.hasNextLine()) break;
                double soldeF = Double.parseDouble(sc.nextLine());

                if (n.equals(nomF) && c.equals(codeF)) {
                    nom = nomF;
                    code = codeF;
                    solde = soldeF;
                    trouve = true;
                    break;
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Fichier introuvable !");
            return false;
        }

        if (trouve) {
            soldeLabel.setText("Solde : " + solde);
            JOptionPane.showMessageDialog(this, "Connexion réussie !");
            return true;
        } else {
            JOptionPane.showMessageDialog(this, "Nom ou code incorrect !");
            return false;
        }
    }

    private void depot() {
        try {
            double montant = Double.parseDouble(montantField.getText());
            if (montant <= 0) throw new Exception();
            solde += montant;
            soldeLabel.setText("Solde : " + solde);
            montantField.setText("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Montant invalide !");
        }
    }

    private void retrait() {
        try {
            double montant = Double.parseDouble(montantField.getText());
            if (montant <= 0 || montant > solde) throw new Exception();
            solde -= montant;
            soldeLabel.setText("Solde : " + solde);
            montantField.setText("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Montant invalide ou solde insuffisant !");
        }
    }

    public static void main(String[] args) {
        new Client(); // lance la fenêtre
    }
}