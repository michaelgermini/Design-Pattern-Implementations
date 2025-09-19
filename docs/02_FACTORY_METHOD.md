# Factory Method Pattern

## Overview
The Factory Method pattern defines an interface for creating objects but lets subclasses decide which class to instantiate. It encapsulates object creation logic and promotes loose coupling between the creator and the created objects.

## Intent
- Define an interface for creating objects
- Let subclasses decide which class to instantiate
- Defer instantiation to subclasses
- Encapsulate object creation logic

## Object Creation Mechanism
The Factory Method pattern uses a **delegated instantiation** mechanism:
- **Abstract Creator**: Defines the factory method interface
- **Concrete Creators**: Implement the factory method for specific products
- **Product Interface**: Common interface for all created objects
- **Concrete Products**: Specific implementations created by factory methods

## Structure

```java
// Product interface
public interface Product {
    void operation();
}

// Abstract creator
public abstract class Creator {
    public abstract Product createProduct();
    
    public void someOperation() {
        Product product = createProduct();
        product.operation();
    }
}

// Concrete creator
public class ConcreteCreator extends Creator {
    @Override
    public Product createProduct() {
        return new ConcreteProduct();
    }
}

// Concrete product
public class ConcreteProduct implements Product {
    @Override
    public void operation() {
        System.out.println("ConcreteProduct operation");
    }
}
```

## Implementation Examples

### Basic Factory Method
```java
// Product interface
public interface Vehicle {
    void drive();
}

// Concrete products
public class Car implements Vehicle {
    @Override
    public void drive() {
        System.out.println("Driving a car");
    }
}

public class Motorcycle implements Vehicle {
    @Override
    public void drive() {
        System.out.println("Riding a motorcycle");
    }
}

// Abstract creator
public abstract class VehicleFactory {
    public abstract Vehicle createVehicle();
    
    public void testVehicle() {
        Vehicle vehicle = createVehicle();
        vehicle.drive();
    }
}

// Concrete creators
public class CarFactory extends VehicleFactory {
    @Override
    public Vehicle createVehicle() {
        return new Car();
    }
}

public class MotorcycleFactory extends VehicleFactory {
    @Override
    public Vehicle createVehicle() {
        return new Motorcycle();
    }
}
```

### Parameterized Factory Method
```java
public class DocumentFactory {
    public static Document createDocument(String type) {
        switch (type.toLowerCase()) {
            case "pdf":
                return new PDFDocument();
            case "word":
                return new WordDocument();
            case "excel":
                return new ExcelDocument();
            default:
                throw new IllegalArgumentException("Unknown document type: " + type);
        }
    }
}

public interface Document {
    void open();
    void save();
}

public class PDFDocument implements Document {
    @Override
    public void open() {
        System.out.println("Opening PDF document");
    }
    
    @Override
    public void save() {
        System.out.println("Saving PDF document");
    }
}
```

### Generic Factory Method
```java
public interface Animal {
    void makeSound();
}

public class Dog implements Animal {
    @Override
    public void makeSound() {
        System.out.println("Woof!");
    }
}

public class Cat implements Animal {
    @Override
    public void makeSound() {
        System.out.println("Meow!");
    }
}

public class AnimalFactory {
    public static <T extends Animal> T createAnimal(Class<T> animalClass) {
        try {
            return animalClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("Failed to create animal", e);
        }
    }
}
```

## Usage Examples

### Basic Usage
```java
// Using the factory method
VehicleFactory carFactory = new CarFactory();
Vehicle car = carFactory.createVehicle();
car.drive();

VehicleFactory motorcycleFactory = new MotorcycleFactory();
Vehicle motorcycle = motorcycleFactory.createVehicle();
motorcycle.drive();
```

### Parameterized Usage
```java
// Creating different document types
Document pdfDoc = DocumentFactory.createDocument("pdf");
pdfDoc.open();

Document wordDoc = DocumentFactory.createDocument("word");
wordDoc.save();
```

### Generic Usage
```java
// Creating animals using generic factory
Dog dog = AnimalFactory.createAnimal(Dog.class);
dog.makeSound();

Cat cat = AnimalFactory.createAnimal(Cat.class);
cat.makeSound();
```

## When to Use

### ✅ Use Factory Method When:
- You want to delegate object creation to subclasses
- You have a family of related objects to create
- You want to provide a framework for creating objects
- You need to create objects based on runtime conditions
- You want to avoid tight coupling between creator and products

### ❌ Don't Use Factory Method When:
- You have a simple object creation scenario
- You know exactly which class to instantiate at compile time
- You don't need to vary the creation logic
- You have only one type of product to create

## Benefits
- **Loose Coupling**: Creator doesn't need to know concrete classes
- **Extensibility**: Easy to add new product types
- **Single Responsibility**: Creation logic is separated from business logic
- **Open/Closed Principle**: Open for extension, closed for modification
- **Polymorphism**: Can work with any product that implements the interface

## Drawbacks
- **Complexity**: Adds more classes and interfaces
- **Overhead**: May be overkill for simple object creation
- **Indirection**: Makes code flow less obvious
- **Class Proliferation**: Can lead to many small classes

## Best Practices

### 1. Use Meaningful Names
```java
// Good naming
public class UserFactory {
    public User createAdminUser() { return new AdminUser(); }
    public User createRegularUser() { return new RegularUser(); }
}

// Avoid generic names
public class Factory {
    public Object create() { return new SomeObject(); } // Too generic
}
```

### 2. Handle Creation Errors
```java
public class RobustFactory {
    public static Product createProduct(String type) {
        try {
            switch (type) {
                case "type1": return new Product1();
                case "type2": return new Product2();
                default: throw new IllegalArgumentException("Unknown type: " + type);
            }
        } catch (Exception e) {
            // Log error and return default or throw
            throw new RuntimeException("Failed to create product", e);
        }
    }
}
```

### 3. Use Builder Pattern for Complex Objects
```java
public class ComplexObjectFactory {
    public static ComplexObject createComplexObject() {
        return new ComplexObjectBuilder()
            .setProperty1("value1")
            .setProperty2("value2")
            .build();
    }
}
```

## Testing Considerations

### Mocking Factory Methods
```java
// Testable factory with dependency injection
public class TestableFactory {
    private final ProductCreator creator;
    
    public TestableFactory(ProductCreator creator) {
        this.creator = creator;
    }
    
    public Product createProduct() {
        return creator.create();
    }
}

// In tests
@Test
public void testFactory() {
    Product mockProduct = mock(Product.class);
    ProductCreator mockCreator = () -> mockProduct;
    TestableFactory factory = new TestableFactory(mockCreator);
    
    Product result = factory.createProduct();
    assertSame(mockProduct, result);
}
```

## Related Patterns
- **Abstract Factory**: Creates families of related objects
- **Builder**: Creates complex objects step by step
- **Prototype**: Creates objects by cloning existing ones
- **Template Method**: Defines algorithm skeleton with factory method hooks

## Real-World Examples
- **UI Framework**: Creating different UI components
- **Database Connections**: Creating different database adapters
- **File Handlers**: Creating different file format handlers
- **Payment Processors**: Creating different payment method handlers
- **Game Objects**: Creating different game entities

## Performance Considerations
- **Object Creation**: Minimal overhead for simple objects
- **Memory Usage**: Standard object allocation
- **Method Call Overhead**: Minimal for factory method calls
- **Reflection Cost**: Higher cost when using reflection-based factories

## Anti-Patterns to Avoid

### 1. God Factory
```java
// Don't create a factory that creates everything
public class GodFactory {
    public static Object createAnything(String type) {
        // Creates cars, documents, animals, etc.
        // Too many responsibilities
    }
}
```

### 2. Factory with Complex Logic
```java
// Don't put business logic in factory methods
public class BadFactory {
    public static Product createProduct(String type) {
        Product product = new Product();
        // Don't do business logic here
        product.processBusinessRules(); // Wrong!
        return product;
    }
}
```

### 3. Over-Engineering
```java
// Don't use factory for simple object creation
public class OverEngineeredFactory {
    public static String createString(String value) {
        return new String(value); // Unnecessary complexity
    }
}
```

## Advanced Patterns

### Factory Method with Registry
```java
public class RegistryFactory {
    private static final Map<String, Supplier<Product>> registry = new HashMap<>();
    
    static {
        registry.put("type1", Product1::new);
        registry.put("type2", Product2::new);
    }
    
    public static Product createProduct(String type) {
        Supplier<Product> supplier = registry.get(type);
        if (supplier == null) {
            throw new IllegalArgumentException("Unknown type: " + type);
        }
        return supplier.get();
    }
    
    public static void registerProduct(String type, Supplier<Product> supplier) {
        registry.put(type, supplier);
    }
}
```

### Factory Method with Caching
```java
public class CachedFactory {
    private static final Map<String, Product> cache = new HashMap<>();
    
    public static Product createProduct(String type) {
        return cache.computeIfAbsent(type, k -> {
            switch (k) {
                case "type1": return new Product1();
                case "type2": return new Product2();
                default: throw new IllegalArgumentException("Unknown type: " + k);
            }
        });
    }
}
```

## Summary
The Factory Method pattern is essential for creating flexible and extensible object creation systems. It promotes loose coupling and follows the Open/Closed Principle, making it ideal for frameworks and libraries where you want to allow users to extend functionality without modifying existing code.
