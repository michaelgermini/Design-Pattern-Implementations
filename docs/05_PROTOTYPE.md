# Prototype Pattern

## Overview
The Prototype pattern creates new objects by cloning an existing object, known as the prototype. This pattern is used when the type of objects to create is determined by a prototypical instance, which is cloned to produce new objects.

## Intent
- Create new objects by cloning existing ones
- Avoid expensive object creation operations
- Reduce subclassing for object creation
- Provide an alternative to inheritance for object creation

## Object Creation Mechanism
The Prototype pattern uses a **cloning-based instantiation** mechanism:
- **Prototype Interface**: Defines the cloning interface
- **Concrete Prototypes**: Implement the cloning mechanism
- **Client**: Requests object creation through cloning
- **Clone Registry**: Manages available prototypes (optional)

## Structure

```java
// Prototype interface
public interface Prototype {
    Prototype clone();
}

// Concrete prototype
public class ConcretePrototype implements Prototype {
    private String property;
    
    public ConcretePrototype(String property) {
        this.property = property;
    }
    
    @Override
    public Prototype clone() {
        return new ConcretePrototype(this.property);
    }
    
    public String getProperty() {
        return property;
    }
    
    public void setProperty(String property) {
        this.property = property;
    }
}

// Client
public class Client {
    public static void main(String[] args) {
        ConcretePrototype prototype = new ConcretePrototype("Original");
        ConcretePrototype clone = (ConcretePrototype) prototype.clone();
        
        System.out.println("Original: " + prototype.getProperty());
        System.out.println("Clone: " + clone.getProperty());
    }
}
```

## Implementation Examples

### Document Prototype System
```java
// Prototype interface
public interface Document extends Cloneable {
    Document clone();
    void setContent(String content);
    String getContent();
    void display();
}

// Concrete document types
public class PDFDocument implements Document {
    private String content;
    private String metadata;
    
    public PDFDocument(String content, String metadata) {
        this.content = content;
        this.metadata = metadata;
    }
    
    @Override
    public Document clone() {
        return new PDFDocument(this.content, this.metadata);
    }
    
    @Override
    public void setContent(String content) {
        this.content = content;
    }
    
    @Override
    public String getContent() {
        return content;
    }
    
    @Override
    public void display() {
        System.out.println("PDF Document: " + content);
        System.out.println("Metadata: " + metadata);
    }
}

public class WordDocument implements Document {
    private String content;
    private String formatting;
    
    public WordDocument(String content, String formatting) {
        this.content = content;
        this.formatting = formatting;
    }
    
    @Override
    public Document clone() {
        return new WordDocument(this.content, this.formatting);
    }
    
    @Override
    public void setContent(String content) {
        this.content = content;
    }
    
    @Override
    public String getContent() {
        return content;
    }
    
    @Override
    public void display() {
        System.out.println("Word Document: " + content);
        System.out.println("Formatting: " + formatting);
    }
}

// Document registry
public class DocumentRegistry {
    private static final Map<String, Document> prototypes = new HashMap<>();
    
    static {
        prototypes.put("pdf", new PDFDocument("", "PDF Metadata"));
        prototypes.put("word", new WordDocument("", "Word Formatting"));
    }
    
    public static Document getDocument(String type) {
        Document prototype = prototypes.get(type);
        if (prototype == null) {
            throw new IllegalArgumentException("Unknown document type: " + type);
        }
        return prototype.clone();
    }
    
    public static void registerDocument(String type, Document prototype) {
        prototypes.put(type, prototype);
    }
}
```

### Game Object Prototype System
```java
// Game object prototype
public abstract class GameObject implements Cloneable {
    protected String name;
    protected int health;
    protected int damage;
    
    public GameObject(String name, int health, int damage) {
        this.name = name;
        this.health = health;
        this.damage = damage;
    }
    
    @Override
    public GameObject clone() {
        try {
            return (GameObject) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Clone not supported", e);
        }
    }
    
    public abstract void attack();
    
    public String getName() { return name; }
    public int getHealth() { return health; }
    public int getDamage() { return damage; }
}

// Concrete game objects
public class Warrior extends GameObject {
    public Warrior(String name, int health, int damage) {
        super(name, health, damage);
    }
    
    @Override
    public void attack() {
        System.out.println(name + " attacks with sword for " + damage + " damage!");
    }
}

public class Mage extends GameObject {
    public Mage(String name, int health, int damage) {
        super(name, health, damage);
    }
    
    @Override
    public void attack() {
        System.out.println(name + " casts fireball for " + damage + " damage!");
    }
}

// Game object factory using prototypes
public class GameObjectFactory {
    private static final Map<String, GameObject> prototypes = new HashMap<>();
    
    static {
        prototypes.put("warrior", new Warrior("Warrior", 100, 20));
        prototypes.put("mage", new Mage("Mage", 60, 40));
    }
    
    public static GameObject createGameObject(String type) {
        GameObject prototype = prototypes.get(type);
        if (prototype == null) {
            throw new IllegalArgumentException("Unknown game object type: " + type);
        }
        return prototype.clone();
    }
}
```

## Usage Examples

### Document Creation
```java
// Using the prototype pattern for document creation
Document pdfTemplate = DocumentRegistry.getDocument("pdf");
pdfTemplate.setContent("This is a PDF document");
pdfTemplate.display();

Document wordTemplate = DocumentRegistry.getDocument("word");
wordTemplate.setContent("This is a Word document");
wordTemplate.display();

// Creating multiple documents from the same prototype
Document pdf1 = DocumentRegistry.getDocument("pdf");
Document pdf2 = DocumentRegistry.getDocument("pdf");
pdf1.setContent("Document 1");
pdf2.setContent("Document 2");
```

### Game Object Creation
```java
// Creating game objects using prototypes
GameObject warrior1 = GameObjectFactory.createGameObject("warrior");
GameObject warrior2 = GameObjectFactory.createGameObject("warrior");
GameObject mage1 = GameObjectFactory.createGameObject("mage");

warrior1.attack();
warrior2.attack();
mage1.attack();
```

## When to Use

### ✅ Use Prototype When:
- You want to avoid expensive object creation operations
- You need to create objects that are similar to existing ones
- You want to reduce subclassing for object creation
- You need to create objects based on runtime conditions
- You want to avoid complex object initialization

### ❌ Don't Use Prototype When:
- You have simple objects that are cheap to create
- You need completely different objects each time
- You want to avoid the complexity of cloning
- You have objects with complex dependencies

## Benefits
- **Performance**: Avoids expensive object creation operations
- **Flexibility**: Can create objects at runtime based on prototypes
- **Reduced Subclassing**: No need for many subclasses
- **Dynamic Object Creation**: Can create objects based on runtime conditions
- **Memory Efficiency**: Can reuse expensive initialization

## Drawbacks
- **Cloning Complexity**: Deep cloning can be complex
- **Object State**: Need to handle object state properly during cloning
- **Circular References**: Can cause issues with circular references
- **Performance Overhead**: Cloning can be expensive for large objects

## Best Practices

### 1. Implement Deep Cloning
```java
public class DeepCloneableObject implements Cloneable {
    private List<String> items;
    
    public DeepCloneableObject(List<String> items) {
        this.items = new ArrayList<>(items);
    }
    
    @Override
    public DeepCloneableObject clone() {
        try {
            DeepCloneableObject clone = (DeepCloneableObject) super.clone();
            // Deep clone the list
            clone.items = new ArrayList<>(this.items);
            return clone;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Clone not supported", e);
        }
    }
}
```

### 2. Use Prototype Registry
```java
public class PrototypeRegistry {
    private static final Map<String, Prototype> registry = new HashMap<>();
    
    public static void register(String key, Prototype prototype) {
        registry.put(key, prototype);
    }
    
    public static Prototype get(String key) {
        Prototype prototype = registry.get(key);
        if (prototype == null) {
            throw new IllegalArgumentException("Prototype not found: " + key);
        }
        return prototype.clone();
    }
}
```

### 3. Handle Immutable Objects
```java
public class ImmutablePrototype {
    private final String value;
    
    public ImmutablePrototype(String value) {
        this.value = value;
    }
    
    public ImmutablePrototype clone() {
        // For immutable objects, cloning is the same as creating new instance
        return new ImmutablePrototype(this.value);
    }
}
```

## Testing Considerations

### Testing Prototypes
```java
@Test
public void testPrototypeCloning() {
    Document original = new PDFDocument("Original content", "Metadata");
    Document clone = original.clone();
    
    // Test that clone is different object
    assertNotSame(original, clone);
    
    // Test that clone has same initial state
    assertEquals(original.getContent(), clone.getContent());
    
    // Test that modifying clone doesn't affect original
    clone.setContent("Modified content");
    assertNotEquals(original.getContent(), clone.getContent());
}
```

## Related Patterns
- **Factory Method**: Can use prototypes to create objects
- **Abstract Factory**: Can use prototypes for object creation
- **Builder**: Can use prototypes as starting points
- **Singleton**: Prototypes are often singletons

## Real-World Examples
- **Document Templates**: Creating documents from templates
- **Game Object Spawning**: Creating game entities from prototypes
- **Database Records**: Creating records from templates
- **Configuration Objects**: Creating config objects from templates
- **UI Components**: Creating UI elements from prototypes

## Performance Considerations
- **Cloning Cost**: Depends on object size and complexity
- **Memory Usage**: Prototypes consume memory
- **Initialization Cost**: One-time cost for prototype creation
- **Registry Lookup**: Minimal cost for prototype retrieval

## Anti-Patterns to Avoid

### 1. Shallow Cloning Complex Objects
```java
// Don't do shallow cloning for objects with references
public class BadPrototype implements Cloneable {
    private List<String> items;
    
    @Override
    public BadPrototype clone() {
        try {
            return (BadPrototype) super.clone(); // Shallow clone!
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }
}
```

### 2. Cloning Expensive Objects Unnecessarily
```java
// Don't clone if creation is cheap
public class SimpleObject {
    private String name;
    
    public SimpleObject clone() {
        return new SimpleObject(name); // Just create new instance
    }
}
```

### 3. Not Handling Circular References
```java
// Don't ignore circular references
public class CircularReference {
    private CircularReference reference;
    
    public CircularReference clone() {
        // This can cause infinite recursion!
        CircularReference clone = new CircularReference();
        clone.reference = this.reference.clone();
        return clone;
    }
}
```

## Advanced Patterns

### Prototype with Customization
```java
public class CustomizablePrototype implements Cloneable {
    private String baseProperty;
    private Map<String, Object> customizations = new HashMap<>();
    
    public CustomizablePrototype customize(String key, Object value) {
        CustomizablePrototype clone = this.clone();
        clone.customizations.put(key, value);
        return clone;
    }
    
    @Override
    public CustomizablePrototype clone() {
        try {
            CustomizablePrototype clone = (CustomizablePrototype) super.clone();
            clone.customizations = new HashMap<>(this.customizations);
            return clone;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }
}
```

### Prototype with Lazy Initialization
```java
public class LazyPrototype implements Cloneable {
    private String expensiveProperty;
    private boolean initialized = false;
    
    private void initialize() {
        if (!initialized) {
            // Expensive initialization
            expensiveProperty = computeExpensiveProperty();
            initialized = true;
        }
    }
    
    @Override
    public LazyPrototype clone() {
        LazyPrototype clone = new LazyPrototype();
        if (initialized) {
            clone.expensiveProperty = this.expensiveProperty;
            clone.initialized = true;
        }
        return clone;
    }
}
```

## Summary
The Prototype pattern is essential for creating objects efficiently by cloning existing instances. It's particularly useful when object creation is expensive or when you need to create objects that are similar to existing ones. The pattern provides flexibility and performance benefits while reducing the need for complex inheritance hierarchies.
