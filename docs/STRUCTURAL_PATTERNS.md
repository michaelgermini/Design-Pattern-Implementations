# Structural Design Patterns

This document provides comprehensive documentation for structural design patterns implemented in this project.

## Overview

Structural patterns deal with object composition and relationships between entities. They help ensure that when one part of a system changes, the entire structure doesn't need to do the same. They also help the recasting of incompatible interfaces for classes that work together.

## 1. Adapter Pattern

### Purpose
Convert the interface of a class into another interface that clients expect, allowing classes to work together that couldn't otherwise because of incompatible interfaces.

### Motivation
- Integrate existing classes with incompatible interfaces
- Reuse existing code with new interfaces
- Provide a unified interface to multiple subsystems

### Implementation
```java
// Target interface (what client expects)
interface Target {
    void request();
}

// Adaptee (existing incompatible interface)
interface Adaptee {
    void specificRequest();
}

// Adapter (bridges Target and Adaptee)
class Adapter implements Target {
    private Adaptee adaptee;
    
    public Adapter(Adaptee adaptee) {
        this.adaptee = adaptee;
    }
    
    @Override
    public void request() {
        adaptee.specificRequest();
    }
}
```

### Usage Examples
- Legacy system integration
- Third-party library integration
- API version compatibility
- Database driver abstractions

### Benefits
- ✅ Enables incompatible interfaces to work together
- ✅ Promotes code reuse
- ✅ Maintains single responsibility principle
- ✅ Supports open/closed principle

### Drawbacks
- ❌ Can add complexity to the system
- ❌ May not be the best solution for all integration problems
- ❌ Can create multiple adapters for the same class

---

## 2. Bridge Pattern

### Purpose
Decouple an abstraction from its implementation so that both can vary independently.

### Motivation
- Separate abstraction from implementation
- Allow both to vary independently
- Avoid permanent binding between abstraction and implementation

### Implementation
```java
// Implementation interface
interface DrawingAPI {
    void drawCircle(int x, int y, int radius);
    void drawRectangle(int x, int y, int width, int height);
}

// Abstraction
abstract class Shape {
    protected DrawingAPI drawingAPI;
    
    protected Shape(DrawingAPI drawingAPI) {
        this.drawingAPI = drawingAPI;
    }
    
    public abstract void draw();
}

// Refined abstraction
class Circle extends Shape {
    private int x, y, radius;
    
    public Circle(int x, int y, int radius, DrawingAPI drawingAPI) {
        super(drawingAPI);
        this.x = x;
        this.y = y;
        this.radius = radius;
    }
    
    @Override
    public void draw() {
        drawingAPI.drawCircle(x, y, radius);
    }
}
```

### Usage Examples
- GUI frameworks
- Database drivers
- Device drivers
- Plugin architectures

### Benefits
- ✅ Separates abstraction from implementation
- ✅ Allows independent variation
- ✅ Hides implementation details from clients
- ✅ Supports multiple implementations

### Drawbacks
- ❌ Increases system complexity
- ❌ Can be overkill for simple scenarios
- ❌ May not be obvious when to use

---

## 3. Composite Pattern

### Purpose
Compose objects into tree structures to represent part-whole hierarchies, allowing clients to treat individual objects and compositions uniformly.

### Motivation
- Represent part-whole hierarchies
- Treat individual objects and compositions uniformly
- Simplify client code dealing with complex structures

### Implementation
```java
// Component interface
interface FileSystemComponent {
    void display(String indent);
    long getSize();
}

// Leaf (individual object)
class File implements FileSystemComponent {
    private String name;
    private long size;
    
    public File(String name, long size) {
        this.name = name;
        this.size = size;
    }
    
    @Override
    public void display(String indent) {
        System.out.println(indent + "File: " + name + " (" + size + " bytes)");
    }
    
    @Override
    public long getSize() {
        return size;
    }
}

// Composite (composition of objects)
class Directory implements FileSystemComponent {
    private String name;
    private List<FileSystemComponent> children = new ArrayList<>();
    
    public Directory(String name) {
        this.name = name;
    }
    
    public void add(FileSystemComponent component) {
        children.add(component);
    }
    
    public void remove(FileSystemComponent component) {
        children.remove(component);
    }
    
    @Override
    public void display(String indent) {
        System.out.println(indent + "Directory: " + name);
        for (FileSystemComponent child : children) {
            child.display(indent + "  ");
        }
    }
    
    @Override
    public long getSize() {
        return children.stream().mapToLong(FileSystemComponent::getSize).sum();
    }
}
```

### Usage Examples
- File system structures
- GUI component hierarchies
- Organization charts
- Menu systems

### Benefits
- ✅ Simplifies client code
- ✅ Makes it easy to add new component types
- ✅ Supports recursive composition
- ✅ Promotes uniform treatment

### Drawbacks
- ❌ Can make the design overly general
- ❌ Type safety can be compromised
- ❌ Can be difficult to restrict component types

---

## 4. Decorator Pattern

### Purpose
Attach additional responsibilities to an object dynamically, providing a flexible alternative to subclassing for extending functionality.

### Motivation
- Add responsibilities to objects dynamically
- Provide flexible alternative to subclassing
- Avoid feature-laden classes high up in hierarchy

### Implementation
```java
// Component interface
interface Coffee {
    double getCost();
    String getDescription();
}

// Concrete component
class SimpleCoffee implements Coffee {
    @Override
    public double getCost() {
        return 1.0;
    }
    
    @Override
    public String getDescription() {
        return "Simple coffee";
    }
}

// Decorator base class
abstract class CoffeeDecorator implements Coffee {
    protected Coffee coffee;
    
    public CoffeeDecorator(Coffee coffee) {
        this.coffee = coffee;
    }
    
    @Override
    public double getCost() {
        return coffee.getCost();
    }
    
    @Override
    public String getDescription() {
        return coffee.getDescription();
    }
}

// Concrete decorators
class MilkDecorator extends CoffeeDecorator {
    public MilkDecorator(Coffee coffee) {
        super(coffee);
    }
    
    @Override
    public double getCost() {
        return super.getCost() + 0.5;
    }
    
    @Override
    public String getDescription() {
        return super.getDescription() + ", milk";
    }
}

class SugarDecorator extends CoffeeDecorator {
    public SugarDecorator(Coffee coffee) {
        super(coffee);
    }
    
    @Override
    public double getCost() {
        return super.getCost() + 0.2;
    }
    
    @Override
    public String getDescription() {
        return super.getDescription() + ", sugar";
    }
}
```

### Usage Examples
- I/O streams in Java
- GUI component styling
- Middleware systems
- Caching layers

### Benefits
- ✅ Provides more flexibility than static inheritance
- ✅ Allows responsibilities to be added/removed dynamically
- ✅ Supports single responsibility principle
- ✅ Avoids feature-laden classes

### Drawbacks
- ❌ Can result in many small objects
- ❌ Can be complex to debug
- ❌ Can be overused

---

## 5. Facade Pattern

### Purpose
Provide a unified interface to a set of interfaces in a subsystem, making the subsystem easier to use.

### Motivation
- Simplify complex subsystem interfaces
- Reduce coupling between clients and subsystems
- Provide a single point of control

### Implementation
```java
// Complex subsystem classes
class CPU {
    public void freeze() { System.out.println("CPU freeze"); }
    public void jump(long position) { System.out.println("CPU jump to " + position); }
    public void execute() { System.out.println("CPU execute"); }
}

class Memory {
    public void load(long position, byte[] data) { 
        System.out.println("Memory load at " + position); 
    }
}

class HardDrive {
    public byte[] read(long lba, int size) { 
        System.out.println("HardDrive read " + size + " bytes"); 
        return new byte[size];
    }
}

// Facade
class ComputerFacade {
    private CPU cpu;
    private Memory memory;
    private HardDrive hardDrive;
    
    public ComputerFacade() {
        this.cpu = new CPU();
        this.memory = new Memory();
        this.hardDrive = new HardDrive();
    }
    
    public void start() {
        System.out.println("Computer starting...");
        cpu.freeze();
        memory.load(0, hardDrive.read(0, 1024));
        cpu.jump(0);
        cpu.execute();
        System.out.println("Computer started successfully");
    }
}
```

### Usage Examples
- API simplification
- Database access layers
- Web service clients
- Complex system integration

### Benefits
- ✅ Simplifies complex subsystem usage
- ✅ Reduces coupling between clients and subsystems
- ✅ Provides a single point of control
- ✅ Makes subsystems easier to understand

### Drawbacks
- ❌ Can become a god object
- ❌ May hide important subsystem functionality
- ❌ Can create tight coupling to facade

---

## 6. Flyweight Pattern

### Purpose
Use sharing to support large numbers of fine-grained objects efficiently.

### Motivation
- Reduce memory usage for large numbers of objects
- Share common parts of state between multiple objects
- Improve performance in memory-constrained environments

### Implementation
```java
// Flyweight interface
interface Character {
    void display(int x, int y);
}

// Concrete flyweight
class CharacterImpl implements Character {
    private char symbol;
    private String font;
    private int size;
    
    public CharacterImpl(char symbol, String font, int size) {
        this.symbol = symbol;
        this.font = font;
        this.size = size;
    }
    
    @Override
    public void display(int x, int y) {
        System.out.println("Displaying " + symbol + " at (" + x + "," + y + 
                          ") with font " + font + " size " + size);
    }
}

// Flyweight factory
class CharacterFactory {
    private Map<String, Character> characters = new HashMap<>();
    
    public Character getCharacter(char symbol, String font, int size) {
        String key = symbol + font + size;
        if (!characters.containsKey(key)) {
            characters.put(key, new CharacterImpl(symbol, font, size));
        }
        return characters.get(key);
    }
    
    public int getCharacterCount() {
        return characters.size();
    }
}
```

### Usage Examples
- Text editors
- Game object systems
- GUI component libraries
- Database connection pooling

### Benefits
- ✅ Reduces memory usage
- ✅ Improves performance
- ✅ Shares common state
- ✅ Supports large numbers of objects

### Drawbacks
- ❌ Can be complex to implement
- ❌ May not be suitable for all object types
- ❌ Can make debugging more difficult

---

## 7. Proxy Pattern

### Purpose
Provide a surrogate or placeholder for another object to control access to it.

### Motivation
- Control access to expensive objects
- Add security or access control
- Provide a local representative for remote objects

### Implementation
```java
// Subject interface
interface Image {
    void display();
}

// Real subject
class RealImage implements Image {
    private String filename;
    
    public RealImage(String filename) {
        this.filename = filename;
        loadFromDisk();
    }
    
    private void loadFromDisk() {
        System.out.println("Loading image: " + filename);
    }
    
    @Override
    public void display() {
        System.out.println("Displaying image: " + filename);
    }
}

// Proxy
class ProxyImage implements Image {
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

### Usage Examples
- Virtual proxies (lazy loading)
- Protection proxies (access control)
- Remote proxies (RMI, web services)
- Caching proxies

### Benefits
- ✅ Controls access to objects
- ✅ Supports lazy initialization
- ✅ Can add security or caching
- ✅ Maintains same interface as real object

### Drawbacks
- ❌ Can add complexity
- ❌ May introduce performance overhead
- ❌ Can make debugging more difficult

---

## Comparison Table

| Pattern | Complexity | Flexibility | Performance | Use Case |
|---------|------------|-------------|-------------|----------|
| Adapter | Medium | High | Medium | Interface compatibility |
| Bridge | High | High | Medium | Abstraction/implementation separation |
| Composite | Medium | High | Medium | Tree structures |
| Decorator | Medium | High | Medium | Dynamic responsibilities |
| Facade | Low | Medium | High | Subsystem simplification |
| Flyweight | High | Medium | High | Memory optimization |
| Proxy | Medium | High | Medium | Access control |

## Best Practices

1. **Choose the Right Pattern**: Consider the specific problem you're solving.

2. **Keep It Simple**: Don't over-engineer. Use the simplest pattern that works.

3. **Consider Performance**: Some patterns (like Flyweight) are specifically for performance.

4. **Maintain Consistency**: Use patterns consistently throughout your codebase.

5. **Document Your Choices**: Always document why you chose a particular pattern.

## Common Anti-Patterns

1. **Adapter Overuse**: Using adapters when refactoring would be better.
2. **Decorator Complexity**: Creating too many decorator layers.
3. **Facade God Object**: Making the facade too large and complex.
4. **Proxy Misuse**: Using proxies when simple delegation would suffice.

## References

- Design Patterns: Elements of Reusable Object-Oriented Software (GoF)
- Head First Design Patterns
- Clean Code by Robert C. Martin
