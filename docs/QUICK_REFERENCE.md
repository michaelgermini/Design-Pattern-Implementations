# Design Patterns Quick Reference

## Overview

This quick reference guide provides a concise overview of all design patterns implemented in this project, with key information for rapid lookup and decision-making.

## Pattern Categories

### 🏗️ Creational Patterns
*Deal with object creation mechanisms*

### 🔗 Structural Patterns  
*Deal with object composition and relationships*

### 🎯 Behavioral Patterns
*Deal with communication between objects*

---

## Creational Patterns

### 1. Singleton Pattern

**Purpose**: Ensure a class has only one instance and provide global access to it.

**When to Use**:
- ✅ Global state management
- ✅ Database connections
- ✅ Logger configuration
- ✅ Application settings

**When NOT to Use**:
- ❌ When you need multiple instances
- ❌ For simple utility classes
- ❌ When testing becomes difficult

**Key Components**:
```java
public class Singleton {
    private static volatile Singleton instance;
    private Singleton() {}
    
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
}
```

**Pros**: Thread-safe, lazy initialization, global access
**Cons**: Global state, testing complexity, potential memory leaks

---

### 2. Factory Method Pattern

**Purpose**: Define an interface for creating objects, but let subclasses decide which class to instantiate.

**When to Use**:
- ✅ Object creation varies by subclass
- ✅ Plugin frameworks
- ✅ Object creation in libraries
- ✅ When you want to delegate instantiation

**When NOT to Use**:
- ❌ Simple object creation
- ❌ When you know the exact class at compile time

**Key Components**:
```java
interface Creator {
    Product createProduct();
}

class ConcreteCreator implements Creator {
    public Product createProduct() {
        return new ConcreteProduct();
    }
}
```

**Pros**: Loose coupling, extensible, follows Open/Closed Principle
**Cons**: Can lead to many subclasses, slight complexity

---

### 3. Abstract Factory Pattern

**Purpose**: Create families of related objects without specifying their concrete classes.

**When to Use**:
- ✅ Creating families of related objects
- ✅ Ensuring compatibility between objects
- ✅ GUI frameworks (Windows vs Mac components)
- ✅ Database access layers

**When NOT to Use**:
- ❌ Single object creation
- ❌ When object families don't need to be related

**Key Components**:
```java
interface AbstractFactory {
    ProductA createProductA();
    ProductB createProductB();
}

class ConcreteFactory implements AbstractFactory {
    public ProductA createProductA() { return new ConcreteProductA(); }
    public ProductB createProductB() { return new ConcreteProductB(); }
}
```

**Pros**: Ensures compatibility, easy to extend families
**Cons**: Complex, many interfaces and classes

---

### 4. Builder Pattern

**Purpose**: Construct complex objects step by step.

**When to Use**:
- ✅ Complex object construction
- ✅ Objects with many optional parameters
- ✅ Immutable object creation
- ✅ SQL query building

**When NOT to Use**:
- ❌ Simple object creation
- ❌ When object has few parameters

**Key Components**:
```java
interface Builder {
    Builder setParam1(String value);
    Builder setParam2(int value);
    Product build();
}

Product product = new ConcreteBuilder()
    .setParam1("value1")
    .setParam2(42)
    .build();
```

**Pros**: Fluent API, parameter validation, immutable objects
**Cons**: More code, complexity for simple objects

---

### 5. Prototype Pattern

**Purpose**: Create new objects by cloning an existing object.

**When to Use**:
- ✅ Expensive object creation
- ✅ Avoiding factory subclasses
- ✅ Object cloning
- ✅ Configuration objects

**When NOT to Use**:
- ❌ Simple object creation
- ❌ When objects are cheap to create

**Key Components**:
```java
class Prototype implements Cloneable {
    public Prototype clone() {
        try {
            return (Prototype) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }
}
```

**Pros**: Avoids expensive creation, reduces subclassing
**Cons**: Deep copying complexity, clone method limitations

---

## Structural Patterns

### 1. Adapter Pattern

**Purpose**: Allow incompatible interfaces to work together.

**When to Use**:
- ✅ Integrating third-party libraries
- ✅ Legacy system integration
- ✅ API version compatibility
- ✅ Interface mismatch

**When NOT to Use**:
- ❌ When you can modify the source interface
- ❌ Simple interface changes

**Key Components**:
```java
interface Target {
    void request();
}

class Adapter implements Target {
    private Adaptee adaptee;
    
    public void request() {
        adaptee.specificRequest();
    }
}
```

**Pros**: Enables integration, reuses existing code
**Cons**: Additional layer, potential performance overhead

---

### 2. Decorator Pattern

**Purpose**: Add new functionality to objects dynamically.

**When to Use**:
- ✅ Adding functionality dynamically
- ✅ I/O streams
- ✅ GUI component styling
- ✅ Middleware systems

**When NOT to Use**:
- ❌ When inheritance is simpler
- ❌ Static functionality

**Key Components**:
```java
interface Component {
    void operation();
}

abstract class Decorator implements Component {
    protected Component component;
    
    public void operation() {
        component.operation();
    }
}

class ConcreteDecorator extends Decorator {
    public void operation() {
        super.operation();
        // Add new functionality
    }
}
```

**Pros**: Flexible, open for extension, single responsibility
**Cons**: Many small objects, complex debugging

---

### 3. Bridge Pattern

**Purpose**: Separate abstraction from implementation.

**When to Use**:
- ✅ Avoiding permanent binding between abstraction and implementation
- ✅ Both abstraction and implementation should be extensible
- ✅ Changes in implementation shouldn't affect client code

**When NOT to Use**:
- ❌ When abstraction is stable
- ❌ Simple inheritance hierarchy

**Key Components**:
```java
interface Implementor {
    void operationImpl();
}

abstract class Abstraction {
    protected Implementor implementor;
    
    public void operation() {
        implementor.operationImpl();
    }
}
```

**Pros**: Decouples abstraction from implementation, extensible
**Cons**: Increases complexity, more classes

---

### 4. Composite Pattern

**Purpose**: Compose objects into tree structures and treat individual objects and compositions uniformly.

**When to Use**:
- ✅ Tree-like structures
- ✅ Part-whole hierarchies
- ✅ File system representation
- ✅ GUI component trees

**When NOT to Use**:
- ❌ Simple object hierarchies
- ❌ When objects are fundamentally different

**Key Components**:
```java
abstract class Component {
    abstract void operation();
    abstract void add(Component component);
    abstract void remove(Component component);
}

class Leaf extends Component {
    public void operation() { /* Leaf operation */ }
    public void add(Component c) { throw new UnsupportedOperationException(); }
    public void remove(Component c) { throw new UnsupportedOperationException(); }
}

class Composite extends Component {
    private List<Component> children = new ArrayList<>();
    
    public void operation() {
        for (Component child : children) {
            child.operation();
        }
    }
    
    public void add(Component component) { children.add(component); }
    public void remove(Component component) { children.remove(component); }
}
```

**Pros**: Uniform treatment, easy to add new components
**Cons**: Type safety issues, can violate LSP

---

### 5. Facade Pattern

**Purpose**: Provide a simplified interface to a complex subsystem.

**When to Use**:
- ✅ Simplifying complex subsystems
- ✅ Reducing dependencies
- ✅ Providing a simple interface
- ✅ Layering subsystems

**When NOT to Use**:
- ❌ When you need fine-grained control
- ❌ Simple systems

**Key Components**:
```java
class Facade {
    private SubsystemA subsystemA;
    private SubsystemB subsystemB;
    
    public void simpleOperation() {
        subsystemA.operationA();
        subsystemB.operationB();
    }
}
```

**Pros**: Simplifies interface, reduces coupling
**Cons**: Can become a god object, hides complexity

---

### 6. Flyweight Pattern

**Purpose**: Use sharing to support large numbers of fine-grained objects efficiently.

**When to Use**:
- ✅ Large number of similar objects
- ✅ Memory constraints
- ✅ Object sharing is possible
- ✅ Character rendering in text editors

**When NOT to Use**:
- ❌ When objects are unique
- ❌ When sharing doesn't make sense

**Key Components**:
```java
class FlyweightFactory {
    private Map<String, Flyweight> flyweights = new HashMap<>();
    
    public Flyweight getFlyweight(String key) {
        if (!flyweights.containsKey(key)) {
            flyweights.put(key, new ConcreteFlyweight(key));
        }
        return flyweights.get(key);
    }
}
```

**Pros**: Memory efficiency, performance improvement
**Cons**: Complexity, potential thread safety issues

---

### 7. Proxy Pattern

**Purpose**: Provide a surrogate or placeholder for another object to control access to it.

**When to Use**:
- ✅ Remote access (Remote Proxy)
- ✅ Virtual creation (Virtual Proxy)
- ✅ Access control (Protection Proxy)
- ✅ Caching (Cache Proxy)

**When NOT to Use**:
- ❌ When direct access is simpler
- ❌ Unnecessary indirection

**Key Components**:
```java
interface Subject {
    void request();
}

class Proxy implements Subject {
    private RealSubject realSubject;
    
    public void request() {
        if (realSubject == null) {
            realSubject = new RealSubject();
        }
        realSubject.request();
    }
}
```

**Pros**: Controlled access, lazy initialization, caching
**Cons**: Additional layer, potential performance overhead

---

## Behavioral Patterns

### 1. Observer Pattern

**Purpose**: Define a one-to-many dependency between objects.

**When to Use**:
- ✅ Event systems
- ✅ Model-View-Controller (MVC)
- ✅ Stock price notifications
- ✅ One-to-many dependencies

**When NOT to Use**:
- ❌ When coupling is acceptable
- ❌ Simple one-to-one relationships

**Key Components**:
```java
interface Observer {
    void update(String message);
}

interface Subject {
    void attach(Observer observer);
    void detach(Observer observer);
    void notifyObservers(String message);
}
```

**Pros**: Loose coupling, broadcast communication
**Cons**: Memory leaks, unpredictable updates

---

### 2. Strategy Pattern

**Purpose**: Define a family of algorithms and make them interchangeable.

**When to Use**:
- ✅ Multiple algorithms
- ✅ Runtime algorithm selection
- ✅ Payment methods
- ✅ Sorting algorithms

**When NOT to Use**:
- ❌ When algorithm is fixed
- ❌ Simple conditional logic

**Key Components**:
```java
interface Strategy {
    void execute();
}

class Context {
    private Strategy strategy;
    
    public void setStrategy(Strategy strategy) {
        this.strategy = strategy;
    }
    
    public void executeStrategy() {
        strategy.execute();
    }
}
```

**Pros**: Algorithm interchangeability, eliminates conditionals
**Cons**: More objects, potential over-engineering

---

### 3. Command Pattern

**Purpose**: Encapsulate a request as an object.

**When to Use**:
- ✅ Undo/redo operations
- ✅ GUI button actions
- ✅ Macro recording
- ✅ Job queues

**When NOT to Use**:
- ❌ Simple method calls
- ❌ When you don't need command history

**Key Components**:
```java
interface Command {
    void execute();
    void undo();
}

class Invoker {
    private Command command;
    
    public void setCommand(Command command) {
        this.command = command;
    }
    
    public void executeCommand() {
        command.execute();
    }
}
```

**Pros**: Undo/redo support, command queuing, decoupling
**Cons**: More classes, potential complexity

---

### 4. State Pattern

**Purpose**: Allow an object to alter its behavior when its internal state changes.

**When to Use**:
- ✅ Object behavior changes with state
- ✅ Complex state machines
- ✅ Vending machines
- ✅ Game character states

**When NOT to Use**:
- ❌ When state is simple
- ❌ When behavior doesn't change

**Key Components**:
```java
interface State {
    void handle();
}

class Context {
    private State state;
    
    public void setState(State state) {
        this.state = state;
    }
    
    public void request() {
        state.handle();
    }
}
```

**Pros**: State-specific behavior, easy to add states
**Cons**: More classes, potential state explosion

---

### 5. Template Method Pattern

**Purpose**: Define the skeleton of an algorithm, deferring some steps to subclasses.

**When to Use**:
- ✅ Algorithm structure is fixed
- ✅ Common algorithm steps
- ✅ Build systems
- ✅ Data processing pipelines

**When NOT to Use**:
- ❌ When algorithm varies completely
- ❌ Simple inheritance

**Key Components**:
```java
abstract class AbstractClass {
    public final void templateMethod() {
        step1();
        step2();
        step3();
    }
    
    protected abstract void step2();
    protected void step1() { /* Default implementation */ }
    protected void step3() { /* Default implementation */ }
}
```

**Pros**: Code reuse, algorithm structure control
**Cons**: Inheritance dependency, potential violation of LSP

---

### 6. Chain of Responsibility Pattern

**Purpose**: Pass requests along a chain of handlers.

**When to Use**:
- ✅ Multiple handlers for a request
- ✅ Handler order matters
- ✅ Exception handling
- ✅ Logging frameworks

**When NOT to Use**:
- ❌ When handler order doesn't matter
- ❌ Simple request handling

**Key Components**:
```java
abstract class Handler {
    protected Handler successor;
    
    public void setSuccessor(Handler successor) {
        this.successor = successor;
    }
    
    public abstract void handleRequest(Request request);
}

class ConcreteHandler extends Handler {
    public void handleRequest(Request request) {
        if (canHandle(request)) {
            // Handle request
        } else if (successor != null) {
            successor.handleRequest(request);
        }
    }
}
```

**Pros**: Loose coupling, dynamic handler assignment
**Cons**: Request may go unhandled, potential performance issues

---

### 7. Iterator Pattern

**Purpose**: Provide a way to access elements of a collection without exposing its underlying representation.

**When to Use**:
- ✅ Traversing collections
- ✅ Hiding collection implementation
- ✅ Multiple traversal methods
- ✅ Complex data structures

**When NOT to Use**:
- ❌ Simple array iteration
- ❌ When you need direct access

**Key Components**:
```java
interface Iterator<T> {
    boolean hasNext();
    T next();
    void remove();
}

interface Iterable<T> {
    Iterator<T> iterator();
}
```

**Pros**: Encapsulates traversal, multiple iteration methods
**Cons**: Additional complexity, potential performance overhead

---

### 8. Mediator Pattern

**Purpose**: Define an object that encapsulates how a set of objects interact.

**When to Use**:
- ✅ Complex object interactions
- ✅ Reducing coupling between objects
- ✅ Air traffic control systems
- ✅ GUI frameworks

**When NOT to Use**:
- ❌ Simple object relationships
- ❌ When objects are loosely coupled

**Key Components**:
```java
interface Mediator {
    void notify(Colleague colleague, String event);
}

abstract class Colleague {
    protected Mediator mediator;
    
    public void setMediator(Mediator mediator) {
        this.mediator = mediator;
    }
    
    public abstract void send(String message);
    public abstract void receive(String message);
}
```

**Pros**: Reduces coupling, centralized control
**Cons**: Can become complex, potential god object

---

### 9. Memento Pattern

**Purpose**: Capture and externalize an object's internal state.

**When to Use**:
- ✅ Undo/redo functionality
- ✅ State restoration
- ✅ Transaction rollback
- ✅ Checkpoint systems

**When NOT to Use**:
- ❌ When state is simple
- ❌ When you don't need state history

**Key Components**:
```java
class Memento {
    private String state;
    
    public Memento(String state) {
        this.state = state;
    }
    
    public String getState() { return state; }
}

class Originator {
    private String state;
    
    public Memento createMemento() {
        return new Memento(state);
    }
    
    public void restoreMemento(Memento memento) {
        state = memento.getState();
    }
}
```

**Pros**: State restoration, undo functionality
**Cons**: Memory usage, potential performance issues

---

### 10. Visitor Pattern

**Purpose**: Represent an operation to be performed on elements of an object structure.

**When to Use**:
- ✅ Operations on object structures
- ✅ Adding new operations without changing classes
- ✅ Double dispatch
- ✅ Compiler implementations

**When NOT to Use**:
- ❌ When object structure is stable
- ❌ Simple operations

**Key Components**:
```java
interface Visitor {
    void visit(ElementA element);
    void visit(ElementB element);
}

interface Element {
    void accept(Visitor visitor);
}

class ConcreteElement implements Element {
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }
}
```

**Pros**: Adding operations without changing classes, double dispatch
**Cons**: Violates encapsulation, complex implementation

---

## Pattern Selection Guide

### Quick Decision Matrix

| Problem | Pattern | When |
|---------|---------|------|
| **Single Instance** | Singleton | Global state, configuration |
| **Object Creation** | Factory Method | Creation varies by type |
| **Object Families** | Abstract Factory | Related objects, compatibility |
| **Complex Objects** | Builder | Many parameters, step-by-step |
| **Expensive Creation** | Prototype | Cloning, avoiding factories |
| **Interface Mismatch** | Adapter | Third-party integration |
| **Dynamic Behavior** | Decorator | Adding functionality |
| **Abstraction/Implementation** | Bridge | Separating concerns |
| **Tree Structures** | Composite | Part-whole hierarchies |
| **Complex Subsystem** | Facade | Simplified interface |
| **Memory Efficiency** | Flyweight | Large number of objects |
| **Access Control** | Proxy | Controlled access |
| **Event Handling** | Observer | One-to-many notifications |
| **Algorithm Selection** | Strategy | Multiple algorithms |
| **Request Encapsulation** | Command | Undo/redo, queuing |
| **State Changes** | State | Behavior varies with state |
| **Algorithm Structure** | Template Method | Fixed algorithm steps |
| **Request Chain** | Chain of Responsibility | Multiple handlers |
| **Collection Access** | Iterator | Traversing collections |
| **Object Interaction** | Mediator | Complex interactions |
| **State Restoration** | Memento | Undo functionality |
| **Operations on Structure** | Visitor | Adding operations |

### Anti-Patterns to Avoid

1. **God Object**: Don't create classes that do everything
2. **Golden Hammer**: Don't use the same pattern for everything
3. **Premature Optimization**: Don't over-engineer with patterns
4. **Pattern Abuse**: Don't use patterns when simple solutions work
5. **Copy-Paste Programming**: Don't copy patterns without understanding

### Performance Considerations

| Pattern | Memory Impact | Performance Impact | Thread Safety |
|---------|---------------|-------------------|---------------|
| Singleton | Low | High | Requires care |
| Factory | Low | Medium | Usually safe |
| Builder | Medium | Low | Usually safe |
| Observer | Medium | Medium | Requires care |
| Strategy | Low | Low | Usually safe |
| Command | Medium | Low | Usually safe |
| Decorator | High | Medium | Usually safe |

### Testing Considerations

1. **Singleton**: Use reset methods for testing
2. **Factory**: Test with mock objects
3. **Observer**: Test notification order and content
4. **Strategy**: Test algorithm switching
5. **Command**: Test undo/redo functionality
6. **State**: Test state transitions
7. **Template Method**: Test hook methods

---

## Conclusion

This quick reference provides essential information for selecting and implementing design patterns. Remember:

- **Choose patterns based on problems, not preferences**
- **Consider trade-offs and alternatives**
- **Keep implementations simple and maintainable**
- **Test thoroughly and document decisions**
- **Refactor when patterns become anti-patterns**

For detailed implementations and examples, refer to the individual pattern files in this project.
