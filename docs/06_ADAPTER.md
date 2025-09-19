# Adapter Pattern

## Overview
The Adapter pattern allows incompatible interfaces to work together. It acts as a bridge between two incompatible interfaces by wrapping an existing class with a new interface, making it compatible with the client code.

## Intent
- Convert the interface of a class into another interface that clients expect
- Allow classes to work together that couldn't otherwise because of incompatible interfaces
- Provide a wrapper that translates calls to the existing interface
- Enable reuse of existing classes without modifying their code

## Object Creation Mechanism
The Adapter pattern uses a **wrapper-based adaptation** mechanism:
- **Target Interface**: The interface that the client expects
- **Adaptee**: The existing class with an incompatible interface
- **Adapter**: The class that implements the target interface and wraps the adaptee
- **Client**: The code that uses the target interface

## Structure

```java
// Target interface (what the client expects)
public interface Target {
    void request();
}

// Adaptee (existing class with incompatible interface)
public class Adaptee {
    public void specificRequest() {
        System.out.println("Adaptee specific request");
    }
}

// Adapter (implements target interface, wraps adaptee)
public class Adapter implements Target {
    private Adaptee adaptee;
    
    public Adapter(Adaptee adaptee) {
        this.adaptee = adaptee;
    }
    
    @Override
    public void request() {
        // Translate the call to the adaptee
        adaptee.specificRequest();
    }
}

// Client
public class Client {
    public static void main(String[] args) {
        Adaptee adaptee = new Adaptee();
        Target target = new Adapter(adaptee);
        target.request(); // Client uses the target interface
    }
}
```

## Implementation Examples

### Payment System Adapter
```java
// Target interface for payment processing
public interface PaymentProcessor {
    void processPayment(double amount);
    boolean isPaymentSuccessful();
}

// Legacy payment system (adaptee)
public class LegacyPaymentSystem {
    private boolean paymentProcessed = false;
    
    public void chargeCreditCard(String cardNumber, double amount) {
        System.out.println("Charging $" + amount + " to card: " + cardNumber);
        paymentProcessed = true;
    }
    
    public boolean getPaymentStatus() {
        return paymentProcessed;
    }
}

// Adapter for legacy payment system
public class LegacyPaymentAdapter implements PaymentProcessor {
    private LegacyPaymentSystem legacySystem;
    private String cardNumber;
    
    public LegacyPaymentAdapter(LegacyPaymentSystem legacySystem, String cardNumber) {
        this.legacySystem = legacySystem;
        this.cardNumber = cardNumber;
    }
    
    @Override
    public void processPayment(double amount) {
        legacySystem.chargeCreditCard(cardNumber, amount);
    }
    
    @Override
    public boolean isPaymentSuccessful() {
        return legacySystem.getPaymentStatus();
    }
}

// Modern payment system
public class ModernPaymentSystem implements PaymentProcessor {
    private boolean paymentProcessed = false;
    
    @Override
    public void processPayment(double amount) {
        System.out.println("Processing payment of $" + amount + " using modern system");
        paymentProcessed = true;
    }
    
    @Override
    public boolean isPaymentSuccessful() {
        return paymentProcessed;
    }
}
```

### Media Player Adapter
```java
// Target interface for media playback
public interface MediaPlayer {
    void play(String audioType, String fileName);
}

// Advanced media player interface
public interface AdvancedMediaPlayer {
    void playVlc(String fileName);
    void playMp4(String fileName);
}

// Concrete advanced media players
public class VlcPlayer implements AdvancedMediaPlayer {
    @Override
    public void playVlc(String fileName) {
        System.out.println("Playing vlc file: " + fileName);
    }
    
    @Override
    public void playMp4(String fileName) {
        // Do nothing - VLC doesn't support MP4
    }
}

public class Mp4Player implements AdvancedMediaPlayer {
    @Override
    public void playVlc(String fileName) {
        // Do nothing - MP4 player doesn't support VLC
    }
    
    @Override
    public void playMp4(String fileName) {
        System.out.println("Playing mp4 file: " + fileName);
    }
}

// Media adapter
public class MediaAdapter implements MediaPlayer {
    private AdvancedMediaPlayer advancedPlayer;
    
    public MediaAdapter(String audioType) {
        if (audioType.equalsIgnoreCase("vlc")) {
            advancedPlayer = new VlcPlayer();
        } else if (audioType.equalsIgnoreCase("mp4")) {
            advancedPlayer = new Mp4Player();
        }
    }
    
    @Override
    public void play(String audioType, String fileName) {
        if (audioType.equalsIgnoreCase("vlc")) {
            advancedPlayer.playVlc(fileName);
        } else if (audioType.equalsIgnoreCase("mp4")) {
            advancedPlayer.playMp4(fileName);
        }
    }
}

// Audio player that uses the adapter
public class AudioPlayer implements MediaPlayer {
    private MediaAdapter mediaAdapter;
    
    @Override
    public void play(String audioType, String fileName) {
        // Built-in support for mp3
        if (audioType.equalsIgnoreCase("mp3")) {
            System.out.println("Playing mp3 file: " + fileName);
        }
        // Use adapter for other formats
        else if (audioType.equalsIgnoreCase("vlc") || audioType.equalsIgnoreCase("mp4")) {
            mediaAdapter = new MediaAdapter(audioType);
            mediaAdapter.play(audioType, fileName);
        } else {
            System.out.println("Invalid media type: " + audioType);
        }
    }
}
```

## Usage Examples

### Payment Processing
```java
// Using the adapter pattern for payment processing
LegacyPaymentSystem legacySystem = new LegacyPaymentSystem();
PaymentProcessor legacyAdapter = new LegacyPaymentAdapter(legacySystem, "1234-5678-9012-3456");

PaymentProcessor modernSystem = new ModernPaymentSystem();

// Client code works with both systems through the same interface
legacyAdapter.processPayment(100.0);
System.out.println("Legacy payment successful: " + legacyAdapter.isPaymentSuccessful());

modernSystem.processPayment(200.0);
System.out.println("Modern payment successful: " + modernSystem.isPaymentSuccessful());
```

### Media Playback
```java
// Using the adapter pattern for media playback
AudioPlayer audioPlayer = new AudioPlayer();

// Play different audio formats
audioPlayer.play("mp3", "song.mp3");
audioPlayer.play("mp4", "video.mp4");
audioPlayer.play("vlc", "movie.vlc");
audioPlayer.play("avi", "clip.avi"); // Unsupported format
```

## When to Use

### ✅ Use Adapter When:
- You want to use an existing class but its interface doesn't match your needs
- You need to create a reusable class that cooperates with classes that don't have compatible interfaces
- You want to provide a stable interface to a set of classes that may change
- You need to integrate third-party libraries with incompatible interfaces
- You want to avoid modifying existing code

### ❌ Don't Use Adapter When:
- You can easily modify the existing interface
- The interfaces are already compatible
- You want to avoid the overhead of an additional layer
- The adaptation is too complex and would be better handled by refactoring

## Benefits
- **Compatibility**: Enables incompatible interfaces to work together
- **Reusability**: Allows reuse of existing classes without modification
- **Flexibility**: Provides a stable interface that can adapt to changes
- **Single Responsibility**: Separates interface adaptation from business logic
- **Open/Closed Principle**: Open for extension, closed for modification

## Drawbacks
- **Complexity**: Adds an additional layer of abstraction
- **Performance Overhead**: Slight performance cost due to the wrapper
- **Indirection**: Makes the code flow less obvious
- **Maintenance**: Additional code to maintain

## Best Practices

### 1. Use Composition Over Inheritance
```java
// Good: Use composition
public class GoodAdapter implements Target {
    private Adaptee adaptee;
    
    public GoodAdapter(Adaptee adaptee) {
        this.adaptee = adaptee;
    }
    
    @Override
    public void request() {
        adaptee.specificRequest();
    }
}

// Avoid: Use inheritance (unless adaptee is an interface)
public class BadAdapter extends Adaptee implements Target {
    @Override
    public void request() {
        specificRequest();
    }
}
```

### 2. Handle Multiple Adaptees
```java
public class MultiAdapter implements Target {
    private List<Adaptee> adaptees = new ArrayList<>();
    
    public void addAdaptee(Adaptee adaptee) {
        adaptees.add(adaptee);
    }
    
    @Override
    public void request() {
        for (Adaptee adaptee : adaptees) {
            adaptee.specificRequest();
        }
    }
}
```

### 3. Provide Meaningful Error Handling
```java
public class RobustAdapter implements Target {
    private Adaptee adaptee;
    
    @Override
    public void request() {
        try {
            adaptee.specificRequest();
        } catch (Exception e) {
            // Handle or translate the exception appropriately
            throw new TargetException("Failed to process request", e);
        }
    }
}
```

## Testing Considerations

### Testing Adapters
```java
@Test
public void testAdapter() {
    // Create mock adaptee
    Adaptee mockAdaptee = mock(Adaptee.class);
    
    // Create adapter with mock
    Target adapter = new Adapter(mockAdaptee);
    
    // Test the adapter
    adapter.request();
    
    // Verify the adaptee was called
    verify(mockAdaptee).specificRequest();
}

@Test
public void testAdapterWithRealAdaptee() {
    Adaptee realAdaptee = new Adaptee();
    Target adapter = new Adapter(realAdaptee);
    
    // Test that adapter works correctly
    assertDoesNotThrow(() -> adapter.request());
}
```

## Related Patterns
- **Bridge**: Similar to adapter but focuses on abstraction and implementation
- **Decorator**: Adds behavior while adapter changes interface
- **Facade**: Simplifies interface but doesn't adapt existing classes
- **Proxy**: Controls access while adapter changes interface

## Real-World Examples
- **Database Adapters**: JDBC adapters for different databases
- **Payment Gateways**: Adapters for different payment processors
- **File Format Converters**: Adapters for different file formats
- **API Wrappers**: Adapters for third-party APIs
- **Legacy System Integration**: Adapters for old systems

## Performance Considerations
- **Method Call Overhead**: Minimal overhead for simple adaptations
- **Memory Usage**: Additional object for the adapter
- **Object Creation**: One-time cost for adapter creation
- **Method Delegation**: Fast delegation to adaptee

## Anti-Patterns to Avoid

### 1. Over-Adaptation
```java
// Don't create adapters for simple interface changes
public class OverAdapter implements Target {
    private SimpleAdaptee adaptee;
    
    @Override
    public void request() {
        // Don't adapt if the change is trivial
        adaptee.simpleRequest(); // Just rename the method
    }
}
```

### 2. Breaking Encapsulation
```java
// Don't expose adaptee internals
public class BadAdapter implements Target {
    public Adaptee adaptee; // Public field - breaks encapsulation
    
    @Override
    public void request() {
        adaptee.specificRequest();
    }
}
```

### 3. Complex Adaptation Logic
```java
// Don't put complex business logic in adapters
public class ComplexAdapter implements Target {
    @Override
    public void request() {
        // Don't do complex business logic here
        complexBusinessLogic(); // Wrong!
        adaptee.specificRequest();
    }
}
```

## Advanced Patterns

### Two-Way Adapter
```java
public class TwoWayAdapter implements Target, Adaptee {
    private Target target;
    private Adaptee adaptee;
    
    public TwoWayAdapter(Target target) {
        this.target = target;
    }
    
    public TwoWayAdapter(Adaptee adaptee) {
        this.adaptee = adaptee;
    }
    
    @Override
    public void request() {
        if (adaptee != null) {
            adaptee.specificRequest();
        }
    }
    
    @Override
    public void specificRequest() {
        if (target != null) {
            target.request();
        }
    }
}
```

### Pluggable Adapter
```java
public class PluggableAdapter implements Target {
    private Object adaptee;
    private String adapteeMethod;
    
    public PluggableAdapter(Object adaptee, String adapteeMethod) {
        this.adaptee = adaptee;
        this.adapteeMethod = adapteeMethod;
    }
    
    @Override
    public void request() {
        try {
            Method method = adaptee.getClass().getMethod(adapteeMethod);
            method.invoke(adaptee);
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke adaptee method", e);
        }
    }
}
```

## Summary
The Adapter pattern is essential for integrating incompatible interfaces and enabling code reuse. It provides a clean way to work with existing classes without modifying their code, making it particularly useful for integrating third-party libraries and legacy systems. The pattern promotes loose coupling and follows the Open/Closed Principle.
