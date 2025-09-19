# Implementation Guide - Design Patterns

## Overview

This guide provides detailed implementation instructions for all design patterns in this project, including step-by-step explanations, best practices, and common pitfalls to avoid.

## Table of Contents

1. [Getting Started](#getting-started)
2. [Creational Patterns](#creational-patterns)
3. [Structural Patterns](#structural-patterns)
4. [Behavioral Patterns](#behavioral-patterns)
5. [Testing Patterns](#testing-patterns)
6. [Performance Considerations](#performance-considerations)
7. [Common Mistakes](#common-mistakes)

## Getting Started

### Prerequisites

- Java 8 or higher
- Apache Maven 3.6+
- Basic understanding of Object-Oriented Programming

### Project Structure

```
src/main/java/ch/hearc/patterns/
├── creation/          # Creational patterns
├── structural/        # Structural patterns
├── behavioral/        # Behavioral patterns
└── examples/          # Pattern demonstrations
```

### Building the Project

```bash
# Clean and compile
mvn clean compile

# Run specific pattern
java -cp "target/classes" ch.hearc.patterns.Main singleton

# Run all patterns
java -cp "target/classes" ch.hearc.patterns.Main all
```

## Creational Patterns

### 1. Singleton Pattern

**Purpose**: Ensure a class has only one instance and provide global access to it.

**Implementation Steps**:

1. **Make constructor private**
   ```java
   private Singleton() {
       // Prevent instantiation
   }
   ```

2. **Create static instance variable**
   ```java
   private static volatile Singleton instance;
   ```

3. **Implement thread-safe getInstance method**
   ```java
   public static Singleton getInstance() {
       if (instance == null) {
           synchronized (Singleton.class) {
               if (instance == null) {
                   instance = new Singleton();
               }
           }
       }
       return instance;
   }
   ```

**Best Practices**:
- Use `volatile` keyword for thread safety
- Implement double-checked locking
- Consider enum-based singleton for simplicity
- Add reset method for testing

**Common Mistakes**:
- Not making constructor private
- Not handling thread safety
- Creating multiple instances through reflection

### 2. Factory Method Pattern

**Purpose**: Define an interface for creating objects, but let subclasses decide which class to instantiate.

**Implementation Steps**:

1. **Define Product interface**
   ```java
   interface Product {
       void operation();
       String getName();
   }
   ```

2. **Create concrete products**
   ```java
   class ConcreteProductA implements Product {
       @Override
       public void operation() {
           // Implementation
       }
   }
   ```

3. **Define Creator interface**
   ```java
   interface Creator {
       Product createProduct();
       void useProduct();
   }
   ```

4. **Implement concrete creators**
   ```java
   class ConcreteCreatorA implements Creator {
       @Override
       public Product createProduct() {
           return new ConcreteProductA();
       }
   }
   ```

**Best Practices**:
- Keep product creation logic in subclasses
- Use parameterized factory methods when needed
- Consider using generics for type safety

### 3. Abstract Factory Pattern

**Purpose**: Create families of related objects without specifying their concrete classes.

**Implementation Steps**:

1. **Define abstract products**
   ```java
   interface Button { void paint(); }
   interface Checkbox { void paint(); }
   ```

2. **Create concrete products**
   ```java
   class WindowsButton implements Button {
       public void paint() { /* Windows style */ }
   }
   ```

3. **Define abstract factory**
   ```java
   interface GUIFactory {
       Button createButton();
       Checkbox createCheckbox();
   }
   ```

4. **Implement concrete factories**
   ```java
   class WindowsFactory implements GUIFactory {
       public Button createButton() { return new WindowsButton(); }
       public Checkbox createCheckbox() { return new WindowsCheckbox(); }
   }
   ```

### 4. Builder Pattern

**Purpose**: Construct complex objects step by step.

**Implementation Steps**:

1. **Define the product**
   ```java
   class Computer {
       private String cpu, ram, storage;
       // Setters and toString
   }
   ```

2. **Create builder interface**
   ```java
   interface ComputerBuilder {
       ComputerBuilder cpu(String cpu);
       ComputerBuilder ram(String ram);
       Computer build();
   }
   ```

3. **Implement concrete builders**
   ```java
   class GamingComputerBuilder implements ComputerBuilder {
       private Computer computer = new Computer();
       
       public ComputerBuilder cpu(String cpu) {
           computer.setCpu(cpu);
           return this;
       }
       
       public Computer build() {
           return computer;
       }
   }
   ```

**Best Practices**:
- Use method chaining for fluent API
- Validate parameters in build method
- Consider using Director class for common configurations

### 5. Prototype Pattern

**Purpose**: Create new objects by cloning an existing object.

**Implementation Steps**:

1. **Implement Cloneable interface**
   ```java
   class Document implements Cloneable {
       private String content;
       
       public Document clone() {
           try {
               return (Document) super.clone();
           } catch (CloneNotSupportedException e) {
               throw new RuntimeException(e);
           }
       }
   }
   ```

2. **Create prototype registry**
   ```java
   class DocumentRegistry {
       private Map<String, Document> prototypes = new HashMap<>();
       
       public void addPrototype(String key, Document doc) {
           prototypes.put(key, doc);
       }
       
       public Document getPrototype(String key) {
           return prototypes.get(key).clone();
       }
   }
   ```

## Structural Patterns

### 1. Adapter Pattern

**Purpose**: Allow incompatible interfaces to work together.

**Implementation Steps**:

1. **Define target interface**
   ```java
   interface Target {
       void request();
   }
   ```

2. **Identify incompatible interface**
   ```java
   interface Adaptee {
       void specificRequest();
   }
   ```

3. **Create adapter**
   ```java
   class Adapter implements Target {
       private Adaptee adaptee;
       
       public Adapter(Adaptee adaptee) {
           this.adaptee = adaptee;
       }
       
       public void request() {
           adaptee.specificRequest();
       }
   }
   ```

### 2. Decorator Pattern

**Purpose**: Add new functionality to objects dynamically.

**Implementation Steps**:

1. **Define component interface**
   ```java
   interface Coffee {
       double getCost();
       String getDescription();
   }
   ```

2. **Create concrete component**
   ```java
   class SimpleCoffee implements Coffee {
       public double getCost() { return 1.0; }
       public String getDescription() { return "Simple coffee"; }
   }
   ```

3. **Create decorator base class**
   ```java
   abstract class CoffeeDecorator implements Coffee {
       protected Coffee coffee;
       
       public CoffeeDecorator(Coffee coffee) {
           this.coffee = coffee;
       }
       
       public double getCost() { return coffee.getCost(); }
       public String getDescription() { return coffee.getDescription(); }
   }
   ```

4. **Implement concrete decorators**
   ```java
   class MilkDecorator extends CoffeeDecorator {
       public MilkDecorator(Coffee coffee) { super(coffee); }
       
       public double getCost() { return super.getCost() + 0.5; }
       public String getDescription() { return super.getDescription() + ", milk"; }
   }
   ```

## Behavioral Patterns

### 1. Observer Pattern

**Purpose**: Define a one-to-many dependency between objects.

**Implementation Steps**:

1. **Define Observer interface**
   ```java
   interface Observer {
       void update(String message);
       String getName();
   }
   ```

2. **Define Subject interface**
   ```java
   interface Subject {
       void attach(Observer observer);
       void detach(Observer observer);
       void notifyObservers(String message);
   }
   ```

3. **Implement concrete subject**
   ```java
   class ConcreteSubject implements Subject {
       private List<Observer> observers = new ArrayList<>();
       
       public void attach(Observer observer) {
           if (!observers.contains(observer)) {
               observers.add(observer);
           }
       }
       
       public void notifyObservers(String message) {
           for (Observer observer : observers) {
               observer.update(message);
           }
       }
   }
   ```

### 2. Strategy Pattern

**Purpose**: Define a family of algorithms and make them interchangeable.

**Implementation Steps**:

1. **Define strategy interface**
   ```java
   interface PaymentStrategy {
       void pay(int amount);
       String getStrategyName();
   }
   ```

2. **Implement concrete strategies**
   ```java
   class CreditCardPayment implements PaymentStrategy {
       private String cardNumber;
       
       public void pay(int amount) {
           System.out.println("Payment of " + amount + "€ by credit card");
       }
   }
   ```

3. **Create context class**
   ```java
   class ShoppingCart {
       private PaymentStrategy paymentStrategy;
       
       public void setPaymentStrategy(PaymentStrategy strategy) {
           this.paymentStrategy = strategy;
       }
       
       public void checkout(int amount) {
           paymentStrategy.pay(amount);
       }
   }
   ```

### 3. Command Pattern

**Purpose**: Encapsulate a request as an object.

**Implementation Steps**:

1. **Define command interface**
   ```java
   interface Command {
       void execute();
       void undo();
       String getDescription();
   }
   ```

2. **Create concrete commands**
   ```java
   class LightOnCommand implements Command {
       private Light light;
       
       public LightOnCommand(Light light) {
           this.light = light;
       }
       
       public void execute() {
           light.turnOn();
       }
       
       public void undo() {
           light.turnOff();
       }
   }
   ```

3. **Create invoker**
   ```java
   class RemoteControl {
       private Command[] commands = new Command[7];
       
       public void setCommand(int slot, Command command) {
           commands[slot] = command;
       }
       
       public void pressButton(int slot) {
           if (commands[slot] != null) {
               commands[slot].execute();
           }
       }
   }
   ```

### 4. State Pattern

**Purpose**: Allow an object to alter its behavior when its internal state changes.

**Implementation Steps**:

1. **Define state interface**
   ```java
   interface VendingMachineState {
       void insertCoin();
       void selectProduct();
       void dispense();
       String getStateName();
   }
   ```

2. **Implement concrete states**
   ```java
   class IdleState implements VendingMachineState {
       private VendingMachine machine;
       
       public IdleState(VendingMachine machine) {
           this.machine = machine;
       }
       
       public void insertCoin() {
           machine.setState(machine.getHasCoinState());
       }
   }
   ```

3. **Create context class**
   ```java
   class VendingMachine {
       private VendingMachineState currentState;
       
       public void insertCoin() {
           currentState.insertCoin();
       }
       
       public void setState(VendingMachineState state) {
           this.currentState = state;
       }
   }
   ```

### 5. Template Method Pattern

**Purpose**: Define the skeleton of an algorithm, deferring some steps to subclasses.

**Implementation Steps**:

1. **Create abstract class with template method**
   ```java
   abstract class DataMiner {
       public final void mine(String path) {
           String data = extractData(path);
           String parsedData = parseData(data);
           String analysis = analyzeData(parsedData);
           sendReport(analysis);
       }
       
       protected abstract String extractData(String path);
       protected abstract String parseData(String data);
       protected abstract String analyzeData(String data);
       
       protected void sendReport(String analysis) {
           System.out.println("Sending report: " + analysis);
       }
   }
   ```

2. **Implement concrete subclasses**
   ```java
   class PDFDataMiner extends DataMiner {
       protected String extractData(String path) {
           return "PDF data content";
       }
       
       protected String parseData(String data) {
           return "Parsed PDF data";
       }
       
       protected String analyzeData(String data) {
           return "PDF analysis result";
       }
   }
   ```

## Testing Patterns

### Unit Testing Guidelines

1. **Test each pattern in isolation**
2. **Mock dependencies when necessary**
3. **Test edge cases and error conditions**
4. **Verify thread safety for singleton patterns**

### Example Test Structure

```java
@Test
public void testSingletonInstance() {
    Singleton instance1 = Singleton.getInstance();
    Singleton instance2 = Singleton.getInstance();
    
    assertSame(instance1, instance2);
    assertEquals(instance1.hashCode(), instance2.hashCode());
}
```

## Performance Considerations

### Memory Usage

- **Singleton**: Minimal memory footprint
- **Factory**: Slight overhead for object creation
- **Builder**: Additional objects for construction
- **Decorator**: Object composition overhead

### Thread Safety

- **Singleton**: Requires careful implementation
- **Observer**: Consider concurrent modification
- **State**: State transitions must be atomic

### Optimization Tips

1. **Lazy initialization** for expensive objects
2. **Object pooling** for frequently created objects
3. **Caching** for computed results
4. **Immutable objects** where possible

## Common Mistakes

### 1. Singleton Anti-patterns

```java
// ❌ Wrong: Not thread-safe
public static Singleton getInstance() {
    if (instance == null) {
        instance = new Singleton();
    }
    return instance;
}

// ✅ Correct: Thread-safe with double-checked locking
public static Singleton getInstance() {
    if (instance == null) {
        synchronized (Singleton.class) {
            if (instance == null) {
                instance = new Singleton();
            }
        }
    }
    return instance;
}
```

### 2. Factory Method Misuse

```java
// ❌ Wrong: Factory method in wrong place
class Product {
    public static Product createProduct() {
        return new Product();
    }
}

// ✅ Correct: Factory method in creator
interface Creator {
    Product createProduct();
}
```

### 3. Observer Memory Leaks

```java
// ❌ Wrong: Observers not properly removed
class Subject {
    private List<Observer> observers = new ArrayList<>();
    
    public void addObserver(Observer observer) {
        observers.add(observer);
    }
    // Missing removeObserver method
}

// ✅ Correct: Proper observer management
class Subject {
    private List<Observer> observers = new ArrayList<>();
    
    public void addObserver(Observer observer) {
        observers.add(observer);
    }
    
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }
}
```

## Conclusion

This implementation guide provides a solid foundation for understanding and implementing design patterns. Remember to:

1. **Choose the right pattern** for your specific use case
2. **Follow best practices** to avoid common pitfalls
3. **Test thoroughly** to ensure correctness
4. **Consider performance** implications
5. **Document your decisions** for future maintenance

For more detailed examples and advanced usage, refer to the individual pattern documentation files in the `docs/` directory.
