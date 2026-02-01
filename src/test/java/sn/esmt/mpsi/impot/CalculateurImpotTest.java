package sn.esmt.mpsi.impot;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour le calculateur d'impôt sur le revenu
 * Utilise JUnit 5 avec des tests paramétrés (@CsvSource)
 */
@DisplayName("Tests du Calculateur d'Impôt sur le Revenu")
class CalculateurImpotTest {

    private CalculateurImpot calculateur;

    @BeforeEach
    void setUp() {
        calculateur = new CalculateurImpot();
    }

    // ========== TESTS DE VALIDATION DU SALAIRE ==========

    @Test
    @DisplayName("Test 1: Validation - Salaire minimal valide (60 000 F)")
    void testValidationSalaireMinimal() {
        assertDoesNotThrow(() -> calculateur.validerSalaire(60000));
    }

    @Test
    @DisplayName("Test 2: Validation - Salaire inférieur au minimum (rejet)")
    void testValidationSalaireInferieurMinimum() {
        Exception exception = assertThrows(IllegalArgumentException.class, 
            () -> calculateur.validerSalaire(50000));
        assertTrue(exception.getMessage().contains("60000"));
    }

    @Test
    @DisplayName("Test 3: Validation - Salaire maximal valide (3 000 000 F)")
    void testValidationSalaireMaximal() {
        assertDoesNotThrow(() -> calculateur.validerSalaire(3000000));
    }

    @Test
    @DisplayName("Test 4: Validation - Salaire supérieur au maximum (rejet)")
    void testValidationSalaireSuperieurMaximum() {
        Exception exception = assertThrows(IllegalArgumentException.class, 
            () -> calculateur.validerSalaire(3500000));
        assertTrue(exception.getMessage().contains("3000000"));
    }

    // ========== TESTS DE CALCUL D'ABATTEMENT ==========

    @ParameterizedTest(name = "Test {index}: Abattement pour salaire {0} F = {1} F")
    @CsvSource({
        "100000, 30000",      // 30% de 100k = 30k
        "500000, 150000",     // 30% de 500k = 150k
        "1000000, 300000",    // 30% de 1M = 300k (plafonné)
        "1500000, 300000",    // 30% de 1.5M = 450k mais plafonné à 300k
        "3000000, 300000",    // 30% de 3M = 900k mais plafonné à 300k
        "60000, 18000"        // Salaire minimal: 30% de 60k = 18k
    })
    @DisplayName("Test 5-10: Calcul de l'abattement (30% plafonné à 300 000 F)")
    void testCalculAbattement(double salaireBrut, double abattementAttendu) {
        double abattement = calculateur.calculerAbattement(salaireBrut);
        assertEquals(abattementAttendu, abattement, 0.01);
    }

    // ========== TESTS DE CALCUL DU NOMBRE DE PARTS ==========

    @ParameterizedTest(name = "Test {index}: {2} → {3} parts")
    @CsvSource({
        "false, 0, 'Célibataire sans enfant', 1.5",
        "false, 1, 'Célibataire 1 enfant', 2.0",
        "false, 3, 'Célibataire 3 enfants', 3.0",
        "false, 10, 'Célibataire 10 enfants (plafond)', 5.0",
        "true, 0, 'Marié sans enfant', 2.0",
        "true, 1, 'Marié 1 enfant', 2.5",
        "true, 3, 'Marié 3 enfants', 3.5",
        "true, 8, 'Marié 8 enfants (plafond)', 5.0",
        "true, 6, 'Marié 6 enfants (plafond)', 5.0"
    })
    @DisplayName("Test 11-19: Calcul du nombre de parts fiscales")
    void testCalculNombreParts(boolean estMarie, int nombreEnfants, 
                              String description, double partsAttendues) {
        double parts = calculateur.calculerNombreParts(estMarie, nombreEnfants);
        assertEquals(partsAttendues, parts, 0.01, 
            "Erreur pour: " + description);
    }

    // ========== TESTS DE CALCUL DU REVENU IMPOSABLE ==========

    @ParameterizedTest(name = "Test {index}: Revenu imposable pour {0} F")
    @CsvSource({
        "100000, 70000",      // 100k - 30k = 70k
        "500000, 350000",     // 500k - 150k = 350k
        "1000000, 700000",    // 1M - 300k = 700k (abattement plafonné)
        "2000000, 1700000",   // 2M - 300k = 1.7M
        "60000, 42000"        // 60k - 18k = 42k
    })
    @DisplayName("Test 20-24: Calcul du revenu imposable (salaire - abattement)")
    void testCalculRevenuImposable(double salaireBrut, double revenuAttendu) {
        double revenu = calculateur.calculerRevenuImposable(salaireBrut);
        assertEquals(revenuAttendu, revenu, 0.01);
    }

    // ========== TESTS DE CALCUL DU QUOTIENT FAMILIAL ==========

    @ParameterizedTest(name = "Test {index}: Quotient = {0} F / {1} parts")
    @CsvSource({
        "700000, 1.5, 466666.67",    // Célibataire sans enfant, 1M salaire
        "700000, 2.0, 350000",       // Marié sans enfant, 1M salaire
        "700000, 3.0, 233333.33",    // Célibataire 3 enfants, 1M salaire
        "350000, 2.5, 140000",       // Marié 1 enfant, 500k salaire
        "42000, 1.5, 28000"          // Célibataire sans enfant, salaire minimal
    })
    @DisplayName("Test 25-29: Calcul du quotient familial")
    void testCalculQuotientFamilial(double revenuImposable, double nombreParts, 
                                    double quotientAttendu) {
        double quotient = calculateur.calculerQuotientFamilial(revenuImposable, nombreParts);
        assertEquals(quotientAttendu, quotient, 0.01);
    }

    @Test
    @DisplayName("Test 30: Quotient familial - Nombre de parts invalide")
    void testQuotientFamilialPartsInvalides() {
        assertThrows(IllegalArgumentException.class, 
            () -> calculateur.calculerQuotientFamilial(100000, 0));
        assertThrows(IllegalArgumentException.class, 
            () -> calculateur.calculerQuotientFamilial(100000, -1));
    }

    // ========== TESTS COMPLETS AVEC SCÉNARIOS RÉELS ==========

    @ParameterizedTest(name = "Test {index}: Scénario complet - {6}")
    @CsvSource({
        // salaireBrut, marie, enfants, abatAttendu, revenuAttendu, partsAttendu, description
        "100000, false, 0, 30000, 70000, 1.5, 'Célibataire sans enfant - Salaire bas'",
        "500000, false, 3, 150000, 350000, 3.0, 'Célibataire 3 enfants - Salaire moyen'",
        "1000000, true, 0, 300000, 700000, 2.0, 'Marié sans enfant - Salaire élevé'",
        "1000000, true, 3, 300000, 700000, 3.5, 'Marié 3 enfants - Salaire élevé'",
        "2000000, true, 8, 300000, 1700000, 5.0, 'Marié 8 enfants - Plafond parts'",
        "60000, false, 0, 18000, 42000, 1.5, 'Célibataire - Salaire minimal'",
        "3000000, true, 6, 300000, 2700000, 5.0, 'Marié 6 enfants - Salaire maximal'"
    })
    @DisplayName("Test 31-37: Scénarios complets de calcul d'impôt")
    void testScenariosComplets(double salaireBrut, boolean estMarie, int nombreEnfants,
                              double abattementAttendu, double revenuAttendu, 
                              double partsAttendues, String description) {
        Employe employe = new Employe("Test", salaireBrut, estMarie, nombreEnfants);
        CalculateurImpot.ResultatCalculImpot resultat = calculateur.calculerImpot(employe);

        assertAll(description,
            () -> assertEquals(salaireBrut, resultat.getSalaireBrut(), 0.01, 
                "Salaire brut incorrect"),
            () -> assertEquals(abattementAttendu, resultat.getAbattement(), 0.01, 
                "Abattement incorrect"),
            () -> assertEquals(revenuAttendu, resultat.getRevenuImposable(), 0.01, 
                "Revenu imposable incorrect"),
            () -> assertEquals(partsAttendues, resultat.getNombreParts(), 0.01, 
                "Nombre de parts incorrect"),
            () -> assertEquals(estMarie, resultat.isEstMarie(), 
                "Situation matrimoniale incorrecte"),
            () -> assertEquals(nombreEnfants, resultat.getNombreEnfants(), 
                "Nombre d'enfants incorrect")
        );
    }

    // ========== TESTS DES CAS LIMITES ==========

    @ParameterizedTest(name = "Test {index}: Cas limite - {4}")
    @CsvSource({
        "60000, false, 0, 42000, 'Salaire minimum possible'",
        "3000000, true, 8, 2700000, 'Salaire maximum avec plafond parts'",
        "999999, false, 6, 699999.3, 'Juste sous le million'",
        "1000000, false, 7, 700000, 'Pile au million avec plafond parts'",
        "1000001, false, 0, 700000.7, 'Juste au-dessus du million'"
    })
    @DisplayName("Test 38-42: Tests des cas limites")
    void testCasLimites(double salaireBrut, boolean estMarie, int nombreEnfants,
                       double revenuAttendu, String description) {
        Employe employe = new Employe("Test", salaireBrut, estMarie, nombreEnfants);
        CalculateurImpot.ResultatCalculImpot resultat = calculateur.calculerImpot(employe);

        assertEquals(revenuAttendu, resultat.getRevenuImposable(), 0.1, 
            "Revenu imposable incorrect pour: " + description);
    }

    // ========== TEST D'AFFICHAGE DU RÉSULTAT ==========

    @Test
    @DisplayName("Test 43: Vérification de l'affichage du résultat")
    void testAffichageResultat() {
        Employe employe = new Employe("Jean Dupont", 1000000, true, 3);
        CalculateurImpot.ResultatCalculImpot resultat = calculateur.calculerImpot(employe);
        
        String affichage = resultat.toString();
        
        assertAll("Vérification de l'affichage",
            () -> assertTrue(affichage.contains("1000000"), 
                "Doit contenir le salaire brut"),
            () -> assertTrue(affichage.contains("300000"), 
                "Doit contenir l'abattement"),
            () -> assertTrue(affichage.contains("700000"), 
                "Doit contenir le revenu imposable"),
            () -> assertTrue(affichage.contains("3.5") || affichage.contains("3,5"), 
                "Doit contenir le nombre de parts"),
            () -> assertTrue(affichage.contains("Marié"), 
                "Doit indiquer la situation matrimoniale"),
            () -> assertTrue(affichage.contains("3"), 
                "Doit indiquer le nombre d'enfants")
        );
    }
}
