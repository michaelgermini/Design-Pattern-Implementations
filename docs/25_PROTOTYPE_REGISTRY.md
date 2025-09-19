# Prototype Registry Pattern

## Overview

The **Prototype Registry Pattern** extends the Prototype Pattern by providing a central registry for managing and accessing prototype objects. This pattern combines the Prototype Pattern with a registry/repository for storing and retrieving prototype instances.

## Intent

- Provide a central registry for prototype objects
- Enable easy access and management of prototypes
- Support dynamic prototype registration and retrieval
- Allow cloning of registered prototypes by name or key
- Centralize prototype management in complex systems

## Structure

```
┌─────────────┐    ┌─────────────────┐    ┌─────────────┐
│   Client    │───▶│ Prototype       │◀───│   Registry  │
│             │    │   Registry      │    │             │
└─────────────┘    └─────────────────┘    └─────────────┘
                           │                       │
                    ┌─────────────────┐    ┌─────────────────┐
                    │  ConcreteProto  │    │ Prototype      │
                    │     type        │    │   Factory      │
                    └─────────────────┘    └─────────────────┘
```

## Participants

- **PrototypeRegistry**: Manages the collection of prototype objects
- **Prototype**: Defines the interface for cloning objects
- **ConcretePrototype**: Implements the Prototype interface
- **Client**: Uses the registry to obtain cloned objects

## Implementation

### Prototype Interface

```java
public interface Prototype extends Cloneable {
    Prototype clone();
    String getType();
}
```

### Concrete Prototypes

```java
public class DocumentPrototype implements Prototype {
    private String title;
    private String content;
    private String author;
    private List<String> tags;

    public DocumentPrototype(String title, String content, String author) {
        this.title = title;
        this.content = content;
        this.author = author;
        this.tags = new ArrayList<>();
    }

    @Override
    public Prototype clone() {
        try {
            DocumentPrototype cloned = (DocumentPrototype) super.clone();
            cloned.tags = new ArrayList<>(this.tags); // Deep copy mutable fields
            return cloned;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Clone not supported", e);
        }
    }

    @Override
    public String getType() {
        return "DOCUMENT";
    }

    // Getters and setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public List<String> getTags() { return tags; }
    public void addTag(String tag) { this.tags.add(tag); }
}

public class ShapePrototype implements Prototype {
    private String name;
    private String color;
    private int width;
    private int height;

    public ShapePrototype(String name, String color, int width, int height) {
        this.name = name;
        this.color = color;
        this.width = width;
        this.height = height;
    }

    @Override
    public Prototype clone() {
        try {
            return (ShapePrototype) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Clone not supported", e);
        }
    }

    @Override
    public String getType() {
        return "SHAPE";
    }

    // Getters and setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public int getWidth() { return width; }
    public void setWidth(int width) { this.width = width; }

    public int getHeight() { return height; }
    public void setHeight(int height) { this.height = height; }
}
```

### Prototype Registry

```java
public class PrototypeRegistry {
    private Map<String, Prototype> prototypes;

    public PrototypeRegistry() {
        this.prototypes = new HashMap<>();
    }

    // Register a prototype with a key
    public void registerPrototype(String key, Prototype prototype) {
        prototypes.put(key, prototype);
        System.out.println("Registered prototype: " + key + " (" + prototype.getType() + ")");
    }

    // Get a cloned instance of a registered prototype
    public Prototype getPrototype(String key) {
        Prototype prototype = prototypes.get(key);
        if (prototype == null) {
            throw new IllegalArgumentException("Prototype not found: " + key);
        }
        return prototype.clone();
    }

    // Check if a prototype is registered
    public boolean hasPrototype(String key) {
        return prototypes.containsKey(key);
    }

    // Get all registered prototype keys
    public Set<String> getRegisteredKeys() {
        return new HashSet<>(prototypes.keySet());
    }

    // Get prototypes by type
    public List<Prototype> getPrototypesByType(String type) {
        return prototypes.values().stream()
                        .filter(p -> type.equals(p.getType()))
                        .collect(Collectors.toList());
    }

    // Remove a prototype
    public Prototype unregisterPrototype(String key) {
        Prototype removed = prototypes.remove(key);
        if (removed != null) {
            System.out.println("Unregistered prototype: " + key);
        }
        return removed;
    }

    // Clear all prototypes
    public void clear() {
        prototypes.clear();
        System.out.println("Cleared all prototypes");
    }

    // Get registry statistics
    public int size() {
        return prototypes.size();
    }

    public Map<String, Integer> getStatistics() {
        Map<String, Integer> stats = new HashMap<>();
        for (Prototype prototype : prototypes.values()) {
            stats.merge(prototype.getType(), 1, Integer::sum);
        }
        return stats;
    }
}
```

### Advanced Registry Features

```java
public class AdvancedPrototypeRegistry extends PrototypeRegistry {
    private Map<String, Integer> usageCount;
    private Map<String, Long> lastAccessed;

    public AdvancedPrototypeRegistry() {
        this.usageCount = new HashMap<>();
        this.lastAccessed = new HashMap<>();
    }

    @Override
    public Prototype getPrototype(String key) {
        Prototype prototype = super.getPrototype(key);

        // Track usage statistics
        usageCount.merge(key, 1, Integer::sum);
        lastAccessed.put(key, System.currentTimeMillis());

        return prototype;
    }

    public int getUsageCount(String key) {
        return usageCount.getOrDefault(key, 0);
    }

    public long getLastAccessed(String key) {
        return lastAccessed.getOrDefault(key, 0L);
    }

    public List<String> getMostUsedPrototypes(int limit) {
        return usageCount.entrySet().stream()
                        .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                        .limit(limit)
                        .map(Map.Entry::getKey)
                        .collect(Collectors.toList());
    }

    public List<String> getLeastRecentlyUsed(int limit) {
        return lastAccessed.entrySet().stream()
                          .sorted(Map.Entry.comparingByValue())
                          .limit(limit)
                          .map(Map.Entry::getKey)
                          .collect(Collectors.toList());
    }
}
```

## Use Cases

### 1. Document Template System

```java
public class DocumentTemplateRegistry {
    private PrototypeRegistry registry;

    public DocumentTemplateRegistry() {
        this.registry = new PrototypeRegistry();
        initializeTemplates();
    }

    private void initializeTemplates() {
        // Register common document templates
        DocumentPrototype resume = new DocumentPrototype(
            "Resume Template", "Professional resume content", "HR Department");
        resume.addTag("professional");
        resume.addTag("career");
        registry.registerPrototype("resume", resume);

        DocumentPrototype report = new DocumentPrototype(
            "Report Template", "Business report content", "Management");
        report.addTag("business");
        report.addTag("analysis");
        registry.registerPrototype("report", report);

        DocumentPrototype newsletter = new DocumentPrototype(
            "Newsletter Template", "Company newsletter content", "Marketing");
        newsletter.addTag("marketing");
        newsletter.addTag("communication");
        registry.registerPrototype("newsletter", newsletter);
    }

    public DocumentPrototype createDocument(String templateKey) {
        return (DocumentPrototype) registry.getPrototype(templateKey);
    }

    public void addCustomTemplate(String key, DocumentPrototype template) {
        registry.registerPrototype(key, template);
    }

    public List<DocumentPrototype> getTemplatesByTag(String tag) {
        return registry.getRegisteredKeys().stream()
                      .map(this::createDocument)
                      .filter(doc -> doc.getTags().contains(tag))
                      .collect(Collectors.toList());
    }
}
```

### 2. Game Object Factory

```java
public class GameObjectRegistry {
    private PrototypeRegistry registry;

    public GameObjectRegistry() {
        this.registry = new PrototypeRegistry();
        initializeGameObjects();
    }

    private void initializeGameObjects() {
        // Register basic game object templates
        ShapePrototype player = new ShapePrototype("Player", "blue", 20, 20);
        registry.registerPrototype("player", player);

        ShapePrototype enemy = new ShapePrototype("Enemy", "red", 15, 15);
        registry.registerPrototype("enemy", enemy);

        ShapePrototype bullet = new ShapePrototype("Bullet", "yellow", 5, 10);
        registry.registerPrototype("bullet", bullet);

        ShapePrototype powerup = new ShapePrototype("PowerUp", "green", 12, 12);
        registry.registerPrototype("powerup", powerup);
    }

    public ShapePrototype createGameObject(String type) {
        return (ShapePrototype) registry.getPrototype(type);
    }

    public void registerCustomObject(String key, ShapePrototype object) {
        registry.registerPrototype(key, object);
    }

    public List<ShapePrototype> getAllGameObjects() {
        return registry.getRegisteredKeys().stream()
                      .map(this::createGameObject)
                      .collect(Collectors.toList());
    }
}
```

### 3. Configuration Object Registry

```java
public class ConfigurationRegistry {
    private PrototypeRegistry registry;
    private Map<String, Object> defaultValues;

    public ConfigurationRegistry() {
        this.registry = new PrototypeRegistry();
        this.defaultValues = new HashMap<>();
        initializeConfigurations();
    }

    private void initializeConfigurations() {
        // Register configuration templates
        MapConfiguration dbConfig = new MapConfiguration();
        dbConfig.setProperty("host", "localhost");
        dbConfig.setProperty("port", 3306);
        dbConfig.setProperty("database", "myapp");
        registry.registerPrototype("database", dbConfig);

        MapConfiguration cacheConfig = new MapConfiguration();
        cacheConfig.setProperty("ttl", 3600);
        cacheConfig.setProperty("maxSize", 1000);
        registry.registerPrototype("cache", cacheConfig);

        MapConfiguration logConfig = new MapConfiguration();
        logConfig.setProperty("level", "INFO");
        logConfig.setProperty("file", "application.log");
        registry.registerPrototype("logging", logConfig);
    }

    public Configuration getConfiguration(String key) {
        return (Configuration) registry.getPrototype(key);
    }

    public void setDefaultValue(String key, Object value) {
        defaultValues.put(key, value);
    }

    public Object getDefaultValue(String key) {
        return defaultValues.get(key);
    }
}

public interface Configuration extends Prototype {
    void setProperty(String key, Object value);
    Object getProperty(String key);
    Map<String, Object> getAllProperties();
}

public class MapConfiguration implements Configuration {
    private Map<String, Object> properties;

    public MapConfiguration() {
        this.properties = new HashMap<>();
    }

    @Override
    public void setProperty(String key, Object value) {
        properties.put(key, value);
    }

    @Override
    public Object getProperty(String key) {
        return properties.get(key);
    }

    @Override
    public Map<String, Object> getAllProperties() {
        return new HashMap<>(properties);
    }

    @Override
    public Configuration clone() {
        try {
            MapConfiguration cloned = (MapConfiguration) super.clone();
            cloned.properties = new HashMap<>(this.properties);
            return cloned;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Clone not supported", e);
        }
    }

    @Override
    public String getType() {
        return "CONFIGURATION";
    }
}
```

## Advanced Features

### 1. Lazy Loading Registry

```java
public class LazyPrototypeRegistry extends PrototypeRegistry {
    private Map<String, Supplier<Prototype>> lazyPrototypes;

    public LazyPrototypeRegistry() {
        this.lazyPrototypes = new HashMap<>();
    }

    public void registerLazyPrototype(String key, Supplier<Prototype> supplier) {
        lazyPrototypes.put(key, supplier);
    }

    @Override
    public Prototype getPrototype(String key) {
        // First check if it's already loaded
        if (hasPrototype(key)) {
            return super.getPrototype(key);
        }

        // Try to load lazily
        Supplier<Prototype> supplier = lazyPrototypes.get(key);
        if (supplier != null) {
            Prototype prototype = supplier.get();
            registerPrototype(key, prototype);
            lazyPrototypes.remove(key); // Remove from lazy map
            return prototype.clone();
        }

        throw new IllegalArgumentException("Prototype not found: " + key);
    }
}
```

### 2. Prototype Registry with Metadata

```java
public class MetadataPrototypeRegistry extends PrototypeRegistry {
    private Map<String, PrototypeMetadata> metadata;

    public MetadataPrototypeRegistry() {
        this.metadata = new HashMap<>();
    }

    @Override
    public void registerPrototype(String key, Prototype prototype) {
        super.registerPrototype(key, prototype);
        metadata.put(key, new PrototypeMetadata(
            prototype.getType(),
            System.currentTimeMillis(),
            Thread.currentThread().getName()
        ));
    }

    public PrototypeMetadata getMetadata(String key) {
        return metadata.get(key);
    }

    public List<String> getPrototypesByCreator(String creator) {
        return metadata.entrySet().stream()
                      .filter(entry -> creator.equals(entry.getValue().getCreator()))
                      .map(Map.Entry::getKey)
                      .collect(Collectors.toList());
    }

    public List<String> getRecentlyRegistered(int limit) {
        return metadata.entrySet().stream()
                      .sorted(Map.Entry.<String, PrototypeMetadata>comparingByValue(
                          Comparator.comparing(PrototypeMetadata::getRegistrationTime).reversed()))
                      .limit(limit)
                      .map(Map.Entry::getKey)
                      .collect(Collectors.toList());
    }
}

public class PrototypeMetadata {
    private String type;
    private long registrationTime;
    private String creator;

    public PrototypeMetadata(String type, long registrationTime, String creator) {
        this.type = type;
        this.registrationTime = registrationTime;
        this.creator = creator;
    }

    public String getType() { return type; }
    public long getRegistrationTime() { return registrationTime; }
    public String getCreator() { return creator; }
}
```

### 3. Thread-Safe Registry

```java
public class ThreadSafePrototypeRegistry extends PrototypeRegistry {
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    @Override
    public void registerPrototype(String key, Prototype prototype) {
        lock.writeLock().lock();
        try {
            super.registerPrototype(key, prototype);
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public Prototype getPrototype(String key) {
        lock.readLock().lock();
        try {
            return super.getPrototype(key);
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public boolean hasPrototype(String key) {
        lock.readLock().lock();
        try {
            return super.hasPrototype(key);
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public Set<String> getRegisteredKeys() {
        lock.readLock().lock();
        try {
            return super.getRegisteredKeys();
        } finally {
            lock.readLock().unlock();
        }
    }
}
```

## Benefits

1. **Centralized Management**: Single point of control for all prototypes
2. **Dynamic Registration**: Add/remove prototypes at runtime
3. **Type Safety**: Registry can enforce type constraints
4. **Performance**: Avoid repeated object creation
5. **Flexibility**: Easy to extend with new prototype types
6. **Maintainability**: Clear separation of concerns

## Drawbacks

1. **Complexity**: Additional layer of abstraction
2. **Memory Usage**: Stores all prototype instances
3. **Synchronization**: Thread safety considerations
4. **Key Management**: Need to manage unique keys
5. **Initialization**: Need to initialize registry properly

## Related Patterns

- **Prototype**: Base pattern for object cloning
- **Factory Method**: Can be combined with registry
- **Singleton**: Registry is often a singleton
- **Abstract Factory**: Registry can manage factories

## Best Practices

1. **Use Meaningful Keys**: Choose descriptive, unique keys
2. **Document Prototypes**: Clearly document what each prototype does
3. **Handle Errors**: Provide meaningful error messages
4. **Monitor Usage**: Track prototype usage statistics
5. **Thread Safety**: Ensure thread safety when needed

## Example: GUI Component Factory

```java
public class GUIComponentRegistry {
    private PrototypeRegistry registry;

    public GUIComponentRegistry() {
        this.registry = new PrototypeRegistry();
        initializeComponents();
    }

    private void initializeComponents() {
        // Register basic GUI component templates
        ButtonPrototype button = new ButtonPrototype("Button", 100, 30);
        button.setText("Click me");
        registry.registerPrototype("button", button);

        TextFieldPrototype textField = new TextFieldPrototype("TextField", 200, 25);
        textField.setPlaceholder("Enter text...");
        registry.registerPrototype("textfield", textField);

        LabelPrototype label = new LabelPrototype("Label", 150, 20);
        label.setText("Label Text");
        registry.registerPrototype("label", label);

        CheckboxPrototype checkbox = new CheckboxPrototype("Checkbox", 20, 20);
        checkbox.setChecked(false);
        registry.registerPrototype("checkbox", checkbox);
    }

    public GUIComponent createComponent(String type) {
        return (GUIComponent) registry.getPrototype(type);
    }

    public void registerCustomComponent(String key, GUIComponent component) {
        registry.registerPrototype(key, component);
    }

    public List<String> getAvailableComponents() {
        return new ArrayList<>(registry.getRegisteredKeys());
    }
}

public interface GUIComponent extends Prototype {
    void setPosition(int x, int y);
    void setSize(int width, int height);
    void setVisible(boolean visible);
    void render();
}

public abstract class AbstractGUIComponent implements GUIComponent {
    protected String id;
    protected int x, y;
    protected int width, height;
    protected boolean visible;

    public AbstractGUIComponent(String id, int width, int height) {
        this.id = id;
        this.width = width;
        this.height = height;
        this.visible = true;
    }

    @Override
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public void setSize(int width, int height) {
        this.width = width;
        this.height = height;
    }

    @Override
    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    @Override
    public GUIComponent clone() {
        try {
            return (GUIComponent) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Clone not supported", e);
        }
    }
}

public class ButtonPrototype extends AbstractGUIComponent {
    private String text;

    public ButtonPrototype(String id, int width, int height) {
        super(id, width, height);
        this.text = "";
    }

    public void setText(String text) {
        this.text = text;
    }

    @Override
    public void render() {
        System.out.println("Rendering button: " + text + " at (" + x + "," + y + ")");
    }

    @Override
    public String getType() {
        return "BUTTON";
    }
}
```

## Conclusion

The Prototype Registry Pattern provides a powerful way to manage prototype objects centrally, enabling efficient object creation and management in complex systems. It's particularly useful in applications that need to create many similar objects or manage complex object hierarchies.
