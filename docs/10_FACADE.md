# Facade Pattern

## Overview
The Facade pattern provides a unified interface to a set of interfaces in a subsystem. It defines a higher-level interface that makes the subsystem easier to use.

## Intent
- Provide a unified interface to a set of interfaces in a subsystem
- Define a higher-level interface that makes the subsystem easier to use
- Reduce dependencies between subsystems and clients
- Simplify complex subsystem interactions

## Object Creation Mechanism
The Facade pattern uses a **unified interface** mechanism:
- **Facade**: Provides a simplified interface to the subsystem
- **Subsystem Classes**: Implement subsystem functionality
- **Client**: Uses the facade to interact with the subsystem
- **Complex Dependencies**: Hidden behind the facade interface

## Structure

```java
// Subsystem classes
public class SubsystemA {
    public void operationA() {
        System.out.println("SubsystemA operation");
    }
}

public class SubsystemB {
    public void operationB() {
        System.out.println("SubsystemB operation");
    }
}

public class SubsystemC {
    public void operationC() {
        System.out.println("SubsystemC operation");
    }
}

// Facade class
public class Facade {
    private SubsystemA subsystemA;
    private SubsystemB subsystemB;
    private SubsystemC subsystemC;
    
    public Facade() {
        this.subsystemA = new SubsystemA();
        this.subsystemB = new SubsystemB();
        this.subsystemC = new SubsystemC();
    }
    
    public void operation1() {
        System.out.println("Facade operation1:");
        subsystemA.operationA();
        subsystemB.operationB();
    }
    
    public void operation2() {
        System.out.println("Facade operation2:");
        subsystemB.operationB();
        subsystemC.operationC();
    }
}

// Client
public class Client {
    public static void main(String[] args) {
        Facade facade = new Facade();
        facade.operation1();
        facade.operation2();
    }
}
```

## Implementation Examples

### Computer Startup Facade
```java
// Subsystem classes for computer components
public class CPU {
    public void freeze() {
        System.out.println("CPU: Freezing...");
    }
    
    public void jump(long position) {
        System.out.println("CPU: Jumping to position " + position);
    }
    
    public void execute() {
        System.out.println("CPU: Executing...");
    }
}

public class Memory {
    public void load(long position, byte[] data) {
        System.out.println("Memory: Loading data at position " + position);
    }
}

public class HardDrive {
    public byte[] read(long lba, int size) {
        System.out.println("HardDrive: Reading " + size + " bytes from LBA " + lba);
        return new byte[size];
    }
}

public class ComputerFacade {
    private CPU cpu;
    private Memory memory;
    private HardDrive hardDrive;
    
    public ComputerFacade() {
        this.cpu = new CPU();
        this.memory = new Memory();
        this.hardDrive = new HardDrive();
    }
    
    public void start() {
        System.out.println("=== Computer Starting ===");
        cpu.freeze();
        memory.load(0, hardDrive.read(0, 1024));
        cpu.jump(0);
        cpu.execute();
        System.out.println("=== Computer Started ===");
    }
    
    public void shutdown() {
        System.out.println("=== Computer Shutting Down ===");
        // Shutdown logic here
        System.out.println("=== Computer Shut Down ===");
    }
}
```

### Home Theater Facade
```java
// Subsystem classes for home theater components
public class Amplifier {
    public void on() {
        System.out.println("Amplifier: Turning on");
    }
    
    public void setVolume(int level) {
        System.out.println("Amplifier: Setting volume to " + level);
    }
    
    public void off() {
        System.out.println("Amplifier: Turning off");
    }
}

public class Tuner {
    public void on() {
        System.out.println("Tuner: Turning on");
    }
    
    public void off() {
        System.out.println("Tuner: Turning off");
    }
}

public class DvdPlayer {
    public void on() {
        System.out.println("DVD Player: Turning on");
    }
    
    public void play(String movie) {
        System.out.println("DVD Player: Playing " + movie);
    }
    
    public void stop() {
        System.out.println("DVD Player: Stopping");
    }
    
    public void eject() {
        System.out.println("DVD Player: Ejecting");
    }
    
    public void off() {
        System.out.println("DVD Player: Turning off");
    }
}

public class CdPlayer {
    public void on() {
        System.out.println("CD Player: Turning on");
    }
    
    public void play(String cd) {
        System.out.println("CD Player: Playing " + cd);
    }
    
    public void off() {
        System.out.println("CD Player: Turning off");
    }
}

public class Projector {
    public void on() {
        System.out.println("Projector: Turning on");
    }
    
    public void wideScreenMode() {
        System.out.println("Projector: Setting wide screen mode");
    }
    
    public void off() {
        System.out.println("Projector: Turning off");
    }
}

public class TheaterLights {
    public void dim(int level) {
        System.out.println("Theater Lights: Dimming to " + level + "%");
    }
    
    public void on() {
        System.out.println("Theater Lights: Turning on");
    }
}

public class Screen {
    public void down() {
        System.out.println("Screen: Going down");
    }
    
    public void up() {
        System.out.println("Screen: Going up");
    }
}

public class PopcornPopper {
    public void on() {
        System.out.println("Popcorn Popper: Turning on");
    }
    
    public void pop() {
        System.out.println("Popcorn Popper: Popping popcorn");
    }
    
    public void off() {
        System.out.println("Popcorn Popper: Turning off");
    }
}

// Home theater facade
public class HomeTheaterFacade {
    private Amplifier amp;
    private Tuner tuner;
    private DvdPlayer dvd;
    private CdPlayer cd;
    private Projector projector;
    private TheaterLights lights;
    private Screen screen;
    private PopcornPopper popper;
    
    public HomeTheaterFacade() {
        this.amp = new Amplifier();
        this.tuner = new Tuner();
        this.dvd = new DvdPlayer();
        this.cd = new CdPlayer();
        this.projector = new Projector();
        this.lights = new TheaterLights();
        this.screen = new Screen();
        this.popper = new PopcornPopper();
    }
    
    public void watchMovie(String movie) {
        System.out.println("=== Getting ready to watch " + movie + " ===");
        popper.on();
        popper.pop();
        lights.dim(10);
        screen.down();
        projector.on();
        projector.wideScreenMode();
        amp.on();
        amp.setVolume(5);
        dvd.on();
        dvd.play(movie);
    }
    
    public void endMovie() {
        System.out.println("=== Shutting movie theater down ===");
        popper.off();
        lights.on();
        screen.up();
        projector.off();
        amp.off();
        dvd.stop();
        dvd.eject();
        dvd.off();
    }
    
    public void listenToCd(String cdTitle) {
        System.out.println("=== Getting ready to listen to " + cdTitle + " ===");
        lights.on();
        amp.on();
        amp.setVolume(5);
        cd.on();
        cd.play(cdTitle);
    }
    
    public void endCd() {
        System.out.println("=== Shutting CD player down ===");
        amp.off();
        cd.off();
    }
    
    public void listenToRadio(double frequency) {
        System.out.println("=== Getting ready to listen to radio ===");
        tuner.on();
        amp.on();
        amp.setVolume(5);
        tuner.off();
    }
    
    public void endRadio() {
        System.out.println("=== Shutting radio down ===");
        tuner.off();
        amp.off();
    }
}
```

## Usage Examples

### Computer Startup
```java
// Using the facade pattern for computer startup
ComputerFacade computer = new ComputerFacade();

// Simple interface for complex operations
computer.start();
System.out.println();
computer.shutdown();
```

### Home Theater Usage
```java
// Using the facade pattern for home theater
HomeTheaterFacade homeTheater = new HomeTheaterFacade();

// Watch a movie with simple interface
homeTheater.watchMovie("Raiders of the Lost Ark");
System.out.println();
homeTheater.endMovie();

System.out.println();

// Listen to music with simple interface
homeTheater.listenToCd("Greatest Hits");
System.out.println();
homeTheater.endCd();

System.out.println();

// Listen to radio with simple interface
homeTheater.listenToRadio(88.5);
System.out.println();
homeTheater.endRadio();
```

## When to Use

### ✅ Use Facade When:
- You want to provide a simple interface to a complex subsystem
- You want to decouple clients from subsystem classes
- You want to layer your subsystems
- You want to reduce dependencies between subsystems
- You want to provide a unified interface to multiple subsystems

### ❌ Don't Use Facade When:
- You have a simple subsystem with few classes
- You want to expose all subsystem functionality
- You want to maintain tight coupling between clients and subsystems
- You want to avoid the overhead of an additional layer

## Benefits
- **Simplification**: Provides a simple interface to complex subsystems
- **Decoupling**: Reduces dependencies between clients and subsystems
- **Easier Maintenance**: Changes to subsystem don't affect clients
- **Better Organization**: Groups related functionality together
- **Improved Readability**: Makes code easier to understand

## Drawbacks
- **Indirection**: Adds an additional layer of abstraction
- **Limited Functionality**: May not expose all subsystem features
- **Performance**: Slight overhead due to additional method calls
- **Complexity**: Can become complex if facade grows too large

## Best Practices

### 1. Keep Facades Simple
```java
// Good: Simple, focused facade
public class SimpleFacade {
    private SubsystemA subsystemA;
    private SubsystemB subsystemB;
    
    public void simpleOperation() {
        subsystemA.operationA();
        subsystemB.operationB();
    }
}

// Avoid: Complex facade with too many responsibilities
public class ComplexFacade {
    // Don't put complex business logic in facade
    public void complexOperation() {
        complexBusinessLogic();
        dataProcessing();
        networkCommunication();
        // Too many responsibilities
    }
}
```

### 2. Use Meaningful Method Names
```java
// Good: Descriptive method names
public class GoodFacade {
    public void startComputer() {
        // Clear what it does
    }
    
    public void watchMovie(String movie) {
        // Clear what it does
    }
}

// Avoid: Generic method names
public class BadFacade {
    public void operation1() {
        // Not descriptive
    }
    
    public void doSomething() {
        // Not descriptive
    }
}
```

### 3. Handle Errors Appropriately
```java
public class RobustFacade {
    private SubsystemA subsystemA;
    private SubsystemB subsystemB;
    
    public void operation() {
        try {
            subsystemA.operationA();
            subsystemB.operationB();
        } catch (Exception e) {
            // Handle errors appropriately
            System.err.println("Operation failed: " + e.getMessage());
            throw new FacadeException("Failed to perform operation", e);
        }
    }
}
```

## Testing Considerations

### Testing Facades
```java
@Test
public void testFacade() {
    ComputerFacade facade = new ComputerFacade();
    
    // Test that facade works correctly
    assertDoesNotThrow(() -> facade.start());
    assertDoesNotThrow(() -> facade.shutdown());
}

@Test
public void testHomeTheaterFacade() {
    HomeTheaterFacade facade = new HomeTheaterFacade();
    
    // Test movie watching
    assertDoesNotThrow(() -> facade.watchMovie("Test Movie"));
    assertDoesNotThrow(() -> facade.endMovie());
    
    // Test CD listening
    assertDoesNotThrow(() -> facade.listenToCd("Test CD"));
    assertDoesNotThrow(() -> facade.endCd());
}
```

## Related Patterns
- **Adapter**: Changes interface while Facade simplifies interface
- **Mediator**: Similar to Facade but focuses on object communication
- **Singleton**: Facades are often implemented as singletons
- **Command**: Can use Facade to simplify command execution

## Real-World Examples
- **Database Access**: JDBC facade for database operations
- **File Systems**: File operation facades
- **Web Services**: API facades for complex services
- **GUI Frameworks**: Facades for complex UI operations
- **Game Engines**: Facades for game system interactions

## Performance Considerations
- **Method Call Overhead**: Minimal overhead for facade method calls
- **Memory Usage**: Additional object for the facade
- **Object Creation**: One-time cost for facade creation
- **Subsystem Initialization**: Cost of initializing subsystem objects

## Anti-Patterns to Avoid

### 1. God Facade
```java
// Don't create a facade that does everything
public class GodFacade {
    public void doEverything() {
        // Don't put all functionality in one facade
        databaseOperations();
        fileOperations();
        networkOperations();
        uiOperations();
        // Too many responsibilities
    }
}
```

### 2. Complex Facade
```java
// Don't make facade overly complex
public class ComplexFacade {
    public void operation() {
        // Don't put complex business logic in facade
        complexBusinessLogic();
        dataProcessing();
        networkCommunication();
        // Should delegate to subsystems
    }
}
```

### 3. Exposing Subsystem Internals
```java
// Don't expose subsystem internals
public class BadFacade {
    public SubsystemA getSubsystemA() {
        return subsystemA; // Don't expose internal objects
    }
    
    public SubsystemB getSubsystemB() {
        return subsystemB; // Don't expose internal objects
    }
}
```

## Advanced Patterns

### Facade with Builder
```java
public class FacadeBuilder {
    private SubsystemA subsystemA;
    private SubsystemB subsystemB;
    private SubsystemC subsystemC;
    
    public FacadeBuilder withSubsystemA() {
        this.subsystemA = new SubsystemA();
        return this;
    }
    
    public FacadeBuilder withSubsystemB() {
        this.subsystemB = new SubsystemB();
        return this;
    }
    
    public FacadeBuilder withSubsystemC() {
        this.subsystemC = new SubsystemC();
        return this;
    }
    
    public Facade build() {
        return new Facade(subsystemA, subsystemB, subsystemC);
    }
}
```

### Facade with Configuration
```java
public class ConfigurableFacade {
    private final Map<String, Object> subsystems = new HashMap<>();
    
    public ConfigurableFacade(String config) {
        if (config.contains("cpu")) {
            subsystems.put("cpu", new CPU());
        }
        if (config.contains("memory")) {
            subsystems.put("memory", new Memory());
        }
        if (config.contains("hardDrive")) {
            subsystems.put("hardDrive", new HardDrive());
        }
    }
    
    public void start() {
        if (subsystems.containsKey("cpu")) {
            ((CPU) subsystems.get("cpu")).freeze();
        }
        // Continue with other operations
    }
}
```

## Summary
The Facade pattern is essential for providing a simple interface to complex subsystems. It reduces dependencies between clients and subsystems, making code easier to understand and maintain. The pattern is particularly useful when you have complex subsystems that need to be simplified for client use.
