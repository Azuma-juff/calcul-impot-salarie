package sn.esmt.mpsi.impot;

/**
 * Représente un employé avec ses informations personnelles et professionnelles
 */
public class Employe {
    private String nom;
    private double salaireBrut;
    private boolean estMarie;
    private int nombreEnfants;

    public Employe(String nom, double salaireBrut, boolean estMarie, int nombreEnfants) {
        this.nom = nom;
        this.salaireBrut = salaireBrut;
        this.estMarie = estMarie;
        this.nombreEnfants = nombreEnfants;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public double getSalaireBrut() {
        return salaireBrut;
    }

    public void setSalaireBrut(double salaireBrut) {
        this.salaireBrut = salaireBrut;
    }

    public boolean isEstMarie() {
        return estMarie;
    }

    public void setEstMarie(boolean estMarie) {
        this.estMarie = estMarie;
    }

    public int getNombreEnfants() {
        return nombreEnfants;
    }

    public void setNombreEnfants(int nombreEnfants) {
        this.nombreEnfants = nombreEnfants;
    }

    @Override
    public String toString() {
        return "Employe{" +
                "nom='" + nom + '\'' +
                ", salaireBrut=" + salaireBrut +
                ", estMarie=" + estMarie +
                ", nombreEnfants=" + nombreEnfants +
                '}';
    }
}
