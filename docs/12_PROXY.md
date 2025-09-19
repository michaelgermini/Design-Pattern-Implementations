# Proxy Pattern

## Overview
The Proxy pattern provides a surrogate or placeholder for another object to control access to it. It allows you to add a level of indirection when accessing an object, which can be useful for various purposes such as lazy loading, access control, caching, and more.

## Intent
- Provide a surrogate or placeholder for another object
- Control access to the original object
- Add a level of indirection when accessing an object
- Support lazy loading, access control, caching, and other cross-cutting concerns

## Object Creation Mechanism
The Proxy pattern uses a **controlled access** mechanism:
- **Subject**: Defines the interface for the real object and proxy
- **Real Subject**: The actual object that the proxy represents
- **Proxy**: Maintains a reference to the real subject and controls access to it
- **Client**: Uses the proxy instead of the real subject

## Structure

```java
// Subject interface
public interface Subject {
    void request();
}

// Real subject
public class RealSubject implements Subject {
    @Override
    public void request() {
        System.out.println("RealSubject: Handling request");
    }
}

// Proxy
public class Proxy implements Subject {
    private RealSubject realSubject;
    
    public Proxy() {
        // Proxy doesn't create RealSubject until needed
    }
    
    @Override
    public void request() {
        if (realSubject == null) {
            realSubject = new RealSubject();
        }
        realSubject.request();
    }
}

// Client
public class Client {
    public static void main(String[] args) {
        Subject proxy = new Proxy();
        proxy.request(); // Proxy handles the request
    }
}
```

## Implementation Examples

### Virtual Proxy (Lazy Loading)
```java
// Subject interface for image
public interface Image {
    void display();
}

// Real subject for heavy image
public class RealImage implements Image {
    private String filename;
    
    public RealImage(String filename) {
        this.filename = filename;
        loadFromDisk();
    }
    
    private void loadFromDisk() {
        System.out.println("Loading image: " + filename);
        // Simulate heavy loading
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
}

// Virtual proxy for lazy loading
public class ProxyImage implements Image {
    private RealImage realImage;
    private String filename;
    
    public ProxyImage(String filename) {
        this.filename = filename;
    }
    
    @Override
    public void display() {
        if (realImage == null) {
            realImage = new RealImage(filename);
        }
        realImage.display();
    }
}
```

### Protection Proxy (Access Control)
```java
// Subject interface for document
public interface Document {
    void display();
    void edit();
    void save();
}

// Real subject for document
public class RealDocument implements Document {
    private String content;
    
    public RealDocument(String content) {
        this.content = content;
    }
    
    @Override
    public void display() {
        System.out.println("Displaying document: " + content);
    }
    
    @Override
    public void edit() {
        System.out.println("Editing document: " + content);
    }
    
    @Override
    public void save() {
        System.out.println("Saving document: " + content);
    }
}

// Protection proxy for access control
public class ProtectionProxy implements Document {
    private RealDocument realDocument;
    private String userRole;
    
    public ProtectionProxy(String content, String userRole) {
        this.realDocument = new RealDocument(content);
        this.userRole = userRole;
    }
    
    @Override
    public void display() {
        realDocument.display();
    }
    
    @Override
    public void edit() {
        if ("admin".equals(userRole) || "editor".equals(userRole)) {
            realDocument.edit();
        } else {
            System.out.println("Access denied: User " + userRole + " cannot edit documents");
        }
    }
    
    @Override
    public void save() {
        if ("admin".equals(userRole)) {
            realDocument.save();
        } else {
            System.out.println("Access denied: User " + userRole + " cannot save documents");
        }
    }
}
```

### Caching Proxy
```java
// Subject interface for data service
public interface DataService {
    String getData(String key);
}

// Real subject for data service
public class RealDataService implements DataService {
    @Override
    public String getData(String key) {
        System.out.println("Fetching data for key: " + key);
        // Simulate expensive database call
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return "Data for " + key;
    }
}

// Caching proxy
public class CachingProxy implements DataService {
    private RealDataService realService;
    private Map<String, String> cache;
    
    public CachingProxy() {
        this.realService = new RealDataService();
        this.cache = new HashMap<>();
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
```

### Remote Proxy
```java
// Subject interface for remote service
public interface RemoteService {
    String execute(String command);
}

// Real subject (simulated remote service)
public class RealRemoteService implements RemoteService {
    private String serverAddress;
    
    public RealRemoteService(String serverAddress) {
        this.serverAddress = serverAddress;
    }
    
    @Override
    public String execute(String command) {
        System.out.println("Executing command on server " + serverAddress + ": " + command);
        // Simulate network call
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return "Result from " + serverAddress + " for command: " + command;
    }
}

// Remote proxy
public class RemoteProxy implements RemoteService {
    private RealRemoteService realService;
    private String serverAddress;
    
    public RemoteProxy(String serverAddress) {
        this.serverAddress = serverAddress;
    }
    
    @Override
    public String execute(String command) {
        if (realService == null) {
            System.out.println("Connecting to remote server: " + serverAddress);
            realService = new RealRemoteService(serverAddress);
        }
        return realService.execute(command);
    }
}
```

## Usage Examples

### Virtual Proxy Usage
```java
// Using virtual proxy for lazy loading
Image image1 = new ProxyImage("photo1.jpg");
Image image2 = new ProxyImage("photo2.jpg");

// Images are not loaded until display is called
System.out.println("Images created but not loaded yet");

image1.display(); // Loads and displays image1
image1.display(); // Uses cached image1

image2.display(); // Loads and displays image2
```

### Protection Proxy Usage
```java
// Using protection proxy for access control
Document adminDoc = new ProtectionProxy("Secret content", "admin");
Document editorDoc = new ProtectionProxy("Public content", "editor");
Document viewerDoc = new ProtectionProxy("Public content", "viewer");

// Admin can do everything
adminDoc.display();
adminDoc.edit();
adminDoc.save();

System.out.println();

// Editor can display and edit but not save
editorDoc.display();
editorDoc.edit();
editorDoc.save();

System.out.println();

// Viewer can only display
viewerDoc.display();
viewerDoc.edit();
viewerDoc.save();
```

### Caching Proxy Usage
```java
// Using caching proxy for performance
DataService dataService = new CachingProxy();

// First call - fetches from service
String data1 = dataService.getData("key1");
String data2 = dataService.getData("key2");

// Second call - returns from cache
String cachedData1 = dataService.getData("key1");
String cachedData2 = dataService.getData("key2");

// Clear cache
((CachingProxy) dataService).clearCache();

// Third call - fetches from service again
String freshData1 = dataService.getData("key1");
```

### Remote Proxy Usage
```java
// Using remote proxy for remote service access
RemoteService remoteService = new RemoteProxy("192.168.1.100");

// Commands are executed on remote server
String result1 = remoteService.execute("ls -la");
String result2 = remoteService.execute("pwd");
String result3 = remoteService.execute("whoami");
```

## When to Use

### ✅ Use Proxy When:
- You need to control access to an object
- You want to add lazy loading for expensive objects
- You need to implement caching for expensive operations
- You want to add access control or security
- You need to provide a local representation of a remote object
- You want to add logging or monitoring to object access

### ❌ Don't Use Proxy When:
- You have simple objects with no access control needs
- You don't need lazy loading or caching
- You want to avoid the complexity of additional layers
- The overhead of the proxy is not justified

## Benefits
- **Access Control**: Provides controlled access to objects
- **Lazy Loading**: Defers object creation until needed
- **Caching**: Improves performance through caching
- **Security**: Adds security layers to object access
- **Remote Access**: Simplifies access to remote objects

## Drawbacks
- **Complexity**: Adds an additional layer of abstraction
- **Performance**: May add overhead for simple operations
- **Indirection**: Makes the code flow less obvious
- **Maintenance**: Additional code to maintain

## Best Practices

### 1. Keep Proxies Simple
```java
// Good: Simple, focused proxy
public class SimpleProxy implements Subject {
    private RealSubject realSubject;
    
    @Override
    public void request() {
        if (realSubject == null) {
            realSubject = new RealSubject();
        }
        realSubject.request();
    }
}

// Avoid: Complex proxy with too many responsibilities
public class ComplexProxy implements Subject {
    @Override
    public void request() {
        // Don't put complex business logic in proxy
        complexBusinessLogic();
        dataProcessing();
        networkCommunication();
        // Too many responsibilities
    }
}
```

### 2. Use Appropriate Proxy Types
```java
// Virtual Proxy for lazy loading
public class VirtualProxy implements Subject {
    private RealSubject realSubject;
    
    @Override
    public void request() {
        if (realSubject == null) {
            realSubject = new RealSubject(); // Lazy creation
        }
        realSubject.request();
    }
}

// Protection Proxy for access control
public class ProtectionProxy implements Subject {
    private RealSubject realSubject;
    private String userRole;
    
    @Override
    public void request() {
        if (hasPermission()) {
            realSubject.request();
        } else {
            throw new AccessDeniedException();
        }
    }
}
```

### 3. Handle Errors Appropriately
```java
public class RobustProxy implements Subject {
    private RealSubject realSubject;
    
    @Override
    public void request() {
        try {
            if (realSubject == null) {
                realSubject = new RealSubject();
            }
            realSubject.request();
        } catch (Exception e) {
            // Handle errors appropriately
            System.err.println("Proxy error: " + e.getMessage());
            throw new ProxyException("Failed to handle request", e);
        }
    }
}
```

## Testing Considerations

### Testing Proxy Pattern
```java
@Test
public void testVirtualProxy() {
    ProxyImage proxy = new ProxyImage("test.jpg");
    
    // First call should load the image
    long startTime = System.currentTimeMillis();
    proxy.display();
    long loadTime = System.currentTimeMillis() - startTime;
    
    // Second call should be fast (cached)
    startTime = System.currentTimeMillis();
    proxy.display();
    long cachedTime = System.currentTimeMillis() - startTime;
    
    assertTrue(loadTime > cachedTime);
}

@Test
public void testProtectionProxy() {
    Document adminDoc = new ProtectionProxy("content", "admin");
    Document viewerDoc = new ProtectionProxy("content", "viewer");
    
    // Admin should be able to edit
    assertDoesNotThrow(() -> adminDoc.edit());
    
    // Viewer should not be able to edit
    assertThrows(AccessDeniedException.class, () -> viewerDoc.edit());
}

@Test
public void testCachingProxy() {
    CachingProxy proxy = new CachingProxy();
    
    // First call should fetch from service
    String result1 = proxy.getData("key1");
    
    // Second call should return from cache
    String result2 = proxy.getData("key1");
    
    assertEquals(result1, result2);
}
```

## Related Patterns
- **Adapter**: Changes interface while Proxy controls access
- **Decorator**: Adds behavior while Proxy controls access
- **Facade**: Simplifies interface while Proxy controls access
- **Chain of Responsibility**: Similar structure but focuses on request handling

## Real-World Examples
- **ORM Frameworks**: Lazy loading of database objects
- **Web Services**: Proxies for remote service calls
- **Security Systems**: Access control proxies
- **Caching Systems**: Caching proxies for expensive operations
- **GUI Frameworks**: Virtual proxies for large images

## Performance Considerations
- **Lazy Loading**: Reduces initial load time
- **Caching**: Improves performance for repeated operations
- **Access Control**: Minimal overhead for security checks
- **Remote Access**: Network overhead for remote proxies

## Anti-Patterns to Avoid

### 1. Over-Proxy
```java
// Don't create proxies for simple objects
public class OverProxy implements SimpleInterface {
    private SimpleObject realObject;
    
    @Override
    public void simpleOperation() {
        // Don't proxy simple operations
        realObject.simpleOperation();
    }
}
```

### 2. Complex Proxy Logic
```java
// Don't put complex business logic in proxies
public class ComplexProxy implements Subject {
    @Override
    public void request() {
        // Don't do complex business logic here
        complexBusinessLogic();
        dataProcessing();
        networkCommunication();
        // Should delegate to real subject
    }
}
```

### 3. Breaking Encapsulation
```java
// Don't expose real subject internals
public class BadProxy implements Subject {
    public RealSubject getRealSubject() {
        return realSubject; // Don't expose internal object
    }
}
```

## Advanced Patterns

### Proxy with Factory
```java
public class ProxyFactory {
    public static Subject createProxy(String type, String... params) {
        switch (type) {
            case "virtual":
                return new VirtualProxy(params[0]);
            case "protection":
                return new ProtectionProxy(params[0], params[1]);
            case "caching":
                return new CachingProxy();
            case "remote":
                return new RemoteProxy(params[0]);
            default:
                throw new IllegalArgumentException("Unknown proxy type: " + type);
        }
    }
}
```

### Proxy with Chain
```java
public class ChainedProxy implements Subject {
    private Subject nextProxy;
    private RealSubject realSubject;
    
    public ChainedProxy(Subject nextProxy) {
        this.nextProxy = nextProxy;
    }
    
    @Override
    public void request() {
        // Add behavior before
        System.out.println("Before request");
        
        if (nextProxy != null) {
            nextProxy.request();
        } else if (realSubject != null) {
            realSubject.request();
        }
        
        // Add behavior after
        System.out.println("After request");
    }
}
```

## Summary
The Proxy pattern is essential for controlling access to objects and adding cross-cutting concerns like lazy loading, caching, and access control. It provides a flexible way to add behavior without modifying the original object, making it particularly useful for performance optimization and security.
