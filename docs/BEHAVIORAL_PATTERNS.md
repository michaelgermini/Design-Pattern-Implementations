# Behavioral Design Patterns

This document provides comprehensive documentation for behavioral design patterns implemented in this project.

## Overview

Behavioral patterns deal with communication between objects, how objects interact and distribute responsibility. They focus on the interaction between objects and the assignment of responsibilities between them.

## 1. Observer Pattern

### Purpose
Define a one-to-many dependency between objects so that when one object changes state, all its dependents are notified and updated automatically.

### Motivation
- Establish a loose coupling between subject and observers
- Support broadcast communication
- Allow for dynamic subscription and unsubscription

### Implementation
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
class ConcreteSubject implements Subject {
    private List<Observer> observers = new ArrayList<>();
    private String state;
    
    @Override
    public void attach(Observer observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }
    
    @Override
    public void detach(Observer observer) {
        observers.remove(observer);
    }
    
    @Override
    public void notifyObservers(String message) {
        for (Observer observer : observers) {
            observer.update(message);
        }
    }
    
    public void setState(String state) {
        this.state = state;
        notifyObservers("State changed to: " + state);
    }
}

// Concrete observers
class ConcreteObserverA implements Observer {
    private String name;
    
    public ConcreteObserverA(String name) {
        this.name = name;
    }
    
    @Override
    public void update(String message) {
        System.out.println(name + " received: " + message);
    }
    
    @Override
    public String getName() {
        return name;
    }
}
```

### Usage Examples
- Event handling systems
- Model-View-Controller (MVC) architecture
- Publish-subscribe systems
- User interface updates

### Benefits
- ✅ Loose coupling between subject and observers
- ✅ Supports broadcast communication
- ✅ Allows dynamic subscription
- ✅ Promotes reusability

### Drawbacks
- ❌ Can cause memory leaks if observers aren't properly detached
- ❌ May lead to unexpected updates
- ❌ Can be difficult to debug

---

## 2. Strategy Pattern

### Purpose
Define a family of algorithms, encapsulate each one, and make them interchangeable, allowing the algorithm to vary independently from clients that use it.

### Motivation
- Encapsulate different algorithms
- Allow algorithms to be selected at runtime
- Avoid multiple conditional statements

### Implementation
```java
// Strategy interface
interface PaymentStrategy {
    void pay(int amount);
}

// Concrete strategies
class CreditCardPayment implements PaymentStrategy {
    private String cardNumber;
    private String name;
    
    public CreditCardPayment(String cardNumber, String name) {
        this.cardNumber = cardNumber;
        this.name = name;
    }
    
    @Override
    public void pay(int amount) {
        System.out.println(amount + " paid with credit card: " + cardNumber);
    }
}

class PayPalPayment implements PaymentStrategy {
    private String email;
    
    public PayPalPayment(String email) {
        this.email = email;
    }
    
    @Override
    public void pay(int amount) {
        System.out.println(amount + " paid using PayPal account: " + email);
    }
}

class CashPayment implements PaymentStrategy {
    @Override
    public void pay(int amount) {
        System.out.println(amount + " paid in cash");
    }
}

// Context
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

### Usage Examples
- Payment processing systems
- Sorting algorithms
- Compression algorithms
- Validation strategies

### Benefits
- ✅ Encapsulates algorithms
- ✅ Allows runtime algorithm selection
- ✅ Eliminates conditional statements
- ✅ Promotes open/closed principle

### Drawbacks
- ❌ Can result in many strategy classes
- ❌ Clients must be aware of different strategies
- ❌ May be overkill for simple algorithms

---

## 3. Command Pattern

### Purpose
Encapsulate a request as an object, allowing you to parameterize clients with different requests, queue operations, and support undo operations.

### Motivation
- Parameterize objects with operations
- Queue operations
- Support undo/redo functionality
- Decouple request sender from request handler

### Implementation
```java
// Command interface
interface Command {
    void execute();
    void undo();
}

// Concrete commands
class LightOnCommand implements Command {
    private Light light;
    
    public LightOnCommand(Light light) {
        this.light = light;
    }
    
    @Override
    public void execute() {
        light.turnOn();
    }
    
    @Override
    public void undo() {
        light.turnOff();
    }
}

class LightOffCommand implements Command {
    private Light light;
    
    public LightOffCommand(Light light) {
        this.light = light;
    }
    
    @Override
    public void execute() {
        light.turnOff();
    }
    
    @Override
    public void undo() {
        light.turnOn();
    }
}

// Receiver
class Light {
    public void turnOn() {
        System.out.println("Light is ON");
    }
    
    public void turnOff() {
        System.out.println("Light is OFF");
    }
}

// Invoker
class RemoteControl {
    private Command[] onCommands;
    private Command[] offCommands;
    private Command undoCommand;
    
    public RemoteControl() {
        onCommands = new Command[7];
        offCommands = new Command[7];
    }
    
    public void setCommand(int slot, Command onCommand, Command offCommand) {
        onCommands[slot] = onCommand;
        offCommands[slot] = offCommand;
    }
    
    public void onButtonPressed(int slot) {
        if (onCommands[slot] != null) {
            onCommands[slot].execute();
            undoCommand = onCommands[slot];
        }
    }
    
    public void offButtonPressed(int slot) {
        if (offCommands[slot] != null) {
            offCommands[slot].execute();
            undoCommand = offCommands[slot];
        }
    }
    
    public void undoButtonPressed() {
        if (undoCommand != null) {
            undoCommand.undo();
        }
    }
}
```

### Usage Examples
- GUI button actions
- Undo/redo systems
- Macro recording
- Job queues

### Benefits
- ✅ Encapsulates requests as objects
- ✅ Supports undo/redo operations
- ✅ Allows request queuing
- ✅ Decouples request sender from handler

### Drawbacks
- ❌ Can result in many command classes
- ❌ May be overkill for simple operations
- ❌ Can be complex to implement

---

## 4. State Pattern

### Purpose
Allow an object to alter its behavior when its internal state changes, appearing to change its class.

### Motivation
- Allow objects to change behavior based on internal state
- Eliminate large conditional statements
- Make state transitions explicit

### Implementation
```java
// State interface
interface VendingMachineState {
    void insertCoin();
    void ejectCoin();
    void selectProduct();
    void dispense();
}

// Concrete states
class IdleState implements VendingMachineState {
    private VendingMachine machine;
    
    public IdleState(VendingMachine machine) {
        this.machine = machine;
    }
    
    @Override
    public void insertCoin() {
        System.out.println("Coin inserted");
        machine.setState(machine.getHasCoinState());
    }
    
    @Override
    public void ejectCoin() {
        System.out.println("No coin to eject");
    }
    
    @Override
    public void selectProduct() {
        System.out.println("Please insert a coin first");
    }
    
    @Override
    public void dispense() {
        System.out.println("Please insert a coin first");
    }
}

class HasCoinState implements VendingMachineState {
    private VendingMachine machine;
    
    public HasCoinState(VendingMachine machine) {
        this.machine = machine;
    }
    
    @Override
    public void insertCoin() {
        System.out.println("Coin already inserted");
    }
    
    @Override
    public void ejectCoin() {
        System.out.println("Coin ejected");
        machine.setState(machine.getIdleState());
    }
    
    @Override
    public void selectProduct() {
        System.out.println("Product selected");
        machine.setState(machine.getSoldState());
    }
    
    @Override
    public void dispense() {
        System.out.println("Please select a product first");
    }
}

// Context
class VendingMachine {
    private VendingMachineState idleState;
    private VendingMachineState hasCoinState;
    private VendingMachineState soldState;
    private VendingMachineState currentState;
    
    public VendingMachine() {
        idleState = new IdleState(this);
        hasCoinState = new HasCoinState(this);
        soldState = new SoldState(this);
        currentState = idleState;
    }
    
    public void insertCoin() {
        currentState.insertCoin();
    }
    
    public void ejectCoin() {
        currentState.ejectCoin();
    }
    
    public void selectProduct() {
        currentState.selectProduct();
    }
    
    public void dispense() {
        currentState.dispense();
    }
    
    public void setState(VendingMachineState state) {
        this.currentState = state;
    }
    
    // Getters for states
    public VendingMachineState getIdleState() { return idleState; }
    public VendingMachineState getHasCoinState() { return hasCoinState; }
    public VendingMachineState getSoldState() { return soldState; }
}
```

### Usage Examples
- Vending machines
- Game character states
- Order processing systems
- Workflow engines

### Benefits
- ✅ Eliminates large conditional statements
- ✅ Makes state transitions explicit
- ✅ Encapsulates state-specific behavior
- ✅ Promotes single responsibility principle

### Drawbacks
- ❌ Can result in many state classes
- ❌ May be overkill for simple state machines
- ❌ Can be complex to implement

---

## 5. Template Method Pattern

### Purpose
Define the skeleton of an algorithm in a method, deferring some steps to subclasses, allowing subclasses to redefine certain steps without changing the algorithm's structure.

### Motivation
- Define algorithm structure once
- Allow subclasses to customize specific steps
- Avoid code duplication
- Control algorithm flow

### Implementation
```java
// Abstract class with template method
abstract class DataMiner {
    // Template method
    public final void mine(String path) {
        String data = extractData(path);
        String parsedData = parseData(data);
        String analysis = analyzeData(parsedData);
        sendReport(analysis);
    }
    
    // Abstract methods to be implemented by subclasses
    protected abstract String extractData(String path);
    protected abstract String parseData(String data);
    protected abstract String analyzeData(String data);
    
    // Concrete method with default implementation
    protected void sendReport(String analysis) {
        System.out.println("Sending report: " + analysis);
    }
}

// Concrete implementations
class PDFDataMiner extends DataMiner {
    @Override
    protected String extractData(String path) {
        System.out.println("Extracting data from PDF: " + path);
        return "PDF data";
    }
    
    @Override
    protected String parseData(String data) {
        System.out.println("Parsing PDF data");
        return "Parsed PDF data";
    }
    
    @Override
    protected String analyzeData(String data) {
        System.out.println("Analyzing PDF data");
        return "PDF analysis result";
    }
}

class CSVDataMiner extends DataMiner {
    @Override
    protected String extractData(String path) {
        System.out.println("Extracting data from CSV: " + path);
        return "CSV data";
    }
    
    @Override
    protected String parseData(String data) {
        System.out.println("Parsing CSV data");
        return "Parsed CSV data";
    }
    
    @Override
    protected String analyzeData(String data) {
        System.out.println("Analyzing CSV data");
        return "CSV analysis result";
    }
}
```

### Usage Examples
- Data processing pipelines
- Build systems
- Test frameworks
- Algorithm frameworks

### Benefits
- ✅ Defines algorithm structure once
- ✅ Allows customization of specific steps
- ✅ Promotes code reuse
- ✅ Controls algorithm flow

### Drawbacks
- ❌ Can be rigid and difficult to modify
- ❌ May violate Liskov substitution principle
- ❌ Can lead to inheritance hierarchies

---

## 6. Chain of Responsibility Pattern

### Purpose
Pass requests along a chain of handlers, allowing each handler to either process the request or pass it to the next handler in the chain.

### Motivation
- Decouple request sender from request handlers
- Allow multiple handlers to process a request
- Provide flexibility in assigning responsibilities

### Implementation
```java
// Handler interface
interface LogHandler {
    void setNext(LogHandler next);
    void log(String message, LogLevel level);
}

// Abstract handler
abstract class AbstractLogHandler implements LogHandler {
    protected LogHandler nextHandler;
    protected LogLevel level;
    
    public AbstractLogHandler(LogLevel level) {
        this.level = level;
    }
    
    @Override
    public void setNext(LogHandler next) {
        this.nextHandler = next;
    }
    
    @Override
    public void log(String message, LogLevel level) {
        if (this.level.ordinal() <= level.ordinal()) {
            write(message);
        }
        if (nextHandler != null) {
            nextHandler.log(message, level);
        }
    }
    
    protected abstract void write(String message);
}

// Concrete handlers
class ConsoleLogger extends AbstractLogHandler {
    public ConsoleLogger(LogLevel level) {
        super(level);
    }
    
    @Override
    protected void write(String message) {
        System.out.println("Console: " + message);
    }
}

class FileLogger extends AbstractLogHandler {
    public FileLogger(LogLevel level) {
        super(level);
    }
    
    @Override
    protected void write(String message) {
        System.out.println("File: " + message);
    }
}

class EmailLogger extends AbstractLogHandler {
    public EmailLogger(LogLevel level) {
        super(level);
    }
    
    @Override
    protected void write(String message) {
        System.out.println("Email: " + message);
    }
}

// Log level enum
enum LogLevel {
    INFO, WARNING, ERROR
}

// Client
class Logger {
    private LogHandler chain;
    
    public Logger() {
        buildChain();
    }
    
    private void buildChain() {
        LogHandler console = new ConsoleLogger(LogLevel.INFO);
        LogHandler file = new FileLogger(LogLevel.WARNING);
        LogHandler email = new EmailLogger(LogLevel.ERROR);
        
        console.setNext(file);
        file.setNext(email);
        
        chain = console;
    }
    
    public void log(String message, LogLevel level) {
        chain.log(message, level);
    }
}
```

### Usage Examples
- Logging systems
- Exception handling
- Request processing pipelines
- Middleware systems

### Benefits
- ✅ Decouples request sender from handlers
- ✅ Allows dynamic chain composition
- ✅ Supports single responsibility principle
- ✅ Provides flexibility in request processing

### Drawbacks
- ❌ Can be difficult to debug
- ❌ May result in requests not being handled
- ❌ Can be complex to implement

---

## 7. Iterator Pattern

### Purpose
Provide a way to access elements of a collection without exposing its underlying representation.

### Motivation
- Provide uniform access to different collection types
- Hide collection implementation details
- Support multiple traversal strategies

### Implementation
```java
// Iterator interface
interface Iterator<T> {
    boolean hasNext();
    T next();
    void remove();
}

// Collection interface
interface Collection<T> {
    Iterator<T> createIterator();
    void add(T item);
    void remove(T item);
    int size();
}

// Concrete collection
class BookCollection implements Collection<Book> {
    private List<Book> books = new ArrayList<>();
    
    @Override
    public Iterator<Book> createIterator() {
        return new BookIterator(this);
    }
    
    @Override
    public void add(Book book) {
        books.add(book);
    }
    
    @Override
    public void remove(Book book) {
        books.remove(book);
    }
    
    @Override
    public int size() {
        return books.size();
    }
    
    public Book get(int index) {
        return books.get(index);
    }
}

// Concrete iterator
class BookIterator implements Iterator<Book> {
    private BookCollection collection;
    private int currentIndex = 0;
    
    public BookIterator(BookCollection collection) {
        this.collection = collection;
    }
    
    @Override
    public boolean hasNext() {
        return currentIndex < collection.size();
    }
    
    @Override
    public Book next() {
        if (hasNext()) {
            return collection.get(currentIndex++);
        }
        throw new NoSuchElementException();
    }
    
    @Override
    public void remove() {
        // Implementation for removing current element
    }
}

// Book class
class Book {
    private String title;
    private String author;
    
    public Book(String title, String author) {
        this.title = title;
        this.author = author;
    }
    
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    
    @Override
    public String toString() {
        return title + " by " + author;
    }
}
```

### Usage Examples
- Collection traversal
- Database result sets
- File system traversal
- Custom data structures

### Benefits
- ✅ Provides uniform access to collections
- ✅ Hides collection implementation details
- ✅ Supports multiple traversal strategies
- ✅ Promotes encapsulation

### Drawbacks
- ❌ Can be complex to implement
- ❌ May not be necessary for simple collections
- ❌ Can add overhead

---

## Comparison Table

| Pattern | Complexity | Flexibility | Performance | Use Case |
|---------|------------|-------------|-------------|----------|
| Observer | Medium | High | Medium | Event handling |
| Strategy | Low | High | High | Algorithm selection |
| Command | Medium | High | Medium | Request encapsulation |
| State | Medium | High | Medium | State machines |
| Template Method | Low | Medium | High | Algorithm frameworks |
| Chain of Responsibility | Medium | High | Medium | Request processing |
| Iterator | Low | Medium | High | Collection traversal |

## Best Practices

1. **Choose the Right Pattern**: Consider the specific communication problem you're solving.

2. **Keep It Simple**: Don't over-engineer. Use the simplest pattern that works.

3. **Consider Performance**: Some patterns may add overhead.

4. **Maintain Consistency**: Use patterns consistently throughout your codebase.

5. **Document Your Choices**: Always document why you chose a particular pattern.

## Common Anti-Patterns

1. **Observer Memory Leaks**: Not properly detaching observers.
2. **Strategy Overuse**: Creating strategies for simple operations.
3. **Command Complexity**: Making commands too complex.
4. **State Explosion**: Creating too many state classes.

## References

- Design Patterns: Elements of Reusable Object-Oriented Software (GoF)
- Head First Design Patterns
- Clean Code by Robert C. Martin
