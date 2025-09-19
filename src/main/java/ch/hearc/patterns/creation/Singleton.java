package ch.hearc.patterns.creation;

/**
 * Singleton Pattern - Ensures a class has only one instance
 * 
 * Motivation:
 * - Ensure a class has only one instance
 * - Provide a global access point to this instance
 * - Control concurrent access to the instance
 * 
 * Usage:
 * - Global configuration
 * - Database connection
 * - Logger
 * - Cache
 */
public class Singleton {
    
    // Volatile instance for thread-safety
    private static volatile Singleton instance;
    
    // Private constructor to prevent instantiation
    private Singleton() {
        // Prevent instantiation via reflection
        if (instance != null) {
            throw new RuntimeException("Use getInstance() to get the instance");
        }
    }
    
    /**
     * Thread-safe method to get the unique instance
     * Uses double-checked locking pattern
     */
    public static Singleton getInstance() {
        if (instance == null) {
            synchronized (Singleton.class) {
                if (instance == null) {
                    instance = new Singleton();
                }
            }
        }
        return instance;
    }
    
    /**
     * Example method to demonstrate usage
     */
    public void doSomething() {
        System.out.println("Singleton instance: " + this.hashCode());
    }
    
    /**
     * Method to reset the instance (useful for tests)
     */
    public static void resetInstance() {
        instance = null;
    }
}
