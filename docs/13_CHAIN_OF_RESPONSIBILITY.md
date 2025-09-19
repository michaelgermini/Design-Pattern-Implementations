# Chain of Responsibility Pattern

## Overview
The Chain of Responsibility pattern passes requests along a chain of handlers until one of them handles the request. It allows you to send requests to a chain of objects without knowing which object will handle the request.

## Intent
- Pass requests along a chain of handlers until one handles it
- Avoid coupling the sender of a request to its receiver
- Allow multiple objects to handle a request
- Provide flexibility in assigning responsibilities to objects

## Object Creation Mechanism
The Chain of Responsibility pattern uses a **linked handler chain** mechanism:
- **Handler Interface**: Defines the interface for handling requests
- **Concrete Handlers**: Implement the handler interface and decide whether to handle the request or pass it to the next handler
- **Client**: Initiates requests to the chain
- **Chain Builder**: Constructs the chain of handlers

## Structure

```java
// Handler interface
public abstract class Handler {
    protected Handler successor;
    
    public void setSuccessor(Handler successor) {
        this.successor = successor;
    }
    
    public abstract void handleRequest(int request);
}

// Concrete handlers
public class ConcreteHandlerA extends Handler {
    @Override
    public void handleRequest(int request) {
        if (request >= 0 && request < 10) {
            System.out.println("ConcreteHandlerA handled request " + request);
        } else if (successor != null) {
            successor.handleRequest(request);
        }
    }
}

public class ConcreteHandlerB extends Handler {
    @Override
    public void handleRequest(int request) {
        if (request >= 10 && request < 20) {
            System.out.println("ConcreteHandlerB handled request " + request);
        } else if (successor != null) {
            successor.handleRequest(request);
        }
    }
}

public class ConcreteHandlerC extends Handler {
    @Override
    public void handleRequest(int request) {
        if (request >= 20 && request < 30) {
            System.out.println("ConcreteHandlerC handled request " + request);
        } else if (successor != null) {
            successor.handleRequest(request);
        } else {
            System.out.println("No handler found for request " + request);
        }
    }
}
```

## Implementation Examples

### Support Ticket System
```java
// Handler interface for support tickets
public abstract class SupportHandler {
    protected SupportHandler nextHandler;
    protected int level;
    
    public SupportHandler(int level) {
        this.level = level;
    }
    
    public void setNextHandler(SupportHandler nextHandler) {
        this.nextHandler = nextHandler;
    }
    
    public abstract void handleRequest(SupportTicket ticket);
    
    protected void passToNext(SupportTicket ticket) {
        if (nextHandler != null) {
            nextHandler.handleRequest(ticket);
        } else {
            System.out.println("No handler available for ticket: " + ticket.getDescription());
        }
    }
}

// Support ticket class
public class SupportTicket {
    private int level;
    private String description;
    private String customerId;
    
    public SupportTicket(int level, String description, String customerId) {
        this.level = level;
        this.description = description;
        this.customerId = customerId;
    }
    
    public int getLevel() { return level; }
    public String getDescription() { return description; }
    public String getCustomerId() { return customerId; }
}

// Concrete handlers
public class Level1Support extends SupportHandler {
    public Level1Support() {
        super(1);
    }
    
    @Override
    public void handleRequest(SupportTicket ticket) {
        if (ticket.getLevel() <= level) {
            System.out.println("Level 1 Support: Handling ticket - " + ticket.getDescription());
            System.out.println("Customer ID: " + ticket.getCustomerId());
            System.out.println("Resolution: Basic troubleshooting completed");
        } else {
            passToNext(ticket);
        }
    }
}

public class Level2Support extends SupportHandler {
    public Level2Support() {
        super(2);
    }
    
    @Override
    public void handleRequest(SupportTicket ticket) {
        if (ticket.getLevel() <= level) {
            System.out.println("Level 2 Support: Handling ticket - " + ticket.getDescription());
            System.out.println("Customer ID: " + ticket.getCustomerId());
            System.out.println("Resolution: Advanced troubleshooting completed");
        } else {
            passToNext(ticket);
        }
    }
}

public class Level3Support extends SupportHandler {
    public Level3Support() {
        super(3);
    }
    
    @Override
    public void handleRequest(SupportTicket ticket) {
        if (ticket.getLevel() <= level) {
            System.out.println("Level 3 Support: Handling ticket - " + ticket.getDescription());
            System.out.println("Customer ID: " + ticket.getCustomerId());
            System.out.println("Resolution: Escalated to development team");
        } else {
            passToNext(ticket);
        }
    }
}

public class ManagerSupport extends SupportHandler {
    public ManagerSupport() {
        super(4);
    }
    
    @Override
    public void handleRequest(SupportTicket ticket) {
        System.out.println("Manager Support: Handling ticket - " + ticket.getDescription());
        System.out.println("Customer ID: " + ticket.getCustomerId());
        System.out.println("Resolution: Manager intervention required");
    }
}
```

### Logging System
```java
// Handler interface for logging
public abstract class LogHandler {
    protected LogHandler nextHandler;
    protected LogLevel level;
    
    public LogHandler(LogLevel level) {
        this.level = level;
    }
    
    public void setNextHandler(LogHandler nextHandler) {
        this.nextHandler = nextHandler;
    }
    
    public void log(LogLevel level, String message) {
        if (this.level.ordinal() <= level.ordinal()) {
            write(message);
        }
        if (nextHandler != null) {
            nextHandler.log(level, message);
        }
    }
    
    protected abstract void write(String message);
}

// Log levels
public enum LogLevel {
    DEBUG, INFO, WARNING, ERROR
}

// Concrete handlers
public class ConsoleLogger extends LogHandler {
    public ConsoleLogger(LogLevel level) {
        super(level);
    }
    
    @Override
    protected void write(String message) {
        System.out.println("Console: " + message);
    }
}

public class FileLogger extends LogHandler {
    private String filename;
    
    public FileLogger(LogLevel level, String filename) {
        super(level);
        this.filename = filename;
    }
    
    @Override
    protected void write(String message) {
        System.out.println("File (" + filename + "): " + message);
    }
}

public class EmailLogger extends LogHandler {
    private String email;
    
    public EmailLogger(LogLevel level, String email) {
        super(level);
        this.email = email;
    }
    
    @Override
    protected void write(String message) {
        System.out.println("Email to " + email + ": " + message);
    }
}
```

## Usage Examples

### Support Ticket System
```java
// Using the chain of responsibility for support tickets
Level1Support level1 = new Level1Support();
Level2Support level2 = new Level2Support();
Level3Support level3 = new Level3Support();
ManagerSupport manager = new ManagerSupport();

// Build the chain
level1.setNextHandler(level2);
level2.setNextHandler(level3);
level3.setNextHandler(manager);

// Create tickets with different levels
SupportTicket ticket1 = new SupportTicket(1, "Password reset", "CUST001");
SupportTicket ticket2 = new SupportTicket(2, "Database connection issue", "CUST002");
SupportTicket ticket3 = new SupportTicket(3, "Critical system failure", "CUST003");
SupportTicket ticket4 = new SupportTicket(4, "Billing dispute", "CUST004");

// Process tickets
System.out.println("=== Processing Support Tickets ===");
level1.handleRequest(ticket1);
System.out.println();
level1.handleRequest(ticket2);
System.out.println();
level1.handleRequest(ticket3);
System.out.println();
level1.handleRequest(ticket4);
```

### Logging System
```java
// Using the chain of responsibility for logging
ConsoleLogger console = new ConsoleLogger(LogLevel.DEBUG);
FileLogger file = new FileLogger(LogLevel.INFO, "app.log");
EmailLogger email = new EmailLogger(LogLevel.ERROR, "admin@company.com");

// Build the chain
console.setNextHandler(file);
file.setNextHandler(email);

// Log messages with different levels
System.out.println("=== Logging Messages ===");
console.log(LogLevel.DEBUG, "Debug message");
console.log(LogLevel.INFO, "Info message");
console.log(LogLevel.WARNING, "Warning message");
console.log(LogLevel.ERROR, "Error message");
```

## When to Use

### ✅ Use Chain of Responsibility When:
- You want to process requests by multiple objects
- You want to avoid coupling the sender to specific receivers
- You want to dynamically change the chain of handlers
- You have multiple objects that can handle a request
- You want to provide fallback handling

### ❌ Don't Use Chain of Responsibility When:
- You have a fixed set of handlers that don't change
- You need to guarantee that a request will be handled
- You want to handle requests in a specific order
- You have simple request handling logic

## Benefits
- **Loose Coupling**: Sender doesn't need to know about specific receivers
- **Flexibility**: Easy to add or remove handlers from the chain
- **Single Responsibility**: Each handler has a single responsibility
- **Open/Closed Principle**: Easy to extend with new handlers
- **Fallback Handling**: Provides default handling for unhandled requests

## Drawbacks
- **No Guarantee**: No guarantee that a request will be handled
- **Performance**: May traverse the entire chain for unhandled requests
- **Debugging**: Can be difficult to debug chain behavior
- **Order Dependency**: Order of handlers in the chain matters

## Best Practices

### 1. Define Clear Handler Responsibilities
```java
// Good: Clear responsibility boundaries
public class ClearHandler extends Handler {
    private int minValue;
    private int maxValue;
    
    public ClearHandler(int minValue, int maxValue) {
        this.minValue = minValue;
        this.maxValue = maxValue;
    }
    
    @Override
    public void handleRequest(int request) {
        if (request >= minValue && request <= maxValue) {
            // Handle the request
            System.out.println("Handled request: " + request);
        } else if (successor != null) {
            successor.handleRequest(request);
        }
    }
}

// Avoid: Unclear responsibility boundaries
public class UnclearHandler extends Handler {
    @Override
    public void handleRequest(int request) {
        // Don't have unclear conditions
        if (someComplexCondition()) {
            // Handle request
        } else {
            // Pass to next
        }
    }
}
```

### 2. Provide Fallback Handling
```java
public class FallbackHandler extends Handler {
    @Override
    public void handleRequest(int request) {
        if (canHandle(request)) {
            handle(request);
        } else if (successor != null) {
            successor.handleRequest(request);
        } else {
            // Fallback handling
            System.out.println("No handler found for request: " + request);
            // Log the unhandled request
            // Send to default handler
        }
    }
}
```

### 3. Use Builder Pattern for Chain Construction
```java
public class ChainBuilder {
    private Handler firstHandler;
    private Handler currentHandler;
    
    public ChainBuilder addHandler(Handler handler) {
        if (firstHandler == null) {
            firstHandler = handler;
            currentHandler = handler;
        } else {
            currentHandler.setSuccessor(handler);
            currentHandler = handler;
        }
        return this;
    }
    
    public Handler build() {
        return firstHandler;
    }
}
```

## Testing Considerations

### Testing Chain of Responsibility
```java
@Test
public void testChainOfResponsibility() {
    Handler handlerA = new ConcreteHandlerA();
    Handler handlerB = new ConcreteHandlerB();
    Handler handlerC = new ConcreteHandlerC();
    
    handlerA.setSuccessor(handlerB);
    handlerB.setSuccessor(handlerC);
    
    // Test that requests are handled by appropriate handlers
    handlerA.handleRequest(5);  // Should be handled by A
    handlerA.handleRequest(15); // Should be handled by B
    handlerA.handleRequest(25); // Should be handled by C
    handlerA.handleRequest(35); // Should not be handled
}

@Test
public void testSupportTicketChain() {
    Level1Support level1 = new Level1Support();
    Level2Support level2 = new Level2Support();
    ManagerSupport manager = new ManagerSupport();
    
    level1.setNextHandler(level2);
    level2.setNextHandler(manager);
    
    SupportTicket ticket = new SupportTicket(2, "Test ticket", "CUST001");
    
    // Should be handled by Level2Support
    assertDoesNotThrow(() -> level1.handleRequest(ticket));
}
```

## Related Patterns
- **Command**: Can use Chain of Responsibility to handle commands
- **Composite**: Can use Chain of Responsibility to handle composite operations
- **Decorator**: Similar structure but focuses on adding behavior
- **Observer**: Alternative for handling events

## Real-World Examples
- **Support Systems**: Escalating support tickets
- **Logging Systems**: Multiple log handlers
- **Event Handling**: GUI event processing
- **Middleware**: Request processing pipelines
- **Exception Handling**: Exception handler chains

## Performance Considerations
- **Chain Traversal**: Cost of traversing the chain
- **Handler Creation**: Cost of creating handler objects
- **Memory Usage**: Additional objects for the chain
- **Request Processing**: Time to find appropriate handler

## Anti-Patterns to Avoid

### 1. Infinite Chain
```java
// Don't create circular references
public class BadHandler extends Handler {
    @Override
    public void handleRequest(int request) {
        // Don't create infinite loops
        if (someCondition()) {
            handleRequest(request); // Infinite recursion!
        }
    }
}
```

### 2. Unclear Chain Order
```java
// Don't have unclear chain construction
public class UnclearChain {
    public void buildChain() {
        // Don't have unclear order of handlers
        handler1.setSuccessor(handler3);
        handler2.setSuccessor(handler1);
        handler3.setSuccessor(handler2);
        // Confusing chain order
    }
}
```

### 3. Missing Fallback
```java
// Don't forget fallback handling
public class NoFallbackHandler extends Handler {
    @Override
    public void handleRequest(int request) {
        if (canHandle(request)) {
            handle(request);
        } else if (successor != null) {
            successor.handleRequest(request);
        }
        // No fallback - request might be lost
    }
}
```

## Advanced Patterns

### Chain with Priority
```java
public abstract class PriorityHandler extends Handler {
    protected int priority;
    
    public PriorityHandler(int priority) {
        this.priority = priority;
    }
    
    public int getPriority() {
        return priority;
    }
}

public class PriorityChainBuilder {
    private List<PriorityHandler> handlers = new ArrayList<>();
    
    public PriorityChainBuilder addHandler(PriorityHandler handler) {
        handlers.add(handler);
        return this;
    }
    
    public Handler build() {
        // Sort by priority
        handlers.sort((a, b) -> Integer.compare(a.getPriority(), b.getPriority()));
        
        // Build chain
        for (int i = 0; i < handlers.size() - 1; i++) {
            handlers.get(i).setSuccessor(handlers.get(i + 1));
        }
        
        return handlers.isEmpty() ? null : handlers.get(0);
    }
}
```

### Chain with Context
```java
public class RequestContext {
    private Map<String, Object> data = new HashMap<>();
    
    public void setData(String key, Object value) {
        data.put(key, value);
    }
    
    public Object getData(String key) {
        return data.get(key);
    }
}

public abstract class ContextHandler extends Handler {
    public abstract void handleRequest(RequestContext context);
}
```

## Summary
The Chain of Responsibility pattern is essential for processing requests through multiple handlers without coupling the sender to specific receivers. It provides flexibility in handling requests and allows for dynamic chain construction, making it particularly useful for support systems, logging, and event processing.
