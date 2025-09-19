package ch.hearc.patterns.structural;

/**
 * Proxy Pattern - Provide a surrogate or placeholder for another object to control access to it
 * 
 * Motivation:
 * - Control access to expensive objects
 * - Add security or access control
 * - Provide a local representative for remote objects
 * - Support lazy initialization
 * 
 * Usage:
 * - Virtual proxies (lazy loading)
 * - Protection proxies (access control)
 * - Remote proxies (RMI, web services)
 * - Caching proxies
 */

// Subject interface
interface Image {
    void display();
    String getFilename();

}

// Real subject
class RealImage implements Image {
    private String filename;
    
    public RealImage(String filename) {
        this.filename = filename;
        loadFromDisk();

}
    
    private void loadFromDisk() {
        System.out.println("Loading image: " + filename);
        // Simulate expensive operation
        try {
            Thread.sleep(1000);

} catch (InterruptedException e) {
            Thread.currentThread().interrupt();

}

}
    
    @Override
    public void display() {
        System.out.println("Displaying image: " + filename);

}
    
    @Override
    public String getFilename() {
        return filename;

}

}

// Virtual Proxy (Lazy Loading)
class VirtualProxyImage implements Image {
    private RealImage realImage;
    private String filename;
    
    public VirtualProxyImage(String filename) {
        this.filename = filename;

}
    
    @Override
    public void display() {
        if (realImage == null) {
            realImage = new RealImage(filename);

}
        realImage.display();

}
    
    @Override
    public String getFilename() {
        return filename;

}

}

// Protection Proxy
interface Database {
    void query(String sql);
    void update(String sql);

}

class RealDatabase implements Database {
    private String userRole;
    
    public RealDatabase(String userRole) {
        this.userRole = userRole;

}
    
    @Override
    public void query(String sql) {
        System.out.println("Executing query: " + sql);

}
    
    @Override
    public void update(String sql) {
        System.out.println("Executing update: " + sql);

}

}

class ProtectionProxyDatabase implements Database {
    private RealDatabase realDatabase;
    private String userRole;
    
    public ProtectionProxyDatabase(String userRole) {
        this.userRole = userRole;
        this.realDatabase = new RealDatabase(userRole);

}
    
    @Override
    public void query(String sql) {
        // Everyone can query
        realDatabase.query(sql);

}
    
    @Override
    public void update(String sql) {
        // Only admin can update
        if ("admin".equals(userRole)) {
            realDatabase.update(sql);

} else {
            System.out.println("Access denied: Only admin can perform updates");

}

}

}

// Caching Proxy
interface ExpensiveService {
    String getData(String key);

}

class RealExpensiveService implements ExpensiveService {
    @Override
    public String getData(String key) {
        System.out.println("Fetching data for key: " + key + " (expensive operation)");
        // Simulate expensive operation
        try {
            Thread.sleep(500);

} catch (InterruptedException e) {
            Thread.currentThread().interrupt();

}
        return "Data for " + key;

}

}

class CachingProxyService implements ExpensiveService {
    private RealExpensiveService realService;
    private java.util.Map<String, String> cache;
    
    public CachingProxyService() {
        this.realService = new RealExpensiveService();
        this.cache = new java.util.HashMap<>();

}
    
    @Override
    public String getData(String key) {
        if (cache.containsKey(key)) {
            System.out.println("Returning cached data for key: " + key);
            return cache.get(key);

} else {
            String data = realService.getData(key);
            cache.put(key, data);
            return data;

}

}
    
    public void clearCache() {
        cache.clear();
        System.out.println("Cache cleared");

}

}

// Remote Proxy (simulation)
interface RemoteService {
    String getRemoteData(String id);

}

class RemoteProxyService implements RemoteService {
    private String serverUrl;
    
    public RemoteProxyService(String serverUrl) {
        this.serverUrl = serverUrl;

}
    
    @Override
    public String getRemoteData(String id) {
        System.out.println("Connecting to remote server: " + serverUrl);
        System.out.println("Fetching data for ID: " + id);
        
        // Simulate network delay
        try {
            Thread.sleep(2000);

} catch (InterruptedException e) {
            Thread.currentThread().interrupt();

}
        
        return "Remote data for ID: " + id;

}

}

/**
 * Main class demonstrating Proxy pattern usage
 */
public class Proxy {
    
    public static void main(String[] args) {
        System.out.println("[STATE] PROXY PATTERN DEMONSTRATION");
        System.out.println("==============================\n");
        
        // Virtual Proxy (Lazy Loading)
        System.out.println("1. VIRTUAL PROXY (Lazy Loading):");
        System.out.println("Creating proxy for large image...");
        Image image = new VirtualProxyImage("large_photo.jpg");
        
        System.out.println("Image proxy created (no loading yet)");
        System.out.println("Now displaying image (triggers loading):");
        image.display();
        
        System.out.println("\n" + createSeparator(50) + "\n");
        
        // Protection Proxy
        System.out.println("2. PROTECTION PROXY (Access Control):");
        
        // Regular user
        System.out.println("Regular user operations:");
        Database userDb = new ProtectionProxyDatabase("user");
        userDb.query("SELECT * FROM users");
        userDb.update("UPDATE users SET name='John'");
        
        System.out.println();
        
        // Admin user
        System.out.println("Admin user operations:");
        Database adminDb = new ProtectionProxyDatabase("admin");
        adminDb.query("SELECT * FROM users");
        adminDb.update("UPDATE users SET name='John'");
        
        System.out.println("\n" + createSeparator(50) + "\n");
        
        // Caching Proxy
        System.out.println("3. CACHING PROXY (Performance Optimization):");
        ExpensiveService service = new CachingProxyService();
        
        System.out.println("First request (cache miss):");
        String data1 = service.getData("user123");
        System.out.println("Result: " + data1);
        
        System.out.println("\nSecond request (cache hit):");
        String data2 = service.getData("user123");
        System.out.println("Result: " + data2);
        
        System.out.println("\nThird request (cache hit):");
        String data3 = service.getData("user123");
        System.out.println("Result: " + data3);
        
        System.out.println("\n" + createSeparator(50) + "\n");
        
        // Remote Proxy
        System.out.println("4. REMOTE PROXY (Remote Service Access):");
        RemoteService remoteService = new RemoteProxyService("https://api.example.com");
        
        System.out.println("Fetching remote data...");
        String remoteData = remoteService.getRemoteData("12345");
        System.out.println("Remote data received: " + remoteData);
        
        System.out.println("\n" + createSeparator(50) + "\n");
        
        // Performance comparison
        System.out.println("5. PERFORMANCE COMPARISON:");
        
        // Without proxy (expensive)
        System.out.println("Without proxy (expensive operations):");
        long startTime = System.currentTimeMillis();
        
        RealExpensiveService expensiveService = new RealExpensiveService();
        expensiveService.getData("key1");
        expensiveService.getData("key1"); // Same expensive operation again
        
        long endTime = System.currentTimeMillis();
        System.out.println("Time without proxy: " + (endTime - startTime) + "ms");
        
        // With proxy (cached)
        System.out.println("\nWith proxy (cached operations):");
        startTime = System.currentTimeMillis();
        
        CachingProxyService cachingService = new CachingProxyService();
        cachingService.getData("key1");
        cachingService.getData("key1"); // Cached result
        
        endTime = System.currentTimeMillis();
        System.out.println("Time with proxy: " + (endTime - startTime) + "ms");
        
        System.out.println("\n[SUCCESS] Proxy pattern demonstration completed!");
        System.out.println("\nKey benefits:");
        System.out.println("• Controlled access to objects");
        System.out.println("• Lazy initialization for expensive resources");
        System.out.println("• Caching for performance optimization");
        System.out.println("• Security and access control");
        System.out.println("• Remote service access");

}

}
