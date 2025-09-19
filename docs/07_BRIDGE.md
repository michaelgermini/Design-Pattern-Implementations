# Bridge Pattern

## Overview
The Bridge pattern decouples an abstraction from its implementation so that both can vary independently. It provides a way to separate interface hierarchy from implementation hierarchy, allowing both to evolve independently.

## Intent
- Decouple abstraction from implementation
- Allow both abstraction and implementation to vary independently
- Avoid permanent binding between abstraction and implementation
- Provide a way to extend both abstraction and implementation independently

## Object Creation Mechanism
The Bridge pattern uses a **composition-based decoupling** mechanism:
- **Abstraction**: Defines the interface for the abstraction
- **Refined Abstraction**: Extends the abstraction interface
- **Implementor**: Defines the interface for implementation classes
- **Concrete Implementor**: Implements the implementor interface

## Structure

```java
// Implementor interface
public interface Implementor {
    void operationImpl();
}

// Concrete implementor
public class ConcreteImplementorA implements Implementor {
    @Override
    public void operationImpl() {
        System.out.println("ConcreteImplementorA operation");
    }
}

public class ConcreteImplementorB implements Implementor {
    @Override
    public void operationImpl() {
        System.out.println("ConcreteImplementorB operation");
    }
}

// Abstraction
public abstract class Abstraction {
    protected Implementor implementor;
    
    public Abstraction(Implementor implementor) {
        this.implementor = implementor;
    }
    
    public abstract void operation();
}

// Refined abstraction
public class RefinedAbstraction extends Abstraction {
    public RefinedAbstraction(Implementor implementor) {
        super(implementor);
    }
    
    @Override
    public void operation() {
        implementor.operationImpl();
    }
}
```

## Implementation Examples

### Drawing API Bridge
```java
// Implementor interface for drawing APIs
public interface DrawingAPI {
    void drawCircle(int x, int y, int radius);
    void drawRectangle(int x, int y, int width, int height);
}

// Concrete implementors for different drawing APIs
public class DrawingAPI1 implements DrawingAPI {
    @Override
    public void drawCircle(int x, int y, int radius) {
        System.out.println("API1: Drawing circle at (" + x + "," + y + ") with radius " + radius);
    }
    
    @Override
    public void drawRectangle(int x, int y, int width, int height) {
        System.out.println("API1: Drawing rectangle at (" + x + "," + y + ") with width " + width + " and height " + height);
    }
}

public class DrawingAPI2 implements DrawingAPI {
    @Override
    public void drawCircle(int x, int y, int radius) {
        System.out.println("API2: Drawing circle at (" + x + "," + y + ") with radius " + radius);
    }
    
    @Override
    public void drawRectangle(int x, int y, int width, int height) {
        System.out.println("API2: Drawing rectangle at (" + x + "," + y + ") with width " + width + " and height " + height);
    }
}

// Abstraction for shapes
public abstract class Shape {
    protected DrawingAPI drawingAPI;
    
    public Shape(DrawingAPI drawingAPI) {
        this.drawingAPI = drawingAPI;
    }
    
    public abstract void draw();
    public abstract void resizeByPercentage(double percentage);
}

// Refined abstractions
public class Circle extends Shape {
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
    
    @Override
    public void resizeByPercentage(double percentage) {
        radius = (int) (radius * percentage);
    }
}

public class Rectangle extends Shape {
    private int x, y, width, height;
    
    public Rectangle(int x, int y, int width, int height, DrawingAPI drawingAPI) {
        super(drawingAPI);
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }
    
    @Override
    public void draw() {
        drawingAPI.drawRectangle(x, y, width, height);
    }
    
    @Override
    public void resizeByPercentage(double percentage) {
        width = (int) (width * percentage);
        height = (int) (height * percentage);
    }
}
```

### Remote Control Bridge
```java
// Implementor interface for device control
public interface Device {
    void turnOn();
    void turnOff();
    void setChannel(int channel);
    void setVolume(int volume);
    boolean isOn();
}

// Concrete implementors for different devices
public class TV implements Device {
    private boolean on = false;
    private int channel = 1;
    private int volume = 50;
    
    @Override
    public void turnOn() {
        on = true;
        System.out.println("TV is turned on");
    }
    
    @Override
    public void turnOff() {
        on = false;
        System.out.println("TV is turned off");
    }
    
    @Override
    public void setChannel(int channel) {
        this.channel = channel;
        System.out.println("TV channel set to " + channel);
    }
    
    @Override
    public void setVolume(int volume) {
        this.volume = volume;
        System.out.println("TV volume set to " + volume);
    }
    
    @Override
    public boolean isOn() {
        return on;
    }
}

public class Radio implements Device {
    private boolean on = false;
    private int channel = 1;
    private int volume = 30;
    
    @Override
    public void turnOn() {
        on = true;
        System.out.println("Radio is turned on");
    }
    
    @Override
    public void turnOff() {
        on = false;
        System.out.println("Radio is turned off");
    }
    
    @Override
    public void setChannel(int channel) {
        this.channel = channel;
        System.out.println("Radio frequency set to " + channel);
    }
    
    @Override
    public void setVolume(int volume) {
        this.volume = volume;
        System.out.println("Radio volume set to " + volume);
    }
    
    @Override
    public boolean isOn() {
        return on;
    }
}

// Abstraction for remote controls
public abstract class RemoteControl {
    protected Device device;
    
    public RemoteControl(Device device) {
        this.device = device;
    }
    
    public abstract void togglePower();
    public abstract void channelUp();
    public abstract void channelDown();
    public abstract void volumeUp();
    public abstract void volumeDown();
}

// Refined abstractions
public class BasicRemoteControl extends RemoteControl {
    public BasicRemoteControl(Device device) {
        super(device);
    }
    
    @Override
    public void togglePower() {
        if (device.isOn()) {
            device.turnOff();
        } else {
            device.turnOn();
        }
    }
    
    @Override
    public void channelUp() {
        if (device.isOn()) {
            device.setChannel(device.getChannel() + 1);
        }
    }
    
    @Override
    public void channelDown() {
        if (device.isOn()) {
            device.setChannel(device.getChannel() - 1);
        }
    }
    
    @Override
    public void volumeUp() {
        if (device.isOn()) {
            device.setVolume(device.getVolume() + 10);
        }
    }
    
    @Override
    public void volumeDown() {
        if (device.isOn()) {
            device.setVolume(device.getVolume() - 10);
        }
    }
}

public class AdvancedRemoteControl extends RemoteControl {
    public AdvancedRemoteControl(Device device) {
        super(device);
    }
    
    @Override
    public void togglePower() {
        if (device.isOn()) {
            device.turnOff();
        } else {
            device.turnOn();
        }
    }
    
    @Override
    public void channelUp() {
        if (device.isOn()) {
            device.setChannel(device.getChannel() + 1);
        }
    }
    
    @Override
    public void channelDown() {
        if (device.isOn()) {
            device.setChannel(device.getChannel() - 1);
        }
    }
    
    @Override
    public void volumeUp() {
        if (device.isOn()) {
            device.setVolume(device.getVolume() + 10);
        }
    }
    
    @Override
    public void volumeDown() {
        if (device.isOn()) {
            device.setVolume(device.getVolume() - 10);
        }
    }
    
    public void mute() {
        if (device.isOn()) {
            device.setVolume(0);
            System.out.println("Device muted");
        }
    }
}
```

## Usage Examples

### Drawing Shapes
```java
// Using the bridge pattern for drawing
DrawingAPI api1 = new DrawingAPI1();
DrawingAPI api2 = new DrawingAPI2();

Shape circle1 = new Circle(1, 2, 3, api1);
Shape circle2 = new Circle(5, 7, 11, api2);
Shape rectangle1 = new Rectangle(1, 2, 3, 4, api1);
Shape rectangle2 = new Rectangle(5, 7, 11, 13, api2);

circle1.draw();
circle2.draw();
rectangle1.draw();
rectangle2.draw();
```

### Remote Control Usage
```java
// Using the bridge pattern for remote controls
Device tv = new TV();
Device radio = new Radio();

RemoteControl basicTVRemote = new BasicRemoteControl(tv);
RemoteControl advancedTVRemote = new AdvancedRemoteControl(tv);
RemoteControl basicRadioRemote = new BasicRemoteControl(radio);

basicTVRemote.togglePower();
basicTVRemote.channelUp();
basicTVRemote.volumeUp();

advancedTVRemote.togglePower();
advancedTVRemote.channelUp();
advancedTVRemote.volumeUp();
((AdvancedRemoteControl) advancedTVRemote).mute();

basicRadioRemote.togglePower();
basicRadioRemote.channelUp();
basicRadioRemote.volumeUp();
```

## When to Use

### ✅ Use Bridge When:
- You want to avoid permanent binding between abstraction and implementation
- Both abstraction and implementation should be extensible by subclassing
- Changes in implementation should not affect client code
- You want to hide implementation details from clients
- You have a proliferation of classes due to inheritance

### ❌ Don't Use Bridge When:
- You have a stable implementation that won't change
- You have a simple abstraction with only one implementation
- You want to avoid the complexity of additional classes
- The abstraction and implementation are tightly coupled

## Benefits
- **Decoupling**: Separates abstraction from implementation
- **Extensibility**: Both abstraction and implementation can be extended independently
- **Hiding Details**: Implementation details are hidden from clients
- **Single Responsibility**: Each class has a single responsibility
- **Open/Closed Principle**: Open for extension, closed for modification

## Drawbacks
- **Complexity**: Adds more classes and complexity
- **Indirection**: Makes the code flow less obvious
- **Performance**: Slight performance overhead due to indirection
- **Learning Curve**: Can be difficult to understand initially

## Best Practices

### 1. Use Composition Over Inheritance
```java
// Good: Use composition
public abstract class Abstraction {
    protected Implementor implementor;
    
    public Abstraction(Implementor implementor) {
        this.implementor = implementor;
    }
}

// Avoid: Use inheritance for implementation
public abstract class BadAbstraction extends Implementor {
    // This creates tight coupling
}
```

### 2. Keep Implementations Simple
```java
// Good: Simple implementation
public class SimpleImplementor implements Implementor {
    @Override
    public void operationImpl() {
        // Simple, focused implementation
        System.out.println("Simple operation");
    }
}

// Avoid: Complex implementation with multiple responsibilities
public class ComplexImplementor implements Implementor {
    @Override
    public void operationImpl() {
        // Don't put complex business logic here
        complexBusinessLogic();
        dataProcessing();
        networkCommunication();
    }
}
```

### 3. Use Dependency Injection
```java
// Good: Use dependency injection
public class Client {
    private Abstraction abstraction;
    
    public Client(Implementor implementor) {
        this.abstraction = new RefinedAbstraction(implementor);
    }
    
    public void useAbstraction() {
        abstraction.operation();
    }
}
```

## Testing Considerations

### Testing Bridge Pattern
```java
@Test
public void testBridgePattern() {
    // Create mock implementor
    Implementor mockImplementor = mock(Implementor.class);
    
    // Create abstraction with mock
    Abstraction abstraction = new RefinedAbstraction(mockImplementor);
    
    // Test the abstraction
    abstraction.operation();
    
    // Verify the implementor was called
    verify(mockImplementor).operationImpl();
}

@Test
public void testDifferentImplementations() {
    Implementor impl1 = new ConcreteImplementorA();
    Implementor impl2 = new ConcreteImplementorB();
    
    Abstraction abs1 = new RefinedAbstraction(impl1);
    Abstraction abs2 = new RefinedAbstraction(impl2);
    
    // Both should work with different implementations
    assertDoesNotThrow(() -> abs1.operation());
    assertDoesNotThrow(() -> abs2.operation());
}
```

## Related Patterns
- **Adapter**: Changes interface while Bridge separates abstraction from implementation
- **Strategy**: Similar to Bridge but focuses on algorithms
- **State**: Similar to Bridge but focuses on object state
- **Template Method**: Defines algorithm skeleton while Bridge separates concerns

## Real-World Examples
- **GUI Frameworks**: Separating window abstraction from platform implementation
- **Database Access**: Separating data access abstraction from database implementation
- **Device Drivers**: Separating device abstraction from hardware implementation
- **Plugin Systems**: Separating plugin abstraction from implementation
- **Cross-Platform Applications**: Separating application logic from platform-specific code

## Performance Considerations
- **Method Call Overhead**: Minimal overhead for method delegation
- **Memory Usage**: Additional object for the bridge
- **Object Creation**: One-time cost for bridge creation
- **Method Delegation**: Fast delegation to implementor

## Anti-Patterns to Avoid

### 1. Over-Engineering
```java
// Don't use Bridge for simple cases
public class SimpleAbstraction {
    private SimpleImplementor implementor;
    
    public void operation() {
        implementor.simpleOperation(); // Too simple for Bridge
    }
}
```

### 2. Tight Coupling
```java
// Don't create tight coupling between abstraction and implementation
public class BadAbstraction {
    private ConcreteImplementorA implementor; // Specific implementation
    
    public void operation() {
        implementor.operationImpl();
    }
}
```

### 3. Complex Implementations
```java
// Don't put complex logic in implementations
public class ComplexImplementor implements Implementor {
    @Override
    public void operationImpl() {
        // Don't put complex business logic here
        complexBusinessLogic();
        dataProcessing();
        networkCommunication();
    }
}
```

## Advanced Patterns

### Bridge with Factory
```java
public class BridgeFactory {
    public static Abstraction createAbstraction(String type, Implementor implementor) {
        switch (type) {
            case "refined":
                return new RefinedAbstraction(implementor);
            case "advanced":
                return new AdvancedAbstraction(implementor);
            default:
                throw new IllegalArgumentException("Unknown abstraction type: " + type);
        }
    }
}
```

### Bridge with Registry
```java
public class ImplementorRegistry {
    private static final Map<String, Implementor> registry = new HashMap<>();
    
    static {
        registry.put("impl1", new ConcreteImplementorA());
        registry.put("impl2", new ConcreteImplementorB());
    }
    
    public static Implementor getImplementor(String type) {
        Implementor implementor = registry.get(type);
        if (implementor == null) {
            throw new IllegalArgumentException("Unknown implementor type: " + type);
        }
        return implementor;
    }
}
```

## Summary
The Bridge pattern is essential for decoupling abstraction from implementation, allowing both to vary independently. It's particularly useful when you have multiple implementations of an abstraction and want to avoid the complexity of inheritance hierarchies. The pattern promotes loose coupling and follows the Open/Closed Principle.
