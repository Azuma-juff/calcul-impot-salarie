package sn.esmt.mpsi.impot;

/**
 * Calculateur d'impôt sur le revenu pour les salariés
 * Selon les spécifications ESMT - Assurance Qualité Logiciels
 */
public class CalculateurImpot {
    
    // Constantes
    private static final double SALAIRE_MINIMAL = 60000;
    private static final double SALAIRE_MAXIMAL = 3000000;
    private static final double TAUX_ABATTEMENT = 0.30;
    private static final double PLAFOND_ABATTEMENT = 300000;
    private static final double PLAFOND_PARTS = 5.0;
    private static final double PARTS_CELIBATAIRE = 1.5;
    private static final double PARTS_MARIE = 2.0;
    private static final double PARTS_PAR_ENFANT = 0.5;

    /**
     * Valide le salaire brut
     * @param salaireBrut le salaire brut à valider
     * @throws IllegalArgumentException si le salaire est invalide
     */
    public void validerSalaire(double salaireBrut) {
        if (salaireBrut < SALAIRE_MINIMAL) {
            throw new IllegalArgumentException(
                "Le salaire minimal est de " + SALAIRE_MINIMAL);
        }
        if (salaireBrut > SALAIRE_MAXIMAL) {
            throw new IllegalArgumentException(
                "Le salaire maximal est de " + SALAIRE_MAXIMAL);
        }
    }

    /**
     * Calcule l'abattement sur le salaire brut
     * L'abattement est de 30% du salaire brut, plafonné à 300.000F
     * @param salaireBrut le salaire brut
     * @return l'abattement calculé
     */
    public double calculerAbattement(double salaireBrut) {
        double abattement = salaireBrut * TAUX_ABATTEMENT;
        return Math.min(abattement, PLAFOND_ABATTEMENT);
    }

    /**
     * Calcule le nombre de parts fiscales
     * - Célibataire : 1,5 part
     * - Marié : 2 parts
     * - Enfant : 0,5 part chaque
     * - Plafond : 5 parts
     * @param estMarie true si la personne est mariée
     * @param nombreEnfants le nombre d'enfants
     * @return le nombre de parts (plafonné à 5)
     */
    public double calculerNombreParts(boolean estMarie, int nombreEnfants) {
        double parts = estMarie ? PARTS_MARIE : PARTS_CELIBATAIRE;
        parts += nombreEnfants * PARTS_PAR_ENFANT;
        return Math.min(parts, PLAFOND_PARTS);
    }

    /**
     * Calcule le revenu imposable
     * Revenu imposable = Salaire brut - Abattement
     * @param salaireBrut le salaire brut
     * @return le revenu imposable
     */
    public double calculerRevenuImposable(double salaireBrut) {
        validerSalaire(salaireBrut);
        double abattement = calculerAbattement(salaireBrut);
        return salaireBrut - abattement;
    }

    /**
     * Calcule le quotient familial
     * Quotient = Revenu imposable / Nombre de parts
     * @param revenuImposable le revenu imposable
     * @param nombreParts le nombre de parts fiscales
     * @return le quotient familial
     */
    public double calculerQuotientFamilial(double revenuImposable, double nombreParts) {
        if (nombreParts <= 0) {
            throw new IllegalArgumentException("Le nombre de parts doit être positif");
        }
        return revenuImposable / nombreParts;
    }

    /**
     * Calcule l'impôt complet pour un employé
     * @param employe l'employé
     * @return un objet ResultatCalculImpot contenant tous les détails
     */
    public ResultatCalculImpot calculerImpot(Employe employe) {
        validerSalaire(employe.getSalaireBrut());
        
        double abattement = calculerAbattement(employe.getSalaireBrut());
        double revenuImposable = calculerRevenuImposable(employe.getSalaireBrut());
        double nombreParts = calculerNombreParts(employe.isEstMarie(), employe.getNombreEnfants());
        double quotientFamilial = calculerQuotientFamilial(revenuImposable, nombreParts);
        
        return new ResultatCalculImpot(
            employe.getSalaireBrut(),
            abattement,
            revenuImposable,
            nombreParts,
            quotientFamilial,
            employe.isEstMarie(),
            employe.getNombreEnfants()
        );
    }

    /**
     * Classe résultat contenant tous les détails du calcul d'impôt
     */
    public static class ResultatCalculImpot {
        private final double salaireBrut;
        private final double abattement;
        private final double revenuImposable;
        private final double nombreParts;
        private final double quotientFamilial;
        private final boolean estMarie;
        private final int nombreEnfants;

        public ResultatCalculImpot(double salaireBrut, double abattement, 
                                  double revenuImposable, double nombreParts, 
                                  double quotientFamilial, boolean estMarie, 
                                  int nombreEnfants) {
            this.salaireBrut = salaireBrut;
            this.abattement = abattement;
            this.revenuImposable = revenuImposable;
            this.nombreParts = nombreParts;
            this.quotientFamilial = quotientFamilial;
            this.estMarie = estMarie;
            this.nombreEnfants = nombreEnfants;
        }

        // Getters
        public double getSalaireBrut() { return salaireBrut; }
        public double getAbattement() { return abattement; }
        public double getRevenuImposable() { return revenuImposable; }
        public double getNombreParts() { return nombreParts; }
        public double getQuotientFamilial() { return quotientFamilial; }
        public boolean isEstMarie() { return estMarie; }
        public int getNombreEnfants() { return nombreEnfants; }

        @Override
        public String toString() {
            return String.format(
                "Résultat Calcul Impôt:%n" +
                "  Salaire brut: %.2f F%n" +
                "  Abattement: %.2f F%n" +
                "  Revenu imposable: %.2f F%n" +
                "  Nombre de parts: %.1f%n" +
                "  Quotient familial: %.2f F%n" +
                "  Situation: %s, %d enfant(s)",
                salaireBrut, abattement, revenuImposable, nombreParts, 
                quotientFamilial, estMarie ? "Marié(e)" : "Célibataire", nombreEnfants
            );
        }
    }
}
