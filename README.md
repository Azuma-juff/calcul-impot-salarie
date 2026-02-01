# Projet Calcul Impôt Salarié

## Description
Projet de calcul d'impôt sur le revenu pour les salariés selon les spécifications de l'ESMT (École Supérieure Multinationale des Télécommunications).

**Cours:** Assurance Qualité Logiciels  
**Programme:** Master Professionnel en Systèmes d'Information (MP-SI)  
**Date:** 26 janvier 2026

## Spécifications

### Règles de calcul

1. **Salaire brut:**
   - Minimum: 60 000 F
   - Maximum: 3 000 000 F

2. **Abattement:**
   - Taux: 30% du salaire brut
   - Plafond: 300 000 F

3. **Nombre de parts fiscales:**
   - Célibataire: 1,5 part
   - Marié(e): 2 parts
   - Par enfant: 0,5 part
   - Plafond: 5 parts maximum

4. **Calculs:**
   - Revenu imposable = Salaire brut - Abattement
   - Quotient familial = Revenu imposable / Nombre de parts

## Structure du projet

```
calcul-impot-salarie/
├── pom.xml
├── README.md
├── src/
│   ├── main/java/sn/esmt/mpsi/impot/
│   │   ├── Employe.java
│   │   └── CalculateurImpot.java
│   └── test/java/sn/esmt/mpsi/impot/
│       └── CalculateurImpotTest.java
```

## Prérequis

- Java 17 ou supérieur
- Maven 3.6 ou supérieur

## Installation et exécution

### Cloner le projet
```bash
git clone [URL_DU_REPO]
cd calcul-impot-salarie
```

### Compiler le projet
```bash
mvn clean compile
```

### Exécuter les tests
```bash
mvn test
```

### Générer le JAR
```bash
mvn package
```

## Tests

Le projet contient 43 tests unitaires répartis en plusieurs catégories:

- **Tests de validation:** Vérification des limites de salaire (Tests 1-4)
- **Tests d'abattement:** Calcul avec plafonnement (Tests 5-10)
- **Tests de parts fiscales:** Toutes les situations familiales (Tests 11-19)
- **Tests de revenu imposable:** Différents niveaux de salaire (Tests 20-24)
- **Tests de quotient familial:** Calculs avec différentes situations (Tests 25-30)
- **Scénarios complets:** Tests end-to-end (Tests 31-37)
- **Cas limites:** Valeurs frontières (Tests 38-42)
- **Test d'affichage:** Vérification du formatage (Test 43)

### Exemples de scénarios testés

| Situation | Salaire | Parts | Abattement | Revenu imposable |
|-----------|---------|-------|------------|------------------|
| Célibataire, 0 enfant | 100 000 F | 1,5 | 30 000 F | 70 000 F |
| Célibataire, 3 enfants | 500 000 F | 3,0 | 150 000 F | 350 000 F |
| Marié, 3 enfants | 1 000 000 F | 3,5 | 300 000 F | 700 000 F |
| Marié, 8 enfants | 2 000 000 F | 5,0* | 300 000 F | 1 700 000 F |

*Plafonné à 5 parts

## Résultats des tests

Pour voir les résultats détaillés des tests:
```bash
mvn test
```

Les résultats incluent:
- Nombre de tests réussis/échoués
- Temps d'exécution
- Couverture de code
- Détails de chaque assertion

## Auteur

Projet réalisé dans le cadre du cours d'Assurance Qualité Logiciels - ESMT

## Licence

Projet académique - ESMT 2026
