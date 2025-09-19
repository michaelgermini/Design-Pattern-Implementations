# Abstract Factory Pattern

## Overview
The Abstract Factory pattern provides an interface for creating families of related objects without specifying their concrete classes. It ensures that created objects are compatible and belong to the same family.

## Intent
- Create families of related objects
- Ensure object compatibility within families
- Encapsulate object creation logic
- Provide a unified interface for creating multiple related objects

## Object Creation Mechanism
The Abstract Factory pattern uses a **family-based instantiation** mechanism:
- **Abstract Factory Interface**: Defines methods for creating related objects
- **Concrete Factories**: Implement the interface for specific families
- **Product Interfaces**: Define interfaces for related product families
- **Concrete Products**: Specific implementations that belong to the same family

## Structure

```java
// Abstract factory interface
public interface AbstractFactory {
    ProductA createProductA();
    ProductB createProductB();
}

// Product interfaces
public interface ProductA {
    void operationA();
}

public interface ProductB {
    void operationB();
}

// Concrete factory
public class ConcreteFactory1 implements AbstractFactory {
    @Override
    public ProductA createProductA() {
        return new ConcreteProductA1();
    }
    
    @Override
    public ProductB createProductB() {
        return new ConcreteProductB1();
    }
}

// Concrete products
public class ConcreteProductA1 implements ProductA {
    @Override
    public void operationA() {
        System.out.println("ConcreteProductA1 operation");
    }
}

public class ConcreteProductB1 implements ProductB {
    @Override
    public void operationB() {
        System.out.println("ConcreteProductB1 operation");
    }
}
```

## Implementation Examples

### GUI Component Factory
```java
// Abstract factory for GUI components
public interface GUIFactory {
    Button createButton();
    Checkbox createCheckbox();
    TextField createTextField();
}

// Product interfaces
public interface Button {
    void render();
    void onClick();
}

public interface Checkbox {
    void render();
    void check();
}

public interface TextField {
    void render();
    void setText(String text);
}

// Windows factory
public class WindowsFactory implements GUIFactory {
    @Override
    public Button createButton() {
        return new WindowsButton();
    }
    
    @Override
    public Checkbox createCheckbox() {
        return new WindowsCheckbox();
    }
    
    @Override
    public TextField createTextField() {
        return new WindowsTextField();
    }
}

// Mac factory
public class MacFactory implements GUIFactory {
    @Override
    public Button createButton() {
        return new MacButton();
    }
    
    @Override
    public Checkbox createCheckbox() {
        return new MacCheckbox();
    }
    
    @Override
    public TextField createTextField() {
        return new MacTextField();
    }
}

// Concrete products
public class WindowsButton implements Button {
    @Override
    public void render() {
        System.out.println("Rendering Windows button");
    }
    
    @Override
    public void onClick() {
        System.out.println("Windows button clicked");
    }
}

public class MacButton implements Button {
    @Override
    public void render() {
        System.out.println("Rendering Mac button");
    }
    
    @Override
    public void onClick() {
        System.out.println("Mac button clicked");
    }
}
```

### Database Connection Factory
```java
// Abstract factory for database connections
public interface DatabaseFactory {
    Connection createConnection();
    Query createQuery();
    Transaction createTransaction();
}

// Product interfaces
public interface Connection {
    void connect();
    void disconnect();
}

public interface Query {
    void execute(String sql);
}

public interface Transaction {
    void begin();
    void commit();
    void rollback();
}

// MySQL factory
public class MySQLFactory implements DatabaseFactory {
    @Override
    public Connection createConnection() {
        return new MySQLConnection();
    }
    
    @Override
    public Query createQuery() {
        return new MySQLQuery();
    }
    
    @Override
    public Transaction createTransaction() {
        return new MySQLTransaction();
    }
}

// PostgreSQL factory
public class PostgreSQLFactory implements DatabaseFactory {
    @Override
    public Connection createConnection() {
        return new PostgreSQLConnection();
    }
    
    @Override
    public Query createQuery() {
        return new PostgreSQLQuery();
    }
    
    @Override
    public Transaction createTransaction() {
        return new PostgreSQLTransaction();
    }
}
```

## Usage Examples

### GUI Application
```java
// Using the abstract factory
public class Application {
    private GUIFactory factory;
    
    public Application(GUIFactory factory) {
        this.factory = factory;
    }
    
    public void createUI() {
        Button button = factory.createButton();
        Checkbox checkbox = factory.createCheckbox();
        TextField textField = factory.createTextField();
        
        button.render();
        checkbox.render();
        textField.render();
    }
}

// Usage
GUIFactory windowsFactory = new WindowsFactory();
Application windowsApp = new Application(windowsFactory);
windowsApp.createUI();

GUIFactory macFactory = new MacFactory();
Application macApp = new Application(macFactory);
macApp.createUI();
```

### Database Operations
```java
// Using database factory
public class DatabaseManager {
    private DatabaseFactory factory;
    
    public DatabaseManager(DatabaseFactory factory) {
        this.factory = factory;
    }
    
    public void performOperations() {
        Connection connection = factory.createConnection();
        Query query = factory.createQuery();
        Transaction transaction = factory.createTransaction();
        
        connection.connect();
        transaction.begin();
        query.execute("SELECT * FROM users");
        transaction.commit();
        connection.disconnect();
    }
}
```

## When to Use

### ✅ Use Abstract Factory When:
- You need to create families of related objects
- You want to ensure object compatibility
- You need to support multiple product families
- You want to hide implementation details
- You need to switch between different product families at runtime

### ❌ Don't Use Abstract Factory When:
- You have only one type of product to create
- You don't need to ensure object compatibility
- You have simple object creation requirements
- You want to avoid the complexity of multiple interfaces

## Benefits
- **Object Compatibility**: Ensures created objects work together
- **Family Consistency**: All objects belong to the same family
- **Extensibility**: Easy to add new product families
- **Encapsulation**: Hides concrete class names from client code
- **Flexibility**: Can switch between families at runtime

## Drawbacks
- **Complexity**: Requires many interfaces and classes
- **Rigidity**: Adding new product types requires changing the factory interface
- **Overhead**: May be overkill for simple scenarios
- **Interface Proliferation**: Can lead to many small interfaces

## Best Practices

### 1. Keep Factories Focused
```java
// Good: Focused on one family
public interface VehicleFactory {
    Engine createEngine();
    Transmission createTransmission();
    Wheels createWheels();
}

// Avoid: Too many responsibilities
public interface GodFactory {
    Engine createEngine();
    Document createDocument();
    User createUser();
    // Too many unrelated products
}
```

### 2. Use Factory Methods Within Abstract Factory
```java
public abstract class AbstractVehicleFactory {
    public abstract Engine createEngine();
    public abstract Transmission createTransmission();
    
    // Template method using factory methods
    public Vehicle createVehicle() {
        Engine engine = createEngine();
        Transmission transmission = createTransmission();
        return new Vehicle(engine, transmission);
    }
}
```

### 3. Handle Creation Errors
```java
public class RobustFactory implements AbstractFactory {
    @Override
    public ProductA createProductA() {
        try {
            return new ConcreteProductA();
        } catch (Exception e) {
            throw new FactoryException("Failed to create ProductA", e);
        }
    }
}
```

## Testing Considerations

### Mocking Abstract Factories
```java
// Testable application with dependency injection
public class TestableApplication {
    private final GUIFactory factory;
    
    public TestableApplication(GUIFactory factory) {
        this.factory = factory;
    }
    
    public void createUI() {
        Button button = factory.createButton();
        button.render();
    }
}

// In tests
@Test
public void testApplication() {
    Button mockButton = mock(Button.class);
    GUIFactory mockFactory = mock(GUIFactory.class);
    when(mockFactory.createButton()).thenReturn(mockButton);
    
    TestableApplication app = new TestableApplication(mockFactory);
    app.createUI();
    
    verify(mockButton).render();
}
```

## Related Patterns
- **Factory Method**: Abstract Factory often uses Factory Methods
- **Builder**: Can be used to create complex objects within factories
- **Prototype**: Alternative for creating objects
- **Singleton**: Factories are often implemented as singletons

## Real-World Examples
- **GUI Frameworks**: Creating platform-specific UI components
- **Database Access**: Creating database-specific connections and queries
- **Game Engines**: Creating different rendering systems
- **Payment Systems**: Creating different payment method handlers
- **Operating Systems**: Creating OS-specific system calls

## Performance Considerations
- **Object Creation**: Standard object allocation overhead
- **Memory Usage**: Multiple objects created per factory call
- **Method Call Overhead**: Minimal for factory method calls
- **Family Switching**: No additional cost for switching families

## Anti-Patterns to Avoid

### 1. Violating Family Consistency
```java
// Don't mix products from different families
public class BadFactory implements AbstractFactory {
    @Override
    public ProductA createProductA() {
        return new WindowsProductA(); // Windows family
    }
    
    @Override
    public ProductB createProductB() {
        return new MacProductB(); // Mac family - inconsistent!
    }
}
```

### 2. Over-Engineering Simple Scenarios
```java
// Don't use Abstract Factory for simple cases
public interface SimpleFactory {
    String createString(); // Too simple for Abstract Factory
}
```

### 3. Breaking the Interface Contract
```java
// Don't return null or throw unexpected exceptions
public class BadFactory implements AbstractFactory {
    @Override
    public ProductA createProductA() {
        return null; // Breaks the contract
    }
}
```

## Advanced Patterns

### Abstract Factory with Registry
```java
public class RegistryAbstractFactory {
    private static final Map<String, AbstractFactory> factories = new HashMap<>();
    
    static {
        factories.put("windows", new WindowsFactory());
        factories.put("mac", new MacFactory());
        factories.put("linux", new LinuxFactory());
    }
    
    public static AbstractFactory getFactory(String type) {
        AbstractFactory factory = factories.get(type);
        if (factory == null) {
            throw new IllegalArgumentException("Unknown factory type: " + type);
        }
        return factory;
    }
}
```

### Abstract Factory with Configuration
```java
public class ConfigurableFactory implements AbstractFactory {
    private final String config;
    
    public ConfigurableFactory(String config) {
        this.config = config;
    }
    
    @Override
    public ProductA createProductA() {
        if ("type1".equals(config)) {
            return new ProductA1();
        } else {
            return new ProductA2();
        }
    }
}
```

## Summary
The Abstract Factory pattern is essential for creating families of related objects while ensuring compatibility and consistency. It's particularly useful in scenarios where you need to support multiple product families and want to ensure that objects from the same family work together seamlessly.
