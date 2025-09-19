package ch.hearc.patterns;

import ch.hearc.patterns.creation.Singleton;
import ch.hearc.patterns.creation.FactoryMethod;
import ch.hearc.patterns.creation.Builder;
import ch.hearc.patterns.creation.AbstractFactory;
import ch.hearc.patterns.creation.PrototypeDemo;
import ch.hearc.patterns.creation.SingletonImproved;
import ch.hearc.patterns.structural.Decorator;
import ch.hearc.patterns.structural.BridgeDemo;
import ch.hearc.patterns.structural.Composite;
import ch.hearc.patterns.structural.Facade;
import ch.hearc.patterns.structural.Flyweight;
import ch.hearc.patterns.structural.Proxy;
import ch.hearc.patterns.behavioral.Strategy;
import ch.hearc.patterns.behavioral.Command;
import ch.hearc.patterns.behavioral.State;
import ch.hearc.patterns.behavioral.TemplateMethod;
import ch.hearc.patterns.behavioral.ChainOfResponsibility;
import ch.hearc.patterns.behavioral.IteratorDemo;
import ch.hearc.patterns.behavioral.MediatorDemo;
import ch.hearc.patterns.behavioral.MementoDemo;
import ch.hearc.patterns.behavioral.VisitorDemo;
import ch.hearc.patterns.structural.AdapterDemo;
import ch.hearc.patterns.behavioral.ObserverDemo;
import ch.hearc.patterns.examples.PatternDemo;
import ch.hearc.patterns.examples.PatternCombinations;
import ch.hearc.patterns.benchmarks.PatternBenchmark;
import ch.hearc.patterns.improvements.BuilderImprovements;
import ch.hearc.patterns.improvements.PerformanceMonitoring;
import ch.hearc.patterns.improvements.AdvancedTesting;

/**
 * Main class to execute design pattern demonstrations
 * 
 * This class allows launching different demonstrations of patterns
 * implemented in this project.
 */
public class Main {
    
    public static void main(String[] args) {
        System.out.println("DESIGN PATTERNS");
        System.out.println("==================\n");
        
        if (args.length == 0) {
            showMenu();
        } else {
            runPattern(args[0]);
        }
    }
    
    /**
     * Displays the menu of available patterns
     */
    private static void showMenu() {
        System.out.println("Available Patterns:");
        System.out.println("1. singleton     - Singleton Pattern");
        System.out.println("2. factory       - Factory Method Pattern");
        System.out.println("3. builder       - Builder Pattern");
        System.out.println("4. abstract      - Abstract Factory Pattern");
        System.out.println("5. prototype     - Prototype Pattern");
        System.out.println("6. singleton+    - Improved Singleton Patterns");
        System.out.println("7. adapter       - Adapter Pattern");
        System.out.println("8. bridge        - Bridge Pattern");
        System.out.println("9. composite     - Composite Pattern");
        System.out.println("10. decorator    - Decorator Pattern");
        System.out.println("11. observer     - Observer Pattern");
        System.out.println("12. strategy     - Strategy Pattern");
        System.out.println("13. command      - Command Pattern");
        System.out.println("14. state        - State Pattern");
        System.out.println("15. template     - Template Method Pattern");
        System.out.println("16. chain        - Chain of Responsibility Pattern");
        System.out.println("17. facade       - Facade Pattern");
        System.out.println("18. flyweight    - Flyweight Pattern");
        System.out.println("19. proxy        - Proxy Pattern");
        System.out.println("20. iterator     - Iterator Pattern");
        System.out.println("21. mediator     - Mediator Pattern");
        System.out.println("22. memento      - Memento Pattern");
        System.out.println("23. visitor      - Visitor Pattern");
        System.out.println("24. combinations - Pattern Combinations Demo");
        System.out.println("25. benchmark    - Performance Benchmarks");
        System.out.println("26. demo         - Complete Demonstration");
        System.out.println("27. all          - Execute All Patterns");
        System.out.println("28. improved     - Improved Builder Pattern");
        System.out.println("29. monitoring   - Performance Monitoring");
        System.out.println("30. testing      - Advanced Testing Techniques");
        System.out.println("31. tests        - Run Unit Tests");
        System.out.println();
        System.out.println("Usage: java Main <pattern>");
        System.out.println("Example: java Main singleton");
        System.out.println("For tests: java Main tests");
    }
    
    /**
     * Executes the specified pattern
     */
    private static void runPattern(String pattern) {
        switch (pattern.toLowerCase()) {
            case "singleton":
                runSingleton();
                break;
            case "factory":
                runFactoryMethod();
                break;
            case "builder":
                runBuilder();
                break;
            case "abstract":
                runAbstractFactory();
                break;
            case "prototype":
                runPrototype();
                break;
            case "singleton+":
                runSingletonImproved();
                break;
            case "adapter":
                runAdapter();
                break;
            case "bridge":
                runBridge();
                break;
            case "composite":
                runComposite();
                break;
            case "decorator":
                runDecorator();
                break;
            case "observer":
                runObserver();
                break;
            case "strategy":
                runStrategy();
                break;
            case "command":
                runCommand();
                break;
            case "state":
                runState();
                break;
            case "template":
                runTemplateMethod();
                break;
            case "chain":
                runChainOfResponsibility();
                break;
            case "facade":
                runFacade();
                break;
            case "flyweight":
                runFlyweight();
                break;
            case "proxy":
                runProxy();
                break;
            case "iterator":
                runIterator();
                break;
            case "mediator":
                runMediator();
                break;
            case "memento":
                runMemento();
                break;
            case "visitor":
                runVisitor();
                break;
            case "combinations":
                runPatternCombinations();
                break;
            case "benchmark":
                runBenchmarks();
                break;
            case "demo":
                runPatternDemo();
                break;
            case "all":
                runAllPatterns();
                break;
            case "improved":
                runImprovedBuilder();
                break;
            case "monitoring":
                runPerformanceMonitoring();
                break;
            case "testing":
                runAdvancedTesting();
                break;
            case "tests":
                runUnitTests();
                break;
            default:
                System.out.println("Pattern not recognized: " + pattern);
                showMenu();
        }
    }
    
    private static void runSingleton() {
        System.out.println("[SINGLETON] SINGLETON PATTERN");
        System.out.println("====================");
        Singleton instance1 = Singleton.getInstance();
        Singleton instance2 = Singleton.getInstance();
        
        System.out.println("Instance 1: " + instance1.hashCode());
        System.out.println("Instance 2: " + instance2.hashCode());
        System.out.println("Same instance: " + (instance1 == instance2));
        instance1.doSomething();
    }
    
    private static void runFactoryMethod() {
        System.out.println("FACTORY METHOD PATTERN");
        System.out.println("=========================");
        FactoryMethod.main(new String[0]);
    }
    
    private static void runBuilder() {
        System.out.println("[BUILDER] BUILDER PATTERN");
        System.out.println("===================");
        Builder.main(new String[0]);
    }
    
    private static void runAbstractFactory() {
        System.out.println("[FACTORY] ABSTRACT FACTORY PATTERN");
        System.out.println("===========================");
        AbstractFactory.main(new String[0]);
    }
    
    private static void runPrototype() {
        System.out.println("[PROTOTYPE] PROTOTYPE PATTERN");
        System.out.println("=====================");
        PrototypeDemo.main(new String[0]);
    }
    
    private static void runSingletonImproved() {
        System.out.println("[SINGLETON] IMPROVED SINGLETON PATTERNS");
        System.out.println("==============================");
        SingletonImproved.main(new String[0]);
    }
    
    private static void runAdapter() {
        System.out.println("[ADAPTER] ADAPTER PATTERN");
        System.out.println("===================");
        AdapterDemo.main(new String[0]);
    }
    
    private static void runDecorator() {
        System.out.println("[DECORATOR] DECORATOR PATTERN");
        System.out.println("====================");
        Decorator.main(new String[0]);
    }
    
    private static void runObserver() {
        System.out.println("[VISITOR] OBSERVER PATTERN");
        System.out.println("====================");
        ObserverDemo.main(new String[0]);
    }
    
    private static void runStrategy() {
        System.out.println("[STRATEGY] STRATEGY PATTERN");
        System.out.println("===================");
        Strategy.main(new String[0]);
    }
    
    private static void runCommand() {
        System.out.println("[COMMAND] COMMAND PATTERN");
        System.out.println("==================");
        Command.main(new String[0]);
    }
    
    private static void runState() {
        System.out.println("[STATE] STATE PATTERN");
        System.out.println("================");
        State.main(new String[0]);
    }
    
    private static void runTemplateMethod() {
        System.out.println("[TEMPLATE] TEMPLATE METHOD PATTERN");
        System.out.println("=========================");
        TemplateMethod.main(new String[0]);
    }
    
    private static void runBridge() {
        System.out.println("[BRIDGE] BRIDGE PATTERN");
        System.out.println("=================");
        BridgeDemo.main(new String[0]);
    }
    
    private static void runComposite() {
        System.out.println("[COMPOSITE] COMPOSITE PATTERN");
        System.out.println("====================");
        Composite.main(new String[0]);
    }
    
    private static void runChainOfResponsibility() {
        System.out.println("[CHAIN] CHAIN OF RESPONSIBILITY PATTERN");
        System.out.println("=================================");
        ChainOfResponsibility.main(new String[0]);
    }
    
    private static void runPatternCombinations() {
        System.out.println("[CHAIN] PATTERN COMBINATIONS");
        System.out.println("=======================");
        PatternCombinations.main(new String[0]);
    }
    
    private static void runBenchmarks() {
        System.out.println("[PERFORMANCE] PERFORMANCE BENCHMARKS");
        System.out.println("=========================");
        PatternBenchmark.main(new String[0]);
    }
    
    private static void runImprovedBuilder() {
        System.out.println("[PERFORMANCE] IMPROVED BUILDER PATTERN");
        System.out.println("===========================");
        BuilderImprovements.main(new String[0]);
    }
    
    private static void runPerformanceMonitoring() {
        System.out.println("[PERFORMANCE] PERFORMANCE MONITORING");
        System.out.println("==========================");
        PerformanceMonitoring.main(new String[0]);
    }
    
    private static void runAdvancedTesting() {
        System.out.println("[PERFORMANCE] ADVANCED TESTING TECHNIQUES");
        System.out.println("=============================");
        AdvancedTesting.main(new String[0]);
    }
    
    private static void runFacade() {
        System.out.println("[FACADE] FACADE PATTERN");
        System.out.println("==================");
        Facade.main(new String[0]);
    }
    
    private static void runFlyweight() {
        System.out.println("[FLYWEIGHT] FLYWEIGHT PATTERN");
        System.out.println("====================");
        Flyweight.main(new String[0]);
    }
    
    private static void runProxy() {
        System.out.println("[STATE] PROXY PATTERN");
        System.out.println("=================");
        Proxy.main(new String[0]);
    }
    
    private static void runIterator() {
        System.out.println("[STATE] ITERATOR PATTERN");
        System.out.println("===================");
        IteratorDemo.main(new String[0]);
    }
    
    private static void runMediator() {
        System.out.println("[MEDIATOR] MEDIATOR PATTERN");
        System.out.println("===================");
        MediatorDemo.main(new String[0]);
    }
    
    private static void runMemento() {
        System.out.println("[MEMENTO] MEMENTO PATTERN");
        System.out.println("===================");
        MementoDemo.main(new String[0]);
    }
    
    private static void runVisitor() {
        System.out.println("[VISITOR] VISITOR PATTERN");
        System.out.println("===================");
        VisitorDemo.main(new String[0]);
    }
    
    private static void runPatternDemo() {
        System.out.println("[DEMO] COMPLETE DEMONSTRATION");
        System.out.println("=========================");
        PatternDemo.main(new String[0]);
    }
    
    private static void runAllPatterns() {
        System.out.println("[PERFORMANCE] EXECUTING ALL PATTERNS");
        System.out.println("=========================");
        
        runSingleton();
        System.out.println("\n" + createSeparator(50) + "\n");
        
        runFactoryMethod();
        System.out.println("\n" + createSeparator(50) + "\n");
        
        runBuilder();
        System.out.println("\n" + createSeparator(50) + "\n");
        
        runAbstractFactory();
        System.out.println("\n" + createSeparator(50) + "\n");
        
        runPrototype();
        System.out.println("\n" + createSeparator(50) + "\n");
        
        runSingletonImproved();
        System.out.println("\n" + createSeparator(50) + "\n");
        
        runAdapter();
        System.out.println("\n" + createSeparator(50) + "\n");
        
        runBridge();
        System.out.println("\n" + createSeparator(50) + "\n");
        
        runComposite();
        System.out.println("\n" + createSeparator(50) + "\n");
        
        runDecorator();
        System.out.println("\n" + createSeparator(50) + "\n");
        
        runObserver();
        System.out.println("\n" + createSeparator(50) + "\n");
        
        runStrategy();
        System.out.println("\n" + createSeparator(50) + "\n");
        
        runCommand();
        System.out.println("\n" + createSeparator(50) + "\n");
        
        runState();
        System.out.println("\n" + createSeparator(50) + "\n");
        
        runTemplateMethod();
        System.out.println("\n" + createSeparator(50) + "\n");
        
        runChainOfResponsibility();
        System.out.println("\n" + createSeparator(50) + "\n");
        
        runFacade();
        System.out.println("\n" + createSeparator(50) + "\n");
        
        runFlyweight();
        System.out.println("\n" + createSeparator(50) + "\n");
        
        runProxy();
        System.out.println("\n" + createSeparator(50) + "\n");
        
        runIterator();
        System.out.println("\n" + createSeparator(50) + "\n");
        
        runMediator();
        System.out.println("\n" + createSeparator(50) + "\n");
        
        runMemento();
        System.out.println("\n" + createSeparator(50) + "\n");
        
        runVisitor();
        System.out.println("\n" + createSeparator(50) + "\n");
        
        System.out.println("[SUCCESS] All patterns have been executed successfully!");
    }

    /**
     * Runs unit tests for design patterns
     */
    private static void runUnitTests() {
        System.out.println("[TESTS] UNIT TESTS FOR DESIGN PATTERNS");
        System.out.println("=======================================");
        System.out.println();
        System.out.println("This feature allows you to run comprehensive unit tests for each design pattern.");
        System.out.println();
        System.out.println("Available Test Options:");
        System.out.println("1. Run all tests: mvn test");
        System.out.println("2. Run creation patterns tests: mvn test -Dtest=\"*creation*\"");
        System.out.println("3. Run structural patterns tests: mvn test -Dtest=\"*structural*\"");
        System.out.println("4. Run behavioral patterns tests: mvn test -Dtest=\"*behavioral*\"");
        System.out.println("5. Run specific test: mvn test -Dtest=SingletonTest");
        System.out.println();
        System.out.println("Test Coverage:");
        System.out.println("✓ Singleton Pattern - Thread safety, instance uniqueness");
        System.out.println("✓ Factory Patterns - Object creation, polymorphism");
        System.out.println("✓ Builder Pattern - Step-by-step construction, validation");
        System.out.println("✓ Observer Pattern - Notification system, state changes");
        System.out.println("✓ Strategy Pattern - Algorithm interchangeability");
        System.out.println("✓ Facade Pattern - Subsystem coordination");
        System.out.println("✓ Decorator Pattern - Dynamic functionality addition");
        System.out.println();
        System.out.println("To run tests from command line:");
        System.out.println("  java -cp target/test-classes org.junit.platform.console.ConsoleLauncher --scan-classpath");
        System.out.println();
        System.out.println("For detailed testing guide, see TESTING_README.md");
        System.out.println();
        System.out.println("[INFO] Use 'run_tests.bat' script for interactive testing");
    }
}
