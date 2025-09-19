package ch.hearc.patterns.creation;

/**
 * Improved Singleton Pattern - Thread-safe implementations
 * 
 * Motivation:
 * - Ensure only one instance exists in multi-threaded environments
 * - Provide lazy initialization for better performance
 * - Handle concurrent access safely
 * 
 * Usage:
 * - Database connections
 * - Configuration managers
 * - Logging systems
 * - Cache managers
 */

// Method 1: Double-checked locking (Thread-safe, Lazy initialization)
class DatabaseConnection {
    private static volatile DatabaseConnection instance;
    private String connectionString;
    private boolean isConnected;
    
    private DatabaseConnection() {
        this.connectionString = "jdbc:mysql://localhost:3306/mydb";
        this.isConnected = false;
    }
    
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }
    
    public void connect() {
        if (!isConnected) {
            System.out.println("Connecting to database: " + connectionString);
            isConnected = true;
        } else {
            System.out.println("Already connected to database");
        }
    }
    
    public void disconnect() {
        if (isConnected) {
            System.out.println("Disconnecting from database");
            isConnected = false;
        }
    }
    
    public void executeQuery(String query) {
        if (isConnected) {
            System.out.println("Executing query: " + query);
        } else {
            System.out.println("Error: Not connected to database");
        }
    }
}

// Method 2: Enum-based Singleton (Thread-safe, Eager initialization)
enum ConfigurationManager {
    INSTANCE;
    
    private String appName;
    private String version;
    private boolean debugMode;
    
    ConfigurationManager() {
        this.appName = "Design Patterns App";
        this.version = "1.0.0";
        this.debugMode = false;
    }
    
    public void setAppName(String appName) {
        this.appName = appName;
    }
    
    public void setVersion(String version) {
        this.version = version;
    }
    
    public void setDebugMode(boolean debugMode) {
        this.debugMode = debugMode;
    }
    
    public void displayConfig() {
        System.out.println("App Name: " + appName);
        System.out.println("Version: " + version);
        System.out.println("Debug Mode: " + debugMode);
    }
}

// Method 3: Static inner class (Thread-safe, Lazy initialization)
class Logger {
    private String logLevel;
    private String logFile;
    
    private Logger() {
        this.logLevel = "INFO";
        this.logFile = "app.log";
    }
    
    private static class LoggerHolder {
        private static final Logger INSTANCE = new Logger();
    }
    
    public static Logger getInstance() {
        return LoggerHolder.INSTANCE;
    }
    
    public void setLogLevel(String level) {
        this.logLevel = level;
        System.out.println("Log level set to: " + level);
    }
    
    public void log(String message) {
        System.out.println("[" + logLevel + "] " + message + " -> " + logFile);
    }
    
    public void setLogFile(String file) {
        this.logFile = file;
        System.out.println("Log file changed to: " + file);
    }
}

// Method 4: Bill Pugh Singleton (Thread-safe, Lazy initialization)
class CacheManager {
    private java.util.Map<String, Object> cache;
    
    private CacheManager() {
        this.cache = new java.util.HashMap<>();
    }
    
    private static class CacheManagerHolder {
        private static final CacheManager INSTANCE = new CacheManager();
    }
    
    public static CacheManager getInstance() {
        return CacheManagerHolder.INSTANCE;
    }
    
    public void put(String key, Object value) {
        cache.put(key, value);
        System.out.println("Cached: " + key + " = " + value);
    }
    
    public Object get(String key) {
        Object value = cache.get(key);
        System.out.println("Retrieved: " + key + " = " + value);
        return value;
    }
    
    public void clear() {
        cache.clear();
        System.out.println("Cache cleared");
    }
    
    public int size() {
        return cache.size();
    }
}

/**
 * Main class demonstrating improved Singleton patterns
 */
public class SingletonImproved {
    
    public static void main(String[] args) {
        System.out.println("=== IMPROVED SINGLETON PATTERNS DEMO ===\n");
        
        // Test DatabaseConnection (Double-checked locking)
        System.out.println("1. DATABASE CONNECTION (Double-checked locking):");
        DatabaseConnection db1 = DatabaseConnection.getInstance();
        DatabaseConnection db2 = DatabaseConnection.getInstance();
        System.out.println("Same instance: " + (db1 == db2));
        db1.connect();
        db1.executeQuery("SELECT * FROM users");
        db2.executeQuery("SELECT * FROM products");
        db1.disconnect();
        System.out.println();
        
        // Test ConfigurationManager (Enum-based)
        System.out.println("2. CONFIGURATION MANAGER (Enum-based):");
        ConfigurationManager config1 = ConfigurationManager.INSTANCE;
        ConfigurationManager config2 = ConfigurationManager.INSTANCE;
        System.out.println("Same instance: " + (config1 == config2));
        config1.displayConfig();
        config1.setDebugMode(true);
        config1.setVersion("2.0.0");
        config2.displayConfig();
        System.out.println();
        
        // Test Logger (Static inner class)
        System.out.println("3. LOGGER (Static inner class):");
        Logger logger1 = Logger.getInstance();
        Logger logger2 = Logger.getInstance();
        System.out.println("Same instance: " + (logger1 == logger2));
        logger1.setLogLevel("DEBUG");
        logger1.log("Application started");
        logger2.log("User logged in");
        logger1.setLogFile("debug.log");
        logger2.log("Operation completed");
        System.out.println();
        
        // Test CacheManager (Bill Pugh)
        System.out.println("4. CACHE MANAGER (Bill Pugh):");
        CacheManager cache1 = CacheManager.getInstance();
        CacheManager cache2 = CacheManager.getInstance();
        System.out.println("Same instance: " + (cache1 == cache2));
        cache1.put("user", "John Doe");
        cache1.put("session", "abc123");
        cache2.put("config", "production");
        System.out.println("Cache size: " + cache1.size());
        cache2.get("user");
        cache1.get("session");
        cache1.clear();
        System.out.println("Cache size after clear: " + cache2.size());
        
        System.out.println("\n=== Pattern Benefits ===");
        System.out.println("✓ Thread-safe implementations");
        System.out.println("✓ Lazy initialization for better performance");
        System.out.println("✓ Multiple implementation approaches");
        System.out.println("✓ Serialization-safe (Enum-based)");
        System.out.println("✓ Reflection-safe (Enum-based)");
    }
}
