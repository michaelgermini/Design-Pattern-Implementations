package ch.hearc.patterns.examples;

import ch.hearc.patterns.creation.Singleton;

/**
 * Complete demonstration of design patterns
 * 
 * This class shows how different patterns can be combined
 * in a real application.
 */
public class PatternDemo {
    
    public static void main(String[] args) {
        System.out.println("=== DESIGN PATTERNS DEMONSTRATION ===\n");
        
        // 1. Singleton - Global configuration
        System.out.println("1. SINGLETON PATTERN");
        System.out.println("===================");
        Singleton config1 = Singleton.getInstance();
        Singleton config2 = Singleton.getInstance();
        System.out.println("Config1 hash: " + config1.hashCode());
        System.out.println("Config2 hash: " + config2.hashCode());
        System.out.println("Same instance: " + (config1 == config2));
        config1.doSomething();
        System.out.println();
        
        // 2. Observer - Notification system
        System.out.println("2. OBSERVER PATTERN");
        System.out.println("==================");
        demonstrateObserver();
        System.out.println();
        
        // 3. Adapter - Legacy system integration
        System.out.println("3. ADAPTER PATTERN");
        System.out.println("==================");
        demonstrateAdapter();
        System.out.println();
        
        // 4. Factory Method - Object creation
        System.out.println("4. FACTORY METHOD PATTERN");
        System.out.println("========================");
        demonstrateFactoryMethod();
        System.out.println();
        
        // 5. Pattern combination
        System.out.println("5. PATTERN COMBINATION");
        System.out.println("=========================");
        demonstratePatternCombination();
    }
    
    /**
     * Demonstrates the Observer pattern
     */
    private static void demonstrateObserver() {
        System.out.println("Observer pattern demonstration");
        System.out.println("(See ObserverDemo class for complete implementation)");
    }
    
    /**
     * Demonstrates the Adapter pattern
     */
    private static void demonstrateAdapter() {
        System.out.println("Adapter pattern demonstration");
        System.out.println("(See AdapterDemo class for complete implementation)");
    }
    
    /**
     * Demonstrates the Factory Method pattern
     */
    private static void demonstrateFactoryMethod() {
        System.out.println("Factory Method pattern demonstration");
        System.out.println("(See FactoryMethod class for complete implementation)");
    }
    
    /**
     * Demonstrates how to combine multiple patterns
     */
    private static void demonstratePatternCombination() {
        // Singleton for configuration
        Singleton config = Singleton.getInstance();
        
        System.out.println("Creating a system with combined patterns:");
        System.out.println("Configuration initialized: " + config.hashCode());
        
        // Simulating a configuration change
        System.out.println("System initialized successfully!");
    }
}
