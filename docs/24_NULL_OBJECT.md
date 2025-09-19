# Null Object Pattern

## Overview

The **Null Object Pattern** provides an object as a surrogate for the lack of an object of a given type. The Null Object provides default behavior when a null object is expected but doesn't exist.

## Intent

- Provide a default object instead of null
- Eliminate null pointer exceptions
- Simplify client code by removing null checks
- Provide meaningful default behavior
- Maintain consistency in object-oriented design

## Structure

```
┌─────────────┐    ┌─────────────────┐
│   Client    │───▶│ AbstractObject  │
│             │    │                 │
└─────────────┘    └─────────────────┘
                           │
                    ┌─────────────────┐
                    │  RealObject     │
                    └─────────────────┘
                           │
                    ┌─────────────────┐
                    │   NullObject    │
                    └─────────────────┘
```

## Participants

- **AbstractObject**: Defines the interface for RealObject and NullObject
- **RealObject**: Implements the AbstractObject interface with real behavior
- **NullObject**: Implements the AbstractObject interface with default/null behavior
- **Client**: Uses AbstractObject without checking for null

## Implementation

### Abstract Object Interface

```java
public interface Logger {
    void log(String message);
    void logError(String message);
    void logInfo(String message);
    boolean isEnabled();
}
```

### Real Object Implementation

```java
public class ConsoleLogger implements Logger {
    @Override
    public void log(String message) {
        System.out.println("LOG: " + message);
    }

    @Override
    public void logError(String message) {
        System.err.println("ERROR: " + message);
    }

    @Override
    public void logInfo(String message) {
        System.out.println("INFO: " + message);
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}

public class FileLogger implements Logger {
    private String filename;

    public FileLogger(String filename) {
        this.filename = filename;
    }

    @Override
    public void log(String message) {
        // In a real implementation, this would write to a file
        System.out.println("FILE LOG [" + filename + "]: " + message);
    }

    @Override
    public void logError(String message) {
        System.out.println("FILE ERROR [" + filename + "]: " + message);
    }

    @Override
    public void logInfo(String message) {
        System.out.println("FILE INFO [" + filename + "]: " + message);
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
```

### Null Object Implementation

```java
public class NullLogger implements Logger {
    @Override
    public void log(String message) {
        // Do nothing - null object pattern
    }

    @Override
    public void logError(String message) {
        // Do nothing - null object pattern
    }

    @Override
    public void logInfo(String message) {
        // Do nothing - null object pattern
    }

    @Override
    public boolean isEnabled() {
        return false;
    }
}
```

### Client Usage

```java
public class Application {
    private Logger logger;

    public Application(Logger logger) {
        // Instead of checking for null, use Null Object
        this.logger = logger != null ? logger : new NullLogger();
    }

    public void doSomething() {
        logger.logInfo("Starting operation");

        try {
            // Some operation that might fail
            performOperation();
            logger.logInfo("Operation completed successfully");
        } catch (Exception e) {
            logger.logError("Operation failed: " + e.getMessage());
        }
    }

    private void performOperation() {
        // Simulate some work
        System.out.println("Performing operation...");
    }
}

public class NullObjectDemo {
    public static void main(String[] args) {
        System.out.println("NULL OBJECT PATTERN DEMONSTRATION");
        System.out.println("===================================");

        // Test with real logger
        System.out.println("1. With Console Logger:");
        Logger consoleLogger = new ConsoleLogger();
        Application app1 = new Application(consoleLogger);
        app1.doSomething();

        System.out.println("\n2. With Null Logger:");
        Logger nullLogger = new NullLogger();
        Application app2 = new Application(nullLogger);
        app2.doSomething();

        System.out.println("\n3. With null parameter (uses Null Object internally):");
        Application app3 = new Application(null);
        app3.doSomething();
    }
}
```

## Use Cases

### 1. User Authentication System

```java
public interface User {
    String getName();
    String getEmail();
    boolean isAuthenticated();
    void performAction(String action);
}

public class AuthenticatedUser implements User {
    private String name;
    private String email;
    private String sessionId;

    public AuthenticatedUser(String name, String email, String sessionId) {
        this.name = name;
        this.email = email;
        this.sessionId = sessionId;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getEmail() {
        return email;
    }

    @Override
    public boolean isAuthenticated() {
        return true;
    }

    @Override
    public void performAction(String action) {
        System.out.println("User " + name + " performing: " + action);
    }
}

public class NullUser implements User {
    @Override
    public String getName() {
        return "Anonymous";
    }

    @Override
    public String getEmail() {
        return "";
    }

    @Override
    public boolean isAuthenticated() {
        return false;
    }

    @Override
    public void performAction(String action) {
        System.out.println("Anonymous user cannot perform actions");
    }
}

public class UserManager {
    private Map<String, User> users;

    public UserManager() {
        this.users = new HashMap<>();
    }

    public User getUser(String sessionId) {
        User user = users.get(sessionId);
        return user != null ? user : new NullUser();
    }

    public void addUser(String sessionId, User user) {
        users.put(sessionId, user);
    }
}
```

### 2. Database Connection Pool

```java
public interface Connection {
    void executeQuery(String query);
    void close();
    boolean isClosed();
}

public class DatabaseConnection implements Connection {
    private String connectionId;
    private boolean closed;

    public DatabaseConnection(String connectionId) {
        this.connectionId = connectionId;
        this.closed = false;
        System.out.println("Opened database connection: " + connectionId);
    }

    @Override
    public void executeQuery(String query) {
        if (closed) {
            throw new IllegalStateException("Connection is closed");
        }
        System.out.println("Executing query on connection " + connectionId + ": " + query);
    }

    @Override
    public void close() {
        if (!closed) {
            closed = true;
            System.out.println("Closed database connection: " + connectionId);
        }
    }

    @Override
    public boolean isClosed() {
        return closed;
    }
}

public class NullConnection implements Connection {
    @Override
    public void executeQuery(String query) {
        System.out.println("Null connection: Query not executed - " + query);
    }

    @Override
    public void close() {
        // Do nothing
    }

    @Override
    public boolean isClosed() {
        return true;
    }
}

public class ConnectionPool {
    private List<Connection> availableConnections;
    private List<Connection> usedConnections;
    private int maxConnections;

    public ConnectionPool(int maxConnections) {
        this.maxConnections = maxConnections;
        this.availableConnections = new ArrayList<>();
        this.usedConnections = new ArrayList<>();
    }

    public synchronized Connection getConnection() {
        if (!availableConnections.isEmpty()) {
            Connection connection = availableConnections.remove(0);
            usedConnections.add(connection);
            return connection;
        }

        if (usedConnections.size() < maxConnections) {
            Connection connection = new DatabaseConnection("CONN-" + (usedConnections.size() + 1));
            usedConnections.add(connection);
            return connection;
        }

        // Pool exhausted, return null object
        return new NullConnection();
    }

    public synchronized void releaseConnection(Connection connection) {
        if (!(connection instanceof NullConnection)) {
            usedConnections.remove(connection);
            availableConnections.add(connection);
        }
    }
}
```

### 3. File System Operations

```java
public interface FileSystem {
    void readFile(String filename);
    void writeFile(String filename, String content);
    void deleteFile(String filename);
    boolean exists(String filename);
}

public class RealFileSystem implements FileSystem {
    @Override
    public void readFile(String filename) {
        System.out.println("Reading file: " + filename);
        // Actual file reading logic
    }

    @Override
    public void writeFile(String filename, String content) {
        System.out.println("Writing to file: " + filename);
        // Actual file writing logic
    }

    @Override
    public void deleteFile(String filename) {
        System.out.println("Deleting file: " + filename);
        // Actual file deletion logic
    }

    @Override
    public boolean exists(String filename) {
        System.out.println("Checking if file exists: " + filename);
        // Actual file existence check
        return true;
    }
}

public class NullFileSystem implements FileSystem {
    @Override
    public void readFile(String filename) {
        System.out.println("Null FS: Cannot read file - " + filename);
    }

    @Override
    public void writeFile(String filename, String content) {
        System.out.println("Null FS: Cannot write to file - " + filename);
    }

    @Override
    public void deleteFile(String filename) {
        System.out.println("Null FS: Cannot delete file - " + filename);
    }

    @Override
    public boolean exists(String filename) {
        return false;
    }
}

public class FileProcessor {
    private FileSystem fileSystem;

    public FileProcessor(FileSystem fileSystem) {
        this.fileSystem = fileSystem != null ? fileSystem : new NullFileSystem();
    }

    public void processFiles(List<String> filenames) {
        for (String filename : filenames) {
            if (fileSystem.exists(filename)) {
                fileSystem.readFile(filename);
                // Process file content
                fileSystem.writeFile(filename + ".processed", "processed content");
            } else {
                System.out.println("File does not exist: " + filename);
            }
        }
    }
}
```

## Advanced Features

### 1. Configurable Null Objects

```java
public class ConfigurableNullLogger implements Logger {
    private boolean logErrors;
    private boolean logInfo;

    public ConfigurableNullLogger(boolean logErrors, boolean logInfo) {
        this.logErrors = logErrors;
        this.logInfo = logInfo;
    }

    @Override
    public void log(String message) {
        // Configurable behavior
    }

    @Override
    public void logError(String message) {
        if (logErrors) {
            System.err.println("ERROR: " + message);
        }
    }

    @Override
    public void logInfo(String message) {
        if (logInfo) {
            System.out.println("INFO: " + message);
        }
    }

    @Override
    public boolean isEnabled() {
        return logErrors || logInfo;
    }
}
```

### 2. Null Object Factory

```java
public class NullObjectFactory {
    private static final Map<Class<?>, Object> nullObjects = new HashMap<>();

    static {
        nullObjects.put(Logger.class, new NullLogger());
        nullObjects.put(User.class, new NullUser());
        nullObjects.put(Connection.class, new NullConnection());
        nullObjects.put(FileSystem.class, new NullFileSystem());
    }

    @SuppressWarnings("unchecked")
    public static <T> T getNullObject(Class<T> clazz) {
        T nullObject = (T) nullObjects.get(clazz);
        if (nullObject == null) {
            throw new IllegalArgumentException("No null object registered for class: " + clazz.getName());
        }
        return nullObject;
    }

    public static <T> T getNullObjectOrDefault(Class<T> clazz, T defaultValue) {
        T nullObject = (T) nullObjects.get(clazz);
        return nullObject != null ? nullObject : defaultValue;
    }
}
```

### 3. Lazy Null Objects

```java
public class LazyNullLogger implements Logger {
    private Logger realLogger;
    private boolean initialized;

    @Override
    public void log(String message) {
        getRealLogger().log(message);
    }

    @Override
    public void logError(String message) {
        getRealLogger().logError(message);
    }

    @Override
    public void logInfo(String message) {
        getRealLogger().logInfo(message);
    }

    @Override
    public boolean isEnabled() {
        return getRealLogger().isEnabled();
    }

    private Logger getRealLogger() {
        if (!initialized) {
            // Lazy initialization - could load from configuration
            realLogger = new ConsoleLogger(); // or other logger based on config
            initialized = true;
        }
        return realLogger;
    }
}
```

## Benefits

1. **Eliminates Null Checks**: Reduces the need for null pointer checks
2. **Simplifies Client Code**: Cleaner, more readable client code
3. **Provides Default Behavior**: Meaningful default actions when objects are unavailable
4. **Improves Robustness**: Reduces null pointer exceptions
5. **Maintains Polymorphism**: Null objects implement the same interface
6. **Easy Testing**: Simplifies unit testing by avoiding null-related edge cases

## Drawbacks

1. **Additional Classes**: Requires creating null object classes
2. **Interface Changes**: Adding methods to interfaces requires updating null objects
3. **Memory Usage**: Null objects consume memory
4. **Overhead**: Additional method calls even when doing nothing
5. **Design Complexity**: Can make the design more complex

## Related Patterns

- **Singleton**: Null objects are often singletons
- **Factory Method**: Can create null objects through factories
- **Strategy**: Similar structure but different intent
- **State**: Can use null objects for uninitialized states

## Best Practices

1. **Keep Null Objects Simple**: Null objects should have minimal behavior
2. **Document Default Behavior**: Clearly document what null objects do
3. **Use for Stable Interfaces**: Best for interfaces that don't change frequently
4. **Consider Performance**: Be aware of the performance impact
5. **Test Null Object Behavior**: Ensure null objects behave as expected

## Example: Customer Service System

```java
public interface CustomerService {
    void processComplaint(String complaint);
    void requestRefund(String orderId);
    void updateProfile(String customerId, Map<String, String> updates);
    boolean isAvailable();
}

public class RealCustomerService implements CustomerService {
    @Override
    public void processComplaint(String complaint) {
        System.out.println("Processing complaint: " + complaint);
        // Actual complaint processing logic
    }

    @Override
    public void requestRefund(String orderId) {
        System.out.println("Processing refund request for order: " + orderId);
        // Actual refund processing logic
    }

    @Override
    public void updateProfile(String customerId, Map<String, String> updates) {
        System.out.println("Updating profile for customer: " + customerId);
        // Actual profile update logic
    }

    @Override
    public boolean isAvailable() {
        return true;
    }
}

public class NullCustomerService implements CustomerService {
    @Override
    public void processComplaint(String complaint) {
        System.out.println("Service unavailable - complaint queued: " + complaint);
        // Could queue complaints for later processing
    }

    @Override
    public void requestRefund(String orderId) {
        System.out.println("Service unavailable - refund request noted: " + orderId);
        // Could log refund requests for manual processing
    }

    @Override
    public void updateProfile(String customerId, Map<String, String> updates) {
        System.out.println("Service unavailable - profile update deferred: " + customerId);
        // Could cache updates for later application
    }

    @Override
    public boolean isAvailable() {
        return false;
    }
}

public class CustomerPortal {
    private CustomerService customerService;

    public CustomerPortal(CustomerService customerService) {
        this.customerService = customerService != null ? customerService : new NullCustomerService();
    }

    public void submitComplaint(String complaint) {
        customerService.processComplaint(complaint);
        sendConfirmation("Complaint submitted successfully");
    }

    public void requestOrderRefund(String orderId) {
        customerService.requestRefund(orderId);
        sendConfirmation("Refund request submitted");
    }

    public void updateCustomerProfile(String customerId, Map<String, String> updates) {
        customerService.updateProfile(customerId, updates);
        sendConfirmation("Profile updated successfully");
    }

    private void sendConfirmation(String message) {
        System.out.println("CONFIRMATION: " + message);
    }
}

public class ServiceRegistry {
    private static CustomerService customerService;

    public static void setCustomerService(CustomerService service) {
        customerService = service;
    }

    public static CustomerService getCustomerService() {
        return customerService != null ? customerService : new NullCustomerService();
    }
}
```

## Conclusion

The Null Object Pattern is essential for eliminating null pointer exceptions and providing meaningful default behavior. It's particularly useful in scenarios where objects might be unavailable or uninitialized, allowing client code to remain clean and robust without extensive null checking.
