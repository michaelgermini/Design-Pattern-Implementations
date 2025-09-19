# Design Patterns Tutorial

## Overview

This tutorial provides a step-by-step approach to learning and implementing design patterns. It's designed for developers who want to understand patterns through practical examples and hands-on exercises.

## Table of Contents

1. [Getting Started](#getting-started)
2. [Understanding Patterns](#understanding-patterns)
3. [Creational Patterns Tutorial](#creational-patterns-tutorial)
4. [Structural Patterns Tutorial](#structural-patterns-tutorial)
5. [Behavioral Patterns Tutorial](#behavioral-patterns-tutorial)
6. [Advanced Concepts](#advanced-concepts)
7. [Practice Exercises](#practice-exercises)

## Getting Started

### Prerequisites

Before starting this tutorial, you should have:

- Basic knowledge of Java programming
- Understanding of Object-Oriented Programming concepts
- Familiarity with interfaces, abstract classes, and inheritance
- Java 8 or higher installed
- Apache Maven installed

### Setting Up Your Environment

1. **Clone or download the project**
   ```bash
   git clone <repository-url>
   cd design-patterns-project
   ```

2. **Verify your setup**
   ```bash
   mvn clean compile
   java -cp "target/classes" ch.hearc.patterns.Main
   ```

3. **Explore the project structure**
   ```
   src/main/java/ch/hearc/patterns/
   ├── creation/          # Creational patterns
   ├── structural/        # Structural patterns
   ├── behavioral/        # Behavioral patterns
   └── examples/          # Pattern demonstrations
   ```

## Understanding Patterns

### What Are Design Patterns?

Design patterns are proven solutions to common software design problems. They provide:

- **Reusable solutions** to recurring problems
- **Best practices** for object-oriented design
- **Common vocabulary** for developers
- **Documentation** of design decisions

### Pattern Categories

1. **Creational Patterns**: Deal with object creation mechanisms
2. **Structural Patterns**: Deal with object composition and relationships
3. **Behavioral Patterns**: Deal with communication between objects

### Learning Approach

1. **Understand the problem** the pattern solves
2. **Study the structure** and participants
3. **Implement the pattern** step by step
4. **Practice with examples** and variations
5. **Apply in real scenarios**

## Creational Patterns Tutorial

### Tutorial 1: Singleton Pattern

#### Step 1: Understand the Problem

**Problem**: You need to ensure that a class has only one instance and provide global access to it.

**Examples**:
- Database connection
- Logger configuration
- Application settings

#### Step 2: Design the Solution

```java
// Basic structure
public class Singleton {
    private static Singleton instance;
    private Singleton() {} // Private constructor
    
    public static Singleton getInstance() {
        if (instance == null) {
            instance = new Singleton();
        }
        return instance;
    }
}
```

#### Step 3: Implement Thread Safety

```java
public class ThreadSafeSingleton {
    private static volatile ThreadSafeSingleton instance;
    
    private ThreadSafeSingleton() {}
    
    public static ThreadSafeSingleton getInstance() {
        if (instance == null) {
            synchronized (ThreadSafeSingleton.class) {
                if (instance == null) {
                    instance = new ThreadSafeSingleton();
                }
            }
        }
        return instance;
    }
}
```

#### Step 4: Test Your Implementation

```java
public class SingletonTest {
    public static void main(String[] args) {
        // Test singleton behavior
        Singleton instance1 = Singleton.getInstance();
        Singleton instance2 = Singleton.getInstance();
        
        System.out.println("Same instance: " + (instance1 == instance2));
        System.out.println("Hash codes: " + instance1.hashCode() + " == " + instance2.hashCode());
    }
}
```

#### Exercise 1.1: Logger Singleton

Create a thread-safe logger singleton that can:
- Log messages with different levels (INFO, WARNING, ERROR)
- Write to console and file
- Include timestamps

**Solution**:
```java
public class Logger {
    private static volatile Logger instance;
    private PrintWriter fileWriter;
    
    private Logger() {
        try {
            fileWriter = new PrintWriter(new FileWriter("app.log", true));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static Logger getInstance() {
        if (instance == null) {
            synchronized (Logger.class) {
                if (instance == null) {
                    instance = new Logger();
                }
            }
        }
        return instance;
    }
    
    public void log(String level, String message) {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        String logEntry = String.format("[%s] %s: %s", timestamp, level, message);
        
        System.out.println(logEntry);
        if (fileWriter != null) {
            fileWriter.println(logEntry);
            fileWriter.flush();
        }
    }
    
    public void info(String message) { log("INFO", message); }
    public void warning(String message) { log("WARNING", message); }
    public void error(String message) { log("ERROR", message); }
}
```

### Tutorial 2: Factory Method Pattern

#### Step 1: Understand the Problem

**Problem**: You need to create objects without specifying their exact classes.

**Examples**:
- Creating different types of documents
- Creating different types of vehicles
- Creating different types of connections

#### Step 2: Design the Solution

```java
// Product interface
interface Product {
    void operation();
    String getName();
}

// Creator interface
interface Creator {
    Product createProduct();
    void useProduct();
}

// Concrete products
class ConcreteProductA implements Product {
    public void operation() { System.out.println("Product A operation"); }
    public String getName() { return "Product A"; }
}

class ConcreteProductB implements Product {
    public void operation() { System.out.println("Product B operation"); }
    public String getName() { return "Product B"; }
}

// Concrete creators
class ConcreteCreatorA implements Creator {
    public Product createProduct() { return new ConcreteProductA(); }
    public void useProduct() {
        Product product = createProduct();
        System.out.println("Using: " + product.getName());
        product.operation();
    }
}

class ConcreteCreatorB implements Creator {
    public Product createProduct() { return new ConcreteProductB(); }
    public void useProduct() {
        Product product = createProduct();
        System.out.println("Using: " + product.getName());
        product.operation();
    }
}
```

#### Step 3: Test Your Implementation

```java
public class FactoryMethodTest {
    public static void main(String[] args) {
        Creator creatorA = new ConcreteCreatorA();
        Creator creatorB = new ConcreteCreatorB();
        
        creatorA.useProduct();
        creatorB.useProduct();
    }
}
```

#### Exercise 2.1: Document Factory

Create a factory method for different types of documents (PDF, Word, Text) with:
- Different creation logic for each document type
- Document-specific operations (save, print, convert)

**Solution**:
```java
// Document interface
interface Document {
    void save();
    void print();
    void convert(String format);
    String getType();
}

// Concrete documents
class PDFDocument implements Document {
    public void save() { System.out.println("Saving PDF document"); }
    public void print() { System.out.println("Printing PDF document"); }
    public void convert(String format) { System.out.println("Converting PDF to " + format); }
    public String getType() { return "PDF"; }
}

class WordDocument implements Document {
    public void save() { System.out.println("Saving Word document"); }
    public void print() { System.out.println("Printing Word document"); }
    public void convert(String format) { System.out.println("Converting Word to " + format); }
    public String getType() { return "Word"; }
}

// Document creator
interface DocumentCreator {
    Document createDocument();
    void processDocument();
}

class PDFCreator implements DocumentCreator {
    public Document createDocument() { return new PDFDocument(); }
    public void processDocument() {
        Document doc = createDocument();
        doc.save();
        doc.print();
    }
}

class WordCreator implements DocumentCreator {
    public Document createDocument() { return new WordDocument(); }
    public void processDocument() {
        Document doc = createDocument();
        doc.save();
        doc.convert("PDF");
    }
}
```

### Tutorial 3: Builder Pattern

#### Step 1: Understand the Problem

**Problem**: You need to construct complex objects step by step.

**Examples**:
- Building SQL queries
- Creating configuration objects
- Constructing complex data structures

#### Step 2: Design the Solution

```java
// Product to build
class Computer {
    private String cpu, ram, storage, gpu;
    
    public void setCpu(String cpu) { this.cpu = cpu; }
    public void setRam(String ram) { this.ram = ram; }
    public void setStorage(String storage) { this.storage = storage; }
    public void setGpu(String gpu) { this.gpu = gpu; }
    
    @Override
    public String toString() {
        return String.format("Computer{cpu='%s', ram='%s', storage='%s', gpu='%s'}", 
                           cpu, ram, storage, gpu);
    }
}

// Builder interface
interface ComputerBuilder {
    ComputerBuilder cpu(String cpu);
    ComputerBuilder ram(String ram);
    ComputerBuilder storage(String storage);
    ComputerBuilder gpu(String gpu);
    Computer build();
}

// Concrete builder
class GamingComputerBuilder implements ComputerBuilder {
    private Computer computer = new Computer();
    
    public ComputerBuilder cpu(String cpu) {
        computer.setCpu(cpu);
        return this;
    }
    
    public ComputerBuilder ram(String ram) {
        computer.setRam(ram);
        return this;
    }
    
    public ComputerBuilder storage(String storage) {
        computer.setStorage(storage);
        return this;
    }
    
    public ComputerBuilder gpu(String gpu) {
        computer.setGpu(gpu);
        return this;
    }
    
    public Computer build() {
        return computer;
    }
}
```

#### Step 3: Test Your Implementation

```java
public class BuilderTest {
    public static void main(String[] args) {
        ComputerBuilder builder = new GamingComputerBuilder();
        
        Computer computer = builder
            .cpu("Intel i9-12900K")
            .ram("32GB DDR5")
            .storage("2TB NVMe SSD")
            .gpu("RTX 4090")
            .build();
            
        System.out.println(computer);
    }
}
```

#### Exercise 3.1: SQL Query Builder

Create a builder for SQL queries with:
- SELECT, FROM, WHERE, ORDER BY clauses
- Parameter binding
- Query validation

**Solution**:
```java
class SQLQuery {
    private StringBuilder query = new StringBuilder();
    private List<Object> parameters = new ArrayList<>();
    
    public void addClause(String clause) {
        query.append(clause).append(" ");
    }
    
    public void addParameter(Object param) {
        parameters.add(param);
    }
    
    public String getQuery() { return query.toString().trim(); }
    public List<Object> getParameters() { return parameters; }
}

class SQLQueryBuilder {
    private SQLQuery query = new SQLQuery();
    
    public SQLQueryBuilder select(String... columns) {
        String cols = String.join(", ", columns);
        query.addClause("SELECT " + cols);
        return this;
    }
    
    public SQLQueryBuilder from(String table) {
        query.addClause("FROM " + table);
        return this;
    }
    
    public SQLQueryBuilder where(String condition, Object... params) {
        query.addClause("WHERE " + condition);
        for (Object param : params) {
            query.addParameter(param);
        }
        return this;
    }
    
    public SQLQueryBuilder orderBy(String column, String direction) {
        query.addClause("ORDER BY " + column + " " + direction);
        return this;
    }
    
    public SQLQuery build() {
        return query;
    }
}

// Usage
SQLQuery query = new SQLQueryBuilder()
    .select("id", "name", "email")
    .from("users")
    .where("age > ? AND active = ?", 18, true)
    .orderBy("name", "ASC")
    .build();
```

## Structural Patterns Tutorial

### Tutorial 4: Adapter Pattern

#### Step 1: Understand the Problem

**Problem**: You need to make incompatible interfaces work together.

**Examples**:
- Integrating third-party libraries
- Legacy system integration
- API version compatibility

#### Step 2: Design the Solution

```java
// Target interface (what client expects)
interface PaymentProcessor {
    void processPayment(double amount);
    String getProcessorName();
}

// Existing interface (incompatible)
interface LegacyPaymentSystem {
    void pay(String currency, int amountInCents);
    String getSystemName();
}

// Adapter
class PaymentAdapter implements PaymentProcessor {
    private LegacyPaymentSystem legacySystem;
    
    public PaymentAdapter(LegacyPaymentSystem legacySystem) {
        this.legacySystem = legacySystem;
    }
    
    public void processPayment(double amount) {
        // Convert double to cents and call legacy system
        int amountInCents = (int) (amount * 100);
        legacySystem.pay("USD", amountInCents);
    }
    
    public String getProcessorName() {
        return "Adapter for " + legacySystem.getSystemName();
    }
}
```

#### Exercise 4.1: File System Adapter

Create an adapter that makes different file systems (local, FTP, cloud) work with a common interface.

### Tutorial 5: Decorator Pattern

#### Step 1: Understand the Problem

**Problem**: You need to add functionality to objects dynamically.

**Examples**:
- I/O streams in Java
- GUI component styling
- Middleware systems

#### Step 2: Design the Solution

```java
// Component interface
interface Coffee {
    double getCost();
    String getDescription();
}

// Concrete component
class SimpleCoffee implements Coffee {
    public double getCost() { return 1.0; }
    public String getDescription() { return "Simple coffee"; }
}

// Decorator base class
abstract class CoffeeDecorator implements Coffee {
    protected Coffee coffee;
    
    public CoffeeDecorator(Coffee coffee) {
        this.coffee = coffee;
    }
    
    public double getCost() { return coffee.getCost(); }
    public String getDescription() { return coffee.getDescription(); }
}

// Concrete decorators
class MilkDecorator extends CoffeeDecorator {
    public MilkDecorator(Coffee coffee) { super(coffee); }
    
    public double getCost() { return super.getCost() + 0.5; }
    public String getDescription() { return super.getDescription() + ", milk"; }
}

class SugarDecorator extends CoffeeDecorator {
    public SugarDecorator(Coffee coffee) { super(coffee); }
    
    public double getCost() { return super.getCost() + 0.2; }
    public String getDescription() { return super.getDescription() + ", sugar"; }
}
```

#### Exercise 5.1: Text Processing Decorator

Create decorators for text processing with:
- Encryption decorator
- Compression decorator
- Logging decorator

## Behavioral Patterns Tutorial

### Tutorial 6: Observer Pattern

#### Step 1: Understand the Problem

**Problem**: You need to notify multiple objects when one object changes.

**Examples**:
- Event systems
- Model-View-Controller (MVC)
- Stock price notifications

#### Step 2: Design the Solution

```java
// Observer interface
interface Observer {
    void update(String message);
    String getName();
}

// Subject interface
interface Subject {
    void attach(Observer observer);
    void detach(Observer observer);
    void notifyObservers(String message);
}

// Concrete subject
class NewsAgency implements Subject {
    private List<Observer> observers = new ArrayList<>();
    private String news;
    
    public void setNews(String news) {
        this.news = news;
        notifyObservers(news);
    }
    
    public void attach(Observer observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }
    
    public void detach(Observer observer) {
        observers.remove(observer);
    }
    
    public void notifyObservers(String message) {
        for (Observer observer : observers) {
            observer.update(message);
        }
    }
}

// Concrete observers
class NewsChannel implements Observer {
    private String name;
    
    public NewsChannel(String name) {
        this.name = name;
    }
    
    public void update(String message) {
        System.out.println(name + " received news: " + message);
    }
    
    public String getName() { return name; }
}
```

#### Exercise 6.1: Weather Station Observer

Create a weather station that notifies multiple displays (current conditions, forecast, statistics) when weather data changes.

### Tutorial 7: Strategy Pattern

#### Step 1: Understand the Problem

**Problem**: You need to define a family of algorithms and make them interchangeable.

**Examples**:
- Payment methods
- Sorting algorithms
- Compression strategies

#### Step 2: Design the Solution

```java
// Strategy interface
interface PaymentStrategy {
    void pay(double amount);
    String getStrategyName();
}

// Concrete strategies
class CreditCardPayment implements PaymentStrategy {
    private String cardNumber;
    
    public CreditCardPayment(String cardNumber) {
        this.cardNumber = cardNumber;
    }
    
    public void pay(double amount) {
        System.out.println("Paid " + amount + " using credit card ending in " + 
                          cardNumber.substring(cardNumber.length() - 4));
    }
    
    public String getStrategyName() { return "Credit Card"; }
}

class PayPalPayment implements PaymentStrategy {
    private String email;
    
    public PayPalPayment(String email) {
        this.email = email;
    }
    
    public void pay(double amount) {
        System.out.println("Paid " + amount + " using PayPal account " + email);
    }
    
    public String getStrategyName() { return "PayPal"; }
}

// Context
class ShoppingCart {
    private PaymentStrategy paymentStrategy;
    
    public void setPaymentStrategy(PaymentStrategy strategy) {
        this.paymentStrategy = strategy;
    }
    
    public void checkout(double amount) {
        if (paymentStrategy != null) {
            paymentStrategy.pay(amount);
        } else {
            System.out.println("Please select a payment method");
        }
    }
}
```

#### Exercise 7.1: Sorting Strategy

Create a sorting strategy that can switch between different algorithms (bubble sort, quick sort, merge sort) at runtime.

## Advanced Concepts

### Pattern Combinations

Learn how to combine patterns effectively:

```java
// Factory + Strategy combination
interface SortStrategy {
    void sort(int[] array);
}

class QuickSortStrategy implements SortStrategy {
    public void sort(int[] array) { /* Quick sort implementation */ }
}

class MergeSortStrategy implements SortStrategy {
    public void sort(int[] array) { /* Merge sort implementation */ }
}

class SortFactory {
    public static SortStrategy createStrategy(String type) {
        switch (type.toLowerCase()) {
            case "quick": return new QuickSortStrategy();
            case "merge": return new MergeSortStrategy();
            default: throw new IllegalArgumentException("Unknown sort type");
        }
    }
}

class SortContext {
    private SortStrategy strategy;
    
    public void setStrategy(SortStrategy strategy) {
        this.strategy = strategy;
    }
    
    public void sort(int[] array) {
        strategy.sort(array);
    }
}
```

### Performance Considerations

1. **Singleton**: Use lazy initialization for expensive objects
2. **Factory**: Cache frequently created objects
3. **Observer**: Use WeakReference to prevent memory leaks
4. **Decorator**: Be aware of object composition overhead

### Testing Patterns

```java
// Testing singleton
@Test
public void testSingleton() {
    Singleton instance1 = Singleton.getInstance();
    Singleton instance2 = Singleton.getInstance();
    
    assertSame(instance1, instance2);
}

// Testing factory
@Test
public void testFactory() {
    Creator creator = new ConcreteCreator();
    Product product = creator.createProduct();
    
    assertNotNull(product);
    assertTrue(product instanceof ConcreteProduct);
}

// Testing observer
@Test
public void testObserver() {
    Subject subject = new ConcreteSubject();
    TestObserver observer = new TestObserver();
    
    subject.attach(observer);
    subject.notifyObservers("test");
    
    assertEquals("test", observer.getLastMessage());
}
```

## Practice Exercises

### Exercise 1: E-commerce System

Create an e-commerce system using multiple patterns:

1. **Factory Method**: Create different types of products
2. **Builder**: Build complex orders
3. **Strategy**: Different payment methods
4. **Observer**: Notify customers of order status
5. **Singleton**: Shopping cart manager

### Exercise 2: File Processing System

Create a file processing system with:

1. **Factory Method**: Create different file processors
2. **Decorator**: Add encryption, compression, logging
3. **Strategy**: Different processing algorithms
4. **Observer**: Monitor processing progress
5. **Command**: Undo/redo file operations

### Exercise 3: Game Engine

Create a simple game engine using:

1. **Factory Method**: Create different game objects
2. **Strategy**: Different AI behaviors
3. **State**: Game state management
4. **Observer**: Event system
5. **Command**: Input handling

### Exercise 4: Database Connection Pool

Create a connection pool with:

1. **Singleton**: Pool manager
2. **Factory Method**: Create connections
3. **Object Pool**: Manage connection lifecycle
4. **Observer**: Monitor pool status
5. **Strategy**: Different connection strategies

## Conclusion

This tutorial has covered the fundamental design patterns and their practical applications. To continue learning:

1. **Practice regularly** with the exercises provided
2. **Study real-world examples** in open-source projects
3. **Experiment with pattern combinations**
4. **Read the Gang of Four book** for deeper understanding
5. **Apply patterns in your own projects**

Remember that patterns are tools to solve problems, not rules to follow blindly. Always consider whether a pattern is the right solution for your specific problem.

For more advanced topics and real-world examples, refer to the other documentation files in this project.
