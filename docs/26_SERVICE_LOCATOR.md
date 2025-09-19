# Service Locator Pattern

## Overview

The **Service Locator Pattern** provides a centralized registry for obtaining instances of services. It acts as a central point for locating and managing service dependencies, decoupling service consumers from service implementations.

## Intent

- Provide a centralized registry for service instances
- Decouple service consumers from service implementations
- Enable runtime service resolution and replacement
- Support dependency injection and inversion of control
- Simplify service management in complex applications

## Structure

```
┌─────────────┐    ┌─────────────────┐    ┌─────────────┐
│   Client    │───▶│ ServiceLocator  │───▶│   Service   │
│             │    │                 │    │             │
└─────────────┘    └─────────────────┘    └─────────────┘
                           │
                    ┌─────────────────┐
                    │ ServiceFactory  │
                    └─────────────────┘
```

## Participants

- **ServiceLocator**: Central registry for services
- **Service**: Interface defining service contract
- **ConcreteService**: Implementation of service interface
- **Client**: Uses services through the locator

## Implementation

### Service Interfaces

```java
public interface DatabaseService {
    void connect();
    void disconnect();
    ResultSet executeQuery(String query);
    boolean isConnected();
}

public interface LoggerService {
    void logInfo(String message);
    void logError(String message);
    void logDebug(String message);
    boolean isEnabled();
}

public interface CacheService {
    void put(String key, Object value);
    Object get(String key);
    void remove(String key);
    boolean contains(String key);
    void clear();
}
```

### Service Locator

```java
public class ServiceLocator {
    private static final ServiceLocator instance = new ServiceLocator();
    private final Map<Class<?>, Object> services;
    private final Map<Class<?>, ServiceFactory<?>> factories;

    private ServiceLocator() {
        this.services = new HashMap<>();
        this.factories = new HashMap<>();
        initializeDefaultServices();
    }

    public static ServiceLocator getInstance() {
        return instance;
    }

    // Register a service instance
    public <T> void registerService(Class<T> serviceType, T serviceInstance) {
        services.put(serviceType, serviceInstance);
        System.out.println("Registered service: " + serviceType.getSimpleName());
    }

    // Register a service factory
    public <T> void registerFactory(Class<T> serviceType, ServiceFactory<T> factory) {
        factories.put(serviceType, factory);
        System.out.println("Registered factory for: " + serviceType.getSimpleName());
    }

    // Get a service instance
    @SuppressWarnings("unchecked")
    public <T> T getService(Class<T> serviceType) {
        // First try to get from registered services
        T service = (T) services.get(serviceType);
        if (service != null) {
            return service;
        }

        // Try to create from factory
        ServiceFactory<T> factory = (ServiceFactory<T>) factories.get(serviceType);
        if (factory != null) {
            service = factory.createService();
            services.put(serviceType, service); // Cache the created service
            return service;
        }

        throw new ServiceNotFoundException("Service not found: " + serviceType.getSimpleName());
    }

    // Check if service is available
    public boolean hasService(Class<?> serviceType) {
        return services.containsKey(serviceType) || factories.containsKey(serviceType);
    }

    // Remove a service
    public void unregisterService(Class<?> serviceType) {
        Object removed = services.remove(serviceType);
        if (removed != null) {
            System.out.println("Unregistered service: " + serviceType.getSimpleName());
        }
    }

    private void initializeDefaultServices() {
        // Register default implementations
        registerService(LoggerService.class, new ConsoleLoggerService());
        registerFactory(DatabaseService.class, new DatabaseServiceFactory());
        registerFactory(CacheService.class, new CacheServiceFactory());
    }

    // Get service statistics
    public Map<String, Boolean> getServiceStatus() {
        Map<String, Boolean> status = new HashMap<>();
        for (Class<?> serviceType : services.keySet()) {
            status.put(serviceType.getSimpleName(), true);
        }
        for (Class<?> serviceType : factories.keySet()) {
            if (!services.containsKey(serviceType)) {
                status.put(serviceType.getSimpleName(), false); // Factory available but not instantiated
            }
        }
        return status;
    }
}

public interface ServiceFactory<T> {
    T createService();
}

public class ServiceNotFoundException extends RuntimeException {
    public ServiceNotFoundException(String message) {
        super(message);
    }
}
```

### Service Implementations

```java
public class ConsoleLoggerService implements LoggerService {
    @Override
    public void logInfo(String message) {
        System.out.println("[INFO] " + message);
    }

    @Override
    public void logError(String message) {
        System.err.println("[ERROR] " + message);
    }

    @Override
    public void logDebug(String message) {
        System.out.println("[DEBUG] " + message);
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}

public class DatabaseServiceFactory implements ServiceFactory<DatabaseService> {
    @Override
    public DatabaseService createService() {
        return new MySQLDatabaseService();
    }
}

public class MySQLDatabaseService implements DatabaseService {
    private boolean connected;

    @Override
    public void connect() {
        System.out.println("Connecting to MySQL database...");
        connected = true;
    }

    @Override
    public void disconnect() {
        System.out.println("Disconnecting from MySQL database...");
        connected = false;
    }

    @Override
    public ResultSet executeQuery(String query) {
        if (!connected) {
            throw new IllegalStateException("Not connected to database");
        }
        System.out.println("Executing query: " + query);
        return null; // Placeholder
    }

    @Override
    public boolean isConnected() {
        return connected;
    }
}

public class CacheServiceFactory implements ServiceFactory<CacheService> {
    @Override
    public CacheService createService() {
        return new InMemoryCacheService();
    }
}

public class InMemoryCacheService implements CacheService {
    private final Map<String, Object> cache;

    public InMemoryCacheService() {
        this.cache = new HashMap<>();
    }

    @Override
    public void put(String key, Object value) {
        cache.put(key, value);
        System.out.println("Cached: " + key);
    }

    @Override
    public Object get(String key) {
        Object value = cache.get(key);
        System.out.println("Retrieved from cache: " + key + " = " + value);
        return value;
    }

    @Override
    public void remove(String key) {
        cache.remove(key);
        System.out.println("Removed from cache: " + key);
    }

    @Override
    public boolean contains(String key) {
        return cache.containsKey(key);
    }

    @Override
    public void clear() {
        cache.clear();
        System.out.println("Cache cleared");
    }
}
```

## Use Cases

### 1. Enterprise Application Services

```java
public class ApplicationServices {
    private final ServiceLocator serviceLocator;

    public ApplicationServices() {
        this.serviceLocator = ServiceLocator.getInstance();
        configureServices();
    }

    private void configureServices() {
        // Configure database service
        DatabaseService dbService = new PostgreSQLDatabaseService();
        serviceLocator.registerService(DatabaseService.class, dbService);

        // Configure logger service
        LoggerService loggerService = new FileLoggerService("app.log");
        serviceLocator.registerService(LoggerService.class, loggerService);

        // Configure cache service
        CacheService cacheService = new RedisCacheService();
        serviceLocator.registerService(CacheService.class, cacheService);
    }

    public void processUserRequest(String userId, String request) {
        LoggerService logger = serviceLocator.getService(LoggerService.class);
        CacheService cache = serviceLocator.getService(CacheService.class);
        DatabaseService db = serviceLocator.getService(DatabaseService.class);

        logger.logInfo("Processing request for user: " + userId);

        // Check cache first
        Object cachedResult = cache.get("user_" + userId);
        if (cachedResult != null) {
            logger.logInfo("Returning cached result for user: " + userId);
            return;
        }

        // Query database
        db.connect();
        try {
            // Process request
            Object result = processRequest(request);
            cache.put("user_" + userId, result);
            logger.logInfo("Request processed and cached for user: " + userId);
        } finally {
            db.disconnect();
        }
    }

    private Object processRequest(String request) {
        // Business logic here
        return "Processed: " + request;
    }
}
```

### 2. Plugin Architecture

```java
public interface Plugin {
    String getName();
    String getVersion();
    void initialize();
    void shutdown();
    boolean isCompatible();
}

public class PluginManager {
    private final ServiceLocator serviceLocator;
    private final Map<String, Plugin> loadedPlugins;

    public PluginManager() {
        this.serviceLocator = ServiceLocator.getInstance();
        this.loadedPlugins = new HashMap<>();
    }

    public void loadPlugin(String pluginName) {
        try {
            // Use service locator to get plugin loading service
            PluginLoader loader = serviceLocator.getService(PluginLoader.class);
            Plugin plugin = loader.loadPlugin(pluginName);

            if (plugin.isCompatible()) {
                plugin.initialize();
                loadedPlugins.put(pluginName, plugin);
                System.out.println("Plugin loaded: " + pluginName);
            } else {
                System.out.println("Plugin not compatible: " + pluginName);
            }
        } catch (Exception e) {
            LoggerService logger = serviceLocator.getService(LoggerService.class);
            logger.logError("Failed to load plugin: " + pluginName + " - " + e.getMessage());
        }
    }

    public void unloadPlugin(String pluginName) {
        Plugin plugin = loadedPlugins.get(pluginName);
        if (plugin != null) {
            plugin.shutdown();
            loadedPlugins.remove(pluginName);
            System.out.println("Plugin unloaded: " + pluginName);
        }
    }

    public List<String> getLoadedPlugins() {
        return new ArrayList<>(loadedPlugins.keySet());
    }
}

public interface PluginLoader {
    Plugin loadPlugin(String name) throws Exception;
}

public class FileSystemPluginLoader implements PluginLoader {
    private final String pluginDirectory;

    public FileSystemPluginLoader(String pluginDirectory) {
        this.pluginDirectory = pluginDirectory;
    }

    @Override
    public Plugin loadPlugin(String name) throws Exception {
        // Implementation would load plugin from file system
        // This is a simplified example
        return new SamplePlugin(name, "1.0.0");
    }
}

public class SamplePlugin implements Plugin {
    private final String name;
    private final String version;

    public SamplePlugin(String name, String version) {
        this.name = name;
        this.version = version;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getVersion() {
        return version;
    }

    @Override
    public void initialize() {
        System.out.println("Initializing plugin: " + name);
    }

    @Override
    public void shutdown() {
        System.out.println("Shutting down plugin: " + name);
    }

    @Override
    public boolean isCompatible() {
        return true; // Simplified compatibility check
    }
}
```

### 3. Configuration Management

```java
public interface ConfigurationService {
    String getProperty(String key);
    String getProperty(String key, String defaultValue);
    void setProperty(String key, String value);
    Map<String, String> getAllProperties();
    void loadFromFile(String filename);
    void saveToFile(String filename);
}

public class PropertiesConfigurationService implements ConfigurationService {
    private final Properties properties;

    public PropertiesConfigurationService() {
        this.properties = new Properties();
    }

    @Override
    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    @Override
    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    @Override
    public void setProperty(String key, String value) {
        properties.setProperty(key, value);
    }

    @Override
    public Map<String, String> getAllProperties() {
        Map<String, String> result = new HashMap<>();
        for (String key : properties.stringPropertyNames()) {
            result.put(key, properties.getProperty(key));
        }
        return result;
    }

    @Override
    public void loadFromFile(String filename) {
        try (FileInputStream fis = new FileInputStream(filename)) {
            properties.load(fis);
            System.out.println("Configuration loaded from: " + filename);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load configuration", e);
        }
    }

    @Override
    public void saveToFile(String filename) {
        try (FileOutputStream fos = new FileOutputStream(filename)) {
            properties.store(fos, "Application Configuration");
            System.out.println("Configuration saved to: " + filename);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save configuration", e);
        }
    }
}

public class Application {
    private final ServiceLocator serviceLocator;

    public Application() {
        this.serviceLocator = ServiceLocator.getInstance();

        // Configure services
        ConfigurationService config = new PropertiesConfigurationService();
        config.loadFromFile("application.properties");
        serviceLocator.registerService(ConfigurationService.class, config);

        // Use services
        LoggerService logger = serviceLocator.getService(LoggerService.class);
        logger.logInfo("Application started");

        DatabaseService database = serviceLocator.getService(DatabaseService.class);
        database.connect();
    }

    public void processRequest(String request) {
        LoggerService logger = serviceLocator.getService(LoggerService.class);
        CacheService cache = serviceLocator.getService(CacheService.class);
        ConfigurationService config = serviceLocator.getService(ConfigurationService.class);

        String cacheKey = "request_" + request.hashCode();
        Object cachedResult = cache.get(cacheKey);

        if (cachedResult != null) {
            logger.logInfo("Returning cached result for request");
            return;
        }

        // Process request
        String result = "Processed: " + request;
        cache.put(cacheKey, result);

        logger.logInfo("Request processed: " + request);
    }
}
```

## Advanced Features

### 1. Service Locator with Dependency Injection

```java
public class DependencyInjectionServiceLocator extends ServiceLocator {
    private final Map<Class<?>, List<Class<?>>> dependencies;

    public DependencyInjectionServiceLocator() {
        this.dependencies = new HashMap<>();
        initializeDependencies();
    }

    private void initializeDependencies() {
        // Define service dependencies
        dependencies.put(DatabaseService.class, Arrays.asList(ConfigurationService.class));
        dependencies.put(CacheService.class, Arrays.asList(ConfigurationService.class));
        dependencies.put(LoggerService.class, Arrays.asList(ConfigurationService.class));
    }

    @Override
    public <T> T getService(Class<T> serviceType) {
        // Inject dependencies before returning service
        T service = super.getService(serviceType);
        injectDependencies(service);
        return service;
    }

    private <T> void injectDependencies(T service) {
        List<Class<?>> deps = dependencies.get(service.getClass());
        if (deps != null) {
            for (Class<?> depType : deps) {
                Object dependency = getService(depType);
                // Use reflection to inject dependency
                injectDependency(service, depType, dependency);
            }
        }
    }

    private <T> void injectDependency(T service, Class<?> depType, Object dependency) {
        // Simplified dependency injection using reflection
        try {
            for (java.lang.reflect.Field field : service.getClass().getDeclaredFields()) {
                if (field.getType().equals(depType)) {
                    field.setAccessible(true);
                    field.set(service, dependency);
                    break;
                }
            }
        } catch (Exception e) {
            // Handle injection errors
            System.err.println("Failed to inject dependency: " + e.getMessage());
        }
    }
}
```

### 2. Service Locator with Caching

```java
public class CachedServiceLocator extends ServiceLocator {
    private final Map<String, Object> cache;
    private final Map<String, Long> cacheTimestamps;
    private final long cacheTimeout; // milliseconds

    public CachedServiceLocator(long cacheTimeout) {
        this.cache = new HashMap<>();
        this.cacheTimestamps = new HashMap<>();
        this.cacheTimeout = cacheTimeout;
    }

    @Override
    public <T> T getService(Class<T> serviceType) {
        String key = serviceType.getName();

        // Check cache first
        if (isCached(key)) {
            @SuppressWarnings("unchecked")
            T cachedService = (T) cache.get(key);
            if (cachedService != null) {
                return cachedService;
            }
        }

        // Get fresh service
        T service = super.getService(serviceType);

        // Cache the service
        cache.put(key, service);
        cacheTimestamps.put(key, System.currentTimeMillis());

        return service;
    }

    private boolean isCached(String key) {
        Long timestamp = cacheTimestamps.get(key);
        if (timestamp == null) {
            return false;
        }

        long age = System.currentTimeMillis() - timestamp;
        return age < cacheTimeout;
    }

    public void clearCache() {
        cache.clear();
        cacheTimestamps.clear();
        System.out.println("Service cache cleared");
    }

    public void clearCache(Class<?> serviceType) {
        String key = serviceType.getName();
        cache.remove(key);
        cacheTimestamps.remove(key);
        System.out.println("Cache cleared for: " + serviceType.getSimpleName());
    }
}
```

### 3. Service Locator with Monitoring

```java
public class MonitoredServiceLocator extends ServiceLocator {
    private final Map<Class<?>, ServiceMetrics> metrics;

    public MonitoredServiceLocator() {
        this.metrics = new HashMap<>();
    }

    @Override
    public <T> T getService(Class<T> serviceType) {
        long startTime = System.nanoTime();
        try {
            T service = super.getService(serviceType);

            // Record metrics
            long endTime = System.nanoTime();
            long duration = (endTime - startTime) / 1000000; // Convert to milliseconds

            ServiceMetrics metric = metrics.computeIfAbsent(serviceType, k -> new ServiceMetrics());
            metric.recordAccess(duration);

            return service;
        } catch (Exception e) {
            ServiceMetrics metric = metrics.computeIfAbsent(serviceType, k -> new ServiceMetrics());
            metric.recordError();

            throw e;
        }
    }

    public ServiceMetrics getMetrics(Class<?> serviceType) {
        return metrics.get(serviceType);
    }

    public Map<Class<?>, ServiceMetrics> getAllMetrics() {
        return new HashMap<>(metrics);
    }

    public void printMetricsReport() {
        System.out.println("=== Service Locator Metrics Report ===");
        for (Map.Entry<Class<?>, ServiceMetrics> entry : metrics.entrySet()) {
            System.out.println(entry.getKey().getSimpleName() + ": " + entry.getValue());
        }
    }
}

public class ServiceMetrics {
    private long accessCount;
    private long totalAccessTime;
    private long errorCount;
    private long lastAccessTime;

    public synchronized void recordAccess(long duration) {
        accessCount++;
        totalAccessTime += duration;
        lastAccessTime = System.currentTimeMillis();
    }

    public synchronized void recordError() {
        errorCount++;
    }

    public long getAccessCount() {
        return accessCount;
    }

    public double getAverageAccessTime() {
        return accessCount > 0 ? (double) totalAccessTime / accessCount : 0;
    }

    public long getErrorCount() {
        return errorCount;
    }

    public long getLastAccessTime() {
        return lastAccessTime;
    }

    @Override
    public String toString() {
        return String.format("Accesses: %d, Avg Time: %.2fms, Errors: %d",
                           accessCount, getAverageAccessTime(), errorCount);
    }
}
```

## Benefits

1. **Decoupling**: Separates service consumers from implementations
2. **Centralized Management**: Single point for service management
3. **Flexibility**: Easy to swap service implementations
4. **Testing**: Easy to mock services for testing
5. **Performance**: Can cache service instances
6. **Monitoring**: Can track service usage and performance

## Drawbacks

1. **Global State**: Can become a global state container
2. **Tight Coupling**: Clients depend on service locator
3. **Testing Complexity**: Can make unit testing harder
4. **Hidden Dependencies**: Dependencies are not explicit
5. **Performance Overhead**: Lookup overhead for each service

## Related Patterns

- **Dependency Injection**: Alternative approach to dependency management
- **Singleton**: Service locator is often a singleton
- **Factory Method**: Can be used to create services
- **Registry**: Similar concept but more general

## Best Practices

1. **Use Interfaces**: Always program to interfaces
2. **Document Services**: Clearly document available services
3. **Handle Errors**: Provide meaningful error handling
4. **Monitor Usage**: Track service usage patterns
5. **Consider Alternatives**: Evaluate if dependency injection is better

## Example: Web Application Framework

```java
public class WebApplication {
    private final ServiceLocator serviceLocator;

    public WebApplication() {
        this.serviceLocator = ServiceLocator.getInstance();
        initializeServices();
    }

    private void initializeServices() {
        // Register core services
        serviceLocator.registerService(SessionManager.class, new HttpSessionManager());
        serviceLocator.registerService(TemplateEngine.class, new FreemarkerTemplateEngine());
        serviceLocator.registerService(DatabaseConnection.class, new PooledDatabaseConnection());

        // Register factories for on-demand services
        serviceLocator.registerFactory(UserService.class, () -> new DatabaseUserService(
            serviceLocator.getService(DatabaseConnection.class)
        ));

        serviceLocator.registerFactory(EmailService.class, () -> {
            ConfigurationService config = serviceLocator.getService(ConfigurationService.class);
            return new SMTPEmailService(
                config.getProperty("smtp.host"),
                config.getProperty("smtp.port")
            );
        });
    }

    public void handleRequest(HttpRequest request, HttpResponse response) {
        LoggerService logger = serviceLocator.getService(LoggerService.class);
        SessionManager session = serviceLocator.getService(SessionManager.class);
        TemplateEngine template = serviceLocator.getService(TemplateEngine.class);

        logger.logInfo("Handling request: " + request.getPath());

        // Get user-specific services
        UserService userService = serviceLocator.getService(UserService.class);

        // Process request
        String userId = session.getUserId(request);
        User user = userService.getUserById(userId);

        if (user != null) {
            // Render user dashboard
            Map<String, Object> model = new HashMap<>();
            model.put("user", user);
            model.put("recentActivity", userService.getRecentActivity(userId));

            String html = template.render("dashboard.ftl", model);
            response.write(html);
        } else {
            // Redirect to login
            response.redirect("/login");
        }
    }
}

// Service interfaces (simplified)
public interface SessionManager {
    String getUserId(HttpRequest request);
    void setUserId(HttpRequest request, HttpResponse response, String userId);
}

public interface TemplateEngine {
    String render(String templateName, Map<String, Object> model);
}

public interface DatabaseConnection {
    void executeQuery(String sql);
    // Other database methods
}

public interface UserService {
    User getUserById(String userId);
    List<Activity> getRecentActivity(String userId);
}

public interface EmailService {
    void sendEmail(String to, String subject, String body);
}
```

## Conclusion

The Service Locator Pattern provides a clean way to manage service dependencies in applications. It's particularly useful in scenarios where you need to decouple service consumers from implementations and want centralized service management. However, it should be used judiciously as it can introduce tight coupling to the locator itself.
