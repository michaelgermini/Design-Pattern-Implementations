# Builder Pattern

## Overview
The Builder pattern constructs complex objects step by step. It allows you to produce different types and representations of an object using the same construction code. The pattern is particularly useful when an object has many optional parameters or requires a complex initialization process.

## Intent
- Construct complex objects step by step
- Allow different representations of the same construction process
- Provide a fluent interface for object creation
- Separate object construction from its representation

## Object Creation Mechanism
The Builder pattern uses a **step-by-step construction** mechanism:
- **Builder Interface**: Defines methods for building parts of the object
- **Concrete Builder**: Implements the building steps for a specific representation
- **Director**: Orchestrates the construction process (optional)
- **Product**: The complex object being built
- **Fluent Interface**: Method chaining for readable construction code

## Structure

```java
// Product class
public class Product {
    private String partA;
    private String partB;
    private String partC;
    
    public void setPartA(String partA) { this.partA = partA; }
    public void setPartB(String partB) { this.partB = partB; }
    public void setPartC(String partC) { this.partC = partC; }
    
    @Override
    public String toString() {
        return "Product{partA='" + partA + "', partB='" + partB + "', partC='" + partC + "'}";
    }
}

// Abstract builder
public abstract class Builder {
    protected Product product = new Product();
    
    public abstract void buildPartA();
    public abstract void buildPartB();
    public abstract void buildPartC();
    
    public Product getResult() {
        return product;
    }
}

// Concrete builder
public class ConcreteBuilder extends Builder {
    @Override
    public void buildPartA() {
        product.setPartA("Part A");
    }
    
    @Override
    public void buildPartB() {
        product.setPartB("Part B");
    }
    
    @Override
    public void buildPartC() {
        product.setPartC("Part C");
    }
}

// Director (optional)
public class Director {
    private Builder builder;
    
    public void setBuilder(Builder builder) {
        this.builder = builder;
    }
    
    public Product construct() {
        builder.buildPartA();
        builder.buildPartB();
        builder.buildPartC();
        return builder.getResult();
    }
}
```

## Implementation Examples

### Computer Builder
```java
// Product class
public class Computer {
    private String cpu;
    private String ram;
    private String storage;
    private String gpu;
    private String motherboard;
    
    // Constructor, getters, setters...
    
    @Override
    public String toString() {
        return String.format("Computer{cpu='%s', ram='%s', storage='%s', gpu='%s', motherboard='%s'}", 
                           cpu, ram, storage, gpu, motherboard);
    }
}

// Builder interface
public interface ComputerBuilder {
    ComputerBuilder setCpu(String cpu);
    ComputerBuilder setRam(String ram);
    ComputerBuilder setStorage(String storage);
    ComputerBuilder setGpu(String gpu);
    ComputerBuilder setMotherboard(String motherboard);
    Computer build();
}

// Concrete builder
public class GamingComputerBuilder implements ComputerBuilder {
    private Computer computer = new Computer();
    
    @Override
    public ComputerBuilder setCpu(String cpu) {
        computer.setCpu(cpu);
        return this;
    }
    
    @Override
    public ComputerBuilder setRam(String ram) {
        computer.setRam(ram);
        return this;
    }
    
    @Override
    public ComputerBuilder setStorage(String storage) {
        computer.setStorage(storage);
        return this;
    }
    
    @Override
    public ComputerBuilder setGpu(String gpu) {
        computer.setGpu(gpu);
        return this;
    }
    
    @Override
    public ComputerBuilder setMotherboard(String motherboard) {
        computer.setMotherboard(motherboard);
        return this;
    }
    
    @Override
    public Computer build() {
        // Validation
        if (computer.getCpu() == null) {
            throw new IllegalStateException("CPU is required");
        }
        if (computer.getRam() == null) {
            throw new IllegalStateException("RAM is required");
        }
        return computer;
    }
}

// Office computer builder
public class OfficeComputerBuilder implements ComputerBuilder {
    private Computer computer = new Computer();
    
    @Override
    public ComputerBuilder setCpu(String cpu) {
        computer.setCpu(cpu);
        return this;
    }
    
    @Override
    public ComputerBuilder setRam(String ram) {
        computer.setRam(ram);
        return this;
    }
    
    @Override
    public ComputerBuilder setStorage(String storage) {
        computer.setStorage(storage);
        return this;
    }
    
    @Override
    public ComputerBuilder setGpu(String gpu) {
        computer.setGpu(gpu);
        return this;
    }
    
    @Override
    public ComputerBuilder setMotherboard(String motherboard) {
        computer.setMotherboard(motherboard);
        return this;
    }
    
    @Override
    public Computer build() {
        // Set defaults for office computer
        if (computer.getGpu() == null) {
            computer.setGpu("Integrated Graphics");
        }
        return computer;
    }
}
```

### Pizza Builder
```java
// Product class
public class Pizza {
    private String size;
    private String crust;
    private List<String> toppings = new ArrayList<>();
    private boolean extraCheese;
    private boolean extraSauce;
    
    public void addTopping(String topping) {
        toppings.add(topping);
    }
    
    @Override
    public String toString() {
        return String.format("Pizza{size='%s', crust='%s', toppings=%s, extraCheese=%s, extraSauce=%s}", 
                           size, crust, toppings, extraCheese, extraSauce);
    }
}

// Builder with fluent interface
public class PizzaBuilder {
    private Pizza pizza = new Pizza();
    
    public PizzaBuilder size(String size) {
        pizza.setSize(size);
        return this;
    }
    
    public PizzaBuilder crust(String crust) {
        pizza.setCrust(crust);
        return this;
    }
    
    public PizzaBuilder addTopping(String topping) {
        pizza.addTopping(topping);
        return this;
    }
    
    public PizzaBuilder extraCheese() {
        pizza.setExtraCheese(true);
        return this;
    }
    
    public PizzaBuilder extraSauce() {
        pizza.setExtraSauce(true);
        return this;
    }
    
    public Pizza build() {
        // Validation
        if (pizza.getSize() == null) {
            throw new IllegalStateException("Size is required");
        }
        if (pizza.getCrust() == null) {
            throw new IllegalStateException("Crust is required");
        }
        return pizza;
    }
}
```

## Usage Examples

### Computer Construction
```java
// Using the builder pattern
ComputerBuilder gamingBuilder = new GamingComputerBuilder();
Computer gamingComputer = gamingBuilder
    .setCpu("Intel i7-12700K")
    .setRam("32GB DDR4")
    .setStorage("1TB NVMe SSD")
    .setGpu("RTX 4080")
    .setMotherboard("ASUS ROG Z690")
    .build();

ComputerBuilder officeBuilder = new OfficeComputerBuilder();
Computer officeComputer = officeBuilder
    .setCpu("Intel i5-12400")
    .setRam("16GB DDR4")
    .setStorage("512GB SSD")
    .setMotherboard("MSI B660")
    .build();

System.out.println("Gaming Computer: " + gamingComputer);
System.out.println("Office Computer: " + officeComputer);
```

### Pizza Construction
```java
// Using the fluent builder interface
Pizza margherita = new PizzaBuilder()
    .size("Medium")
    .crust("Thin")
    .addTopping("Mozzarella")
    .addTopping("Tomato")
    .addTopping("Basil")
    .build();

Pizza pepperoni = new PizzaBuilder()
    .size("Large")
    .crust("Thick")
    .addTopping("Pepperoni")
    .addTopping("Mozzarella")
    .extraCheese()
    .build();
```

## When to Use

### ✅ Use Builder When:
- You need to create complex objects with many optional parameters
- You want to provide a fluent interface for object creation
- You need to create different representations of the same object
- You want to ensure object immutability after construction
- You need to validate object state during construction

### ❌ Don't Use Builder When:
- You have simple objects with few parameters
- You don't need different object representations
- You want to avoid the complexity of multiple classes
- You need to create objects frequently with the same configuration

## Benefits
- **Fluent Interface**: Readable and expressive object creation
- **Parameter Validation**: Can validate parameters during construction
- **Immutability**: Can create immutable objects
- **Flexibility**: Easy to add new construction steps
- **Reusability**: Builders can be reused for different configurations

## Drawbacks
- **Complexity**: Requires multiple classes and interfaces
- **Overhead**: May be overkill for simple objects
- **Memory Usage**: Builders hold state during construction
- **Learning Curve**: Fluent interfaces can be confusing for beginners

## Best Practices

### 1. Use Fluent Interface
```java
// Good: Fluent interface
public class GoodBuilder {
    public GoodBuilder setProperty1(String value) {
        // Set property
        return this;
    }
    
    public GoodBuilder setProperty2(String value) {
        // Set property
        return this;
    }
}

// Usage
new GoodBuilder()
    .setProperty1("value1")
    .setProperty2("value2")
    .build();
```

### 2. Validate in build() Method
```java
public class ValidatedBuilder {
    public Product build() {
        // Validate required fields
        if (property1 == null) {
            throw new IllegalStateException("Property1 is required");
        }
        
        // Create and return the product
        return new Product(property1, property2);
    }
}
```

### 3. Use Static Factory Methods
```java
public class ProductBuilder {
    public static ProductBuilder create() {
        return new ProductBuilder();
    }
    
    public static ProductBuilder createWithDefaults() {
        return new ProductBuilder()
            .setProperty1("default1")
            .setProperty2("default2");
    }
}
```

## Testing Considerations

### Testing Builders
```java
@Test
public void testBuilder() {
    Product product = new ProductBuilder()
        .setProperty1("value1")
        .setProperty2("value2")
        .build();
    
    assertEquals("value1", product.getProperty1());
    assertEquals("value2", product.getProperty2());
}

@Test
public void testBuilderValidation() {
    assertThrows(IllegalStateException.class, () -> {
        new ProductBuilder()
            .setProperty2("value2")
            .build(); // Missing required property1
    });
}
```

## Related Patterns
- **Factory Method**: Can be used to create builders
- **Abstract Factory**: Can use builders to create complex objects
- **Prototype**: Alternative for creating objects
- **Template Method**: Can define construction algorithm

## Real-World Examples
- **Database Query Builders**: Building complex SQL queries
- **HTTP Request Builders**: Building HTTP requests with headers and body
- **Configuration Builders**: Building application configurations
- **UI Component Builders**: Building complex UI components
- **Game Object Builders**: Building game entities with many properties

## Performance Considerations
- **Object Creation**: Standard object allocation
- **Memory Usage**: Builders hold state during construction
- **Method Call Overhead**: Minimal for fluent interface calls
- **Validation Cost**: Validation adds some overhead during build

## Anti-Patterns to Avoid

### 1. Over-Engineering Simple Objects
```java
// Don't use builder for simple objects
public class SimpleObjectBuilder {
    public SimpleObjectBuilder setName(String name) {
        // Too simple for builder pattern
        return this;
    }
}
```

### 2. Breaking Fluent Interface
```java
// Don't break the fluent interface
public class BadBuilder {
    public void setProperty(String value) {
        // Returns void instead of this
    }
}
```

### 3. Complex Validation Logic
```java
// Don't put complex business logic in builders
public class ComplexBuilder {
    public Product build() {
        // Don't do complex business logic here
        product.processBusinessRules(); // Wrong!
        return product;
    }
}
```

## Advanced Patterns

### Builder with Director
```java
public class ComputerDirector {
    public Computer buildGamingComputer(ComputerBuilder builder) {
        return builder
            .setCpu("Intel i7")
            .setRam("32GB")
            .setGpu("RTX 4080")
            .build();
    }
    
    public Computer buildOfficeComputer(ComputerBuilder builder) {
        return builder
            .setCpu("Intel i5")
            .setRam("16GB")
            .build();
    }
}
```

### Builder with Defaults
```java
public class SmartBuilder {
    private String property1 = "default1";
    private String property2 = "default2";
    
    public SmartBuilder setProperty1(String value) {
        this.property1 = value != null ? value : "default1";
        return this;
    }
    
    public SmartBuilder setProperty2(String value) {
        this.property2 = value != null ? value : "default2";
        return this;
    }
}
```

## Summary
The Builder pattern is essential for creating complex objects with many optional parameters. It provides a clean, fluent interface for object construction while allowing for validation and different object representations. The pattern is particularly useful when you need to create objects with many optional parameters or want to ensure object immutability.
