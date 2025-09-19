# Testing Guide - Design Patterns

## Overview

Ce projet inclut maintenant une suite complète de tests unitaires pour tous les patterns de conception GoF. Les tests permettent de valider le fonctionnement correct de chaque pattern et de s'assurer que les modifications n'introduisent pas de régressions.

## Structure des Tests

```
src/test/java/ch/hearc/patterns/
├── creation/
│   ├── SingletonTest.java
│   ├── FactoryTest.java
│   └── BuilderTest.java
├── structural/
│   ├── FacadeTest.java
│   └── DecoratorTest.java
├── behavioral/
│   ├── ObserverTest.java
│   └── StrategyTest.java
└── AllPatternsTestSuite.java
```

## Comment Exécuter les Tests

### Exécuter tous les tests

```bash
mvn test
```

### Exécuter une catégorie spécifique

```bash
# Tests de création
mvn test -Dtest="*creation*"

# Tests structurels
mvn test -Dtest="*structural*"

# Tests comportementaux
mvn test -Dtest="*behavioral*"
```

### Exécuter un test spécifique

```bash
# Test du Singleton
mvn test -Dtest=SingletonTest

# Test du pattern Observer
mvn test -Dtest=ObserverTest

# Test d'une méthode spécifique
mvn test -Dtest=SingletonTest#testBasicSingleton
```

### Exécuter avec le rapport détaillé

```bash
mvn test -Dmaven.surefire.reports=true
```

## Tests Disponibles

### 1. Singleton Pattern (`SingletonTest.java`)

- **testBasicSingleton**: Vérifie que le Singleton retourne toujours la même instance
- **testThreadSafeSingleton**: Test de sécurité des threads
- **testSingletonState**: Vérifie que l'état est partagé entre instances
- **testSingletonPerformance**: Mesure les performances des appels répétés

### 2. Factory Patterns (`FactoryTest.java`)

- **testFactoryMethod**: Test de la création d'objets via Factory Method
- **testAbstractFactory**: Test des familles de produits
- **testFactoryPolymorphism**: Test du polymorphisme des factories
- **testFactoryErrorHandling**: Test de la gestion d'erreurs
- **testFactoryExtensibility**: Test de l'extensibilité

### 3. Builder Pattern (`BuilderTest.java`)

- **testBuilderStepByStep**: Construction étape par étape
- **testBuilderOptionalParameters**: Paramètres optionnels
- **testDirectorCoordinatesBuilder**: Coordination par le Director
- **testDifferentBuilders**: Builders différents
- **testBuilderValidation**: Validation des paramètres
- **testMethodChaining**: Chaînage des méthodes
- **testComplexConstruction**: Construction complexe
- **testBuilderReusability**: Réutilisabilité du builder

### 4. Observer Pattern (`ObserverTest.java`)

- **testObserverNotification**: Notifications aux observers
- **testMultipleObservers**: Plusieurs observers
- **testObserverDetach**: Détachement d'observers
- **testObserverStateHandling**: Gestion d'état
- **testDifferentMessageTypes**: Types de messages différents

### 5. Strategy Pattern (`StrategyTest.java`)

- **testStrategyInterchangeability**: Échangeabilité des stratégies
- **testContextStateMaintenance**: Maintien de l'état du contexte
- **testStrategyComposition**: Composition de stratégies
- **testStrategyDataTypes**: Types de données différents
- **testStrategyExtensibility**: Extensibilité

### 6. Facade Pattern (`FacadeTest.java`)

- **testFacadeSimplifiesSubsystem**: Simplification du sous-système
- **testFacadeCoordinatesSubsystems**: Coordination des sous-systèmes
- **testFacadeErrorHandling**: Gestion d'erreurs
- **testFacadeStateManagement**: Gestion d'état
- **testFacadeExtensibility**: Extensibilité

### 7. Decorator Pattern (`DecoratorTest.java`)

- **testDecoratorAddsFunctionality**: Ajout de fonctionnalités
- **testMultipleDecorators**: Plusieurs décorateurs
- **testDecoratorMaintainsInterface**: Maintien de l'interface
- **testDecoratorTransparency**: Transparence
- **testDecoratorRemovability**: Suppression de décorateurs
- **testDynamicDecoration**: Décoration dynamique
- **testDecoratorEdgeCases**: Cas limites
- **testComplexCombinations**: Combinaisons complexes

## Exécution Interactive

### Via le Main Class

Vous pouvez aussi tester les patterns interactivement via le menu principal :

```bash
java -cp target/classes ch.hearc.patterns.Main
```

Puis sélectionnez l'option de test dans le menu.

### Test Individuel d'un Pattern

Pour tester un pattern spécifique directement :

```bash
# Singleton
java -cp target/classes ch.hearc.patterns.creation.Singleton

# Builder
java -cp target/classes ch.hearc.patterns.creation.Builder

# Observer
java -cp target/classes ch.hearc.patterns.behavioral.Observer

# Facade
java -cp target/classes ch.hearc.patterns.structural.Facade
```

## Analyse des Résultats

### Rapport de Test Maven

Après l'exécution, Maven génère un rapport détaillé :

```
target/surefire-reports/
├── TEST-ch.hearc.patterns.creation.SingletonTest.xml
├── TEST-ch.hearc.patterns.structural.FacadeTest.xml
└── ...
```

### Métriques de Couverture

Pour mesurer la couverture de code :

```bash
mvn test jacoco:report
```

Le rapport sera généré dans `target/site/jacoco/index.html`

## Bonnes Pratiques de Test

### 1. Tests Isolés
Chaque test doit être indépendant et ne pas dépendre des autres.

### 2. Tests Rapides
Les tests doivent s'exécuter rapidement pour permettre l'exécution fréquente.

### 3. Tests Lisibles
Utilisez des noms descriptifs et des assertions claires.

### 4. Tests Maintenables
Les tests doivent être faciles à modifier quand le code change.

## Debugging des Tests

### Mode Debug

```bash
mvn test -Dmaven.surefire.debug=true
```

### Tests en Échec

Si un test échoue, vérifiez :
1. Le message d'erreur détaillé
2. Les valeurs attendues vs obtenues
3. Les préconditions du test
4. L'état du système

### Logs Détaillés

```bash
mvn test -Dlogging.level.ch.hearc.patterns=DEBUG
```

## Intégration Continue

### Configuration GitHub Actions

```yaml
name: Tests
on: [push, pull_request]
jobs:
  test:
    runs-on: ubuntu-latest
    steps:
    - uses: actions/checkout@v2
    - name: Set up JDK 8
      uses: actions/setup-java@v2
      with:
        java-version: '8'
        distribution: 'adopt'
    - name: Run tests
      run: mvn test
```

## Métriques et Rapports

### Qualité du Code

```bash
# Analyse statique
mvn sonar:sonar

# Complexité cyclomatique
mvn javancss:report

# Duplication de code
mvn jdepend:generate
```

### Performance des Tests

```bash
# Mesurer le temps d'exécution
time mvn test

# Profilage des tests
mvn test -Dtest=PatternTest -Dmaven.surefire.debug=true
```

## Contribution

### Ajouter un Nouveau Test

1. Créer une classe de test dans le package approprié
2. Utiliser les annotations JUnit 5
3. Suivre les conventions de nommage
4. Ajouter des assertions significatives
5. Documenter les cas limites

### Exemple de Nouveau Test

```java
@DisplayName("New Pattern Tests")
public class NewPatternTest {

    @Test
    @DisplayName("Should perform basic functionality")
    public void testBasicFunctionality() {
        // Arrange
        NewPattern pattern = new NewPattern();

        // Act
        Result result = pattern.doSomething();

        // Assert
        assertNotNull(result);
        assertEquals(expectedValue, result.getValue());
    }
}
```

## Résolution des Problèmes Courants

### Tests qui Échouent Intermittentiellement

- Vérifier les conditions de course
- Utiliser `@RepeatedTest` pour confirmer
- Isoler les tests problématiques

### Tests Trop Lents

- Optimiser les opérations répétitives
- Utiliser des mocks pour les dépendances lentes
- Paralléliser l'exécution si possible

### Dépendances Entre Tests

- Utiliser `@BeforeEach` pour la configuration
- Éviter les singletons partagés
- Utiliser des instances fraîches pour chaque test

## Conclusion

Cette suite de tests assure la qualité et la fiabilité des implémentations des patterns de conception. Elle facilite le développement, le debugging et la maintenance du code.

Pour toute question ou problème avec les tests, consultez la documentation JUnit 5 ou créez une issue dans le repository.
