# Decorator Pattern

## Overview
The Decorator pattern attaches additional responsibilities to an object dynamically. It provides a flexible alternative to subclassing for extending functionality.

## Intent
- Attach additional responsibilities to an object dynamically
- Provide a flexible alternative to subclassing for extending functionality
- Keep the interface of the original object unchanged
- Support the Open/Closed Principle

## Object Creation Mechanism
The Decorator pattern uses a **wrapper-based enhancement** mechanism:
- **Component**: Defines the interface for objects that can have responsibilities added
- **Concrete Component**: Defines an object to which additional responsibilities can be attached
- **Decorator**: Maintains a reference to a Component and defines an interface that conforms to Component's interface
- **Concrete Decorator**: Adds responsibilities to the component

## Structure

```java
// Component interface
public interface Component {
    void operation();
}

// Concrete component
public class ConcreteComponent implements Component {
    @Override
    public void operation() {
        System.out.println("ConcreteComponent operation");
    }
}

// Abstract decorator
public abstract class Decorator implements Component {
    protected Component component;
    
    public Decorator(Component component) {
        this.component = component;
    }
    
    @Override
    public void operation() {
        component.operation();
    }
}

// Concrete decorator
public class ConcreteDecoratorA extends Decorator {
    public ConcreteDecoratorA(Component component) {
        super(component);
    }
    
    @Override
    public void operation() {
        super.operation();
        addedBehavior();
    }
    
    private void addedBehavior() {
        System.out.println("ConcreteDecoratorA added behavior");
    }
}

public class ConcreteDecoratorB extends Decorator {
    public ConcreteDecoratorB(Component component) {
        super(component);
    }
    
    @Override
    public void operation() {
        addedBehavior();
        super.operation();
    }
    
    private void addedBehavior() {
        System.out.println("ConcreteDecoratorB added behavior");
    }
}
```

## Implementation Examples

### Coffee Shop Decorator
```java
// Component interface for coffee
public interface Coffee {
    double getCost();
    String getDescription();
}

// Concrete component
public class SimpleCoffee implements Coffee {
    @Override
    public double getCost() {
        return 2.0;
    }
    
    @Override
    public String getDescription() {
        return "Simple coffee";
    }
}

// Abstract decorator
public abstract class CoffeeDecorator implements Coffee {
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
public class MilkDecorator extends CoffeeDecorator {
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

public class SugarDecorator extends CoffeeDecorator {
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

public class WhipDecorator extends CoffeeDecorator {
    public WhipDecorator(Coffee coffee) {
        super(coffee);
    }
    
    @Override
    public double getCost() {
        return super.getCost() + 0.7;
    }
    
    @Override
    public String getDescription() {
        return super.getDescription() + ", whip";
    }
}

public class VanillaDecorator extends CoffeeDecorator {
    public VanillaDecorator(Coffee coffee) {
        super(coffee);
    }
    
    @Override
    public double getCost() {
        return super.getCost() + 0.3;
    }
    
    @Override
    public String getDescription() {
        return super.getDescription() + ", vanilla";
    }
}
```

### Text Processing Decorator
```java
// Component interface for text processing
public interface TextProcessor {
    String process(String text);
}

// Concrete component
public class BasicTextProcessor implements TextProcessor {
    @Override
    public String process(String text) {
        return text;
    }
}

// Abstract decorator
public abstract class TextProcessorDecorator implements TextProcessor {
    protected TextProcessor textProcessor;
    
    public TextProcessorDecorator(TextProcessor textProcessor) {
        this.textProcessor = textProcessor;
    }
    
    @Override
    public String process(String text) {
        return textProcessor.process(text);
    }
}

// Concrete decorators
public class UpperCaseDecorator extends TextProcessorDecorator {
    public UpperCaseDecorator(TextProcessor textProcessor) {
        super(textProcessor);
    }
    
    @Override
    public String process(String text) {
        return super.process(text).toUpperCase();
    }
}

public class LowerCaseDecorator extends TextProcessorDecorator {
    public LowerCaseDecorator(TextProcessor textProcessor) {
        super(textProcessor);
    }
    
    @Override
    public String process(String text) {
        return super.process(text).toLowerCase();
    }
}

public class TrimDecorator extends TextProcessorDecorator {
    public TrimDecorator(TextProcessor textProcessor) {
        super(textProcessor);
    }
    
    @Override
    public String process(String text) {
        return super.process(text).trim();
    }
}

public class ReverseDecorator extends TextProcessorDecorator {
    public ReverseDecorator(TextProcessor textProcessor) {
        super(textProcessor);
    }
    
    @Override
    public String process(String text) {
        return new StringBuilder(super.process(text)).reverse().toString();
    }
}
```

## Usage Examples

### Coffee Shop Usage
```java
// Using the decorator pattern for coffee customization
Coffee coffee = new SimpleCoffee();
System.out.println("Cost: $" + coffee.getCost() + ", Description: " + coffee.getDescription());

Coffee coffeeWithMilk = new MilkDecorator(coffee);
System.out.println("Cost: $" + coffeeWithMilk.getCost() + ", Description: " + coffeeWithMilk.getDescription());

Coffee coffeeWithMilkAndSugar = new SugarDecorator(coffeeWithMilk);
System.out.println("Cost: $" + coffeeWithMilkAndSugar.getCost() + ", Description: " + coffeeWithMilkAndSugar.getDescription());

Coffee fancyCoffee = new WhipDecorator(new VanillaDecorator(new MilkDecorator(new SimpleCoffee())));
System.out.println("Cost: $" + fancyCoffee.getCost() + ", Description: " + fancyCoffee.getDescription());
```

### Text Processing Usage
```java
// Using the decorator pattern for text processing
TextProcessor processor = new BasicTextProcessor();
String text = "  Hello World  ";

String result1 = processor.process(text);
System.out.println("Basic: '" + result1 + "'");

TextProcessor upperProcessor = new UpperCaseDecorator(processor);
String result2 = upperProcessor.process(text);
System.out.println("Uppercase: '" + result2 + "'");

TextProcessor trimUpperProcessor = new TrimDecorator(new UpperCaseDecorator(processor));
String result3 = trimUpperProcessor.process(text);
System.out.println("Trim + Uppercase: '" + result3 + "'");

TextProcessor complexProcessor = new ReverseDecorator(new TrimDecorator(new LowerCaseDecorator(processor)));
String result4 = complexProcessor.process(text);
System.out.println("Lowercase + Trim + Reverse: '" + result4 + "'");
```

## When to Use

### ✅ Use Decorator When:
- You want to add responsibilities to individual objects dynamically
- You want to avoid subclassing for extending functionality
- You want to keep the interface of the original object unchanged
- You want to add or remove responsibilities at runtime
- You want to combine multiple responsibilities flexibly

### ❌ Don't Use Decorator When:
- You have a simple object with no need for dynamic behavior
- You want to add responsibilities to all objects of a class
- You need to access the original object's interface
- You want to avoid the complexity of multiple wrapper layers

## Benefits
- **Flexibility**: Add or remove responsibilities at runtime
- **Single Responsibility**: Each decorator has a single responsibility
- **Open/Closed Principle**: Open for extension, closed for modification
- **Composition Over Inheritance**: Uses composition instead of inheritance
- **Multiple Combinations**: Can combine decorators in various ways

## Drawbacks
- **Complexity**: Can lead to many small classes
- **Debugging**: Can be difficult to debug with many decorators
- **Performance**: Multiple layers of indirection
- **Object Identity**: Decorated objects are not the same as the original

## Best Practices

### 1. Keep Decorators Simple
```java
// Good: Simple, focused decorator
public class SimpleDecorator extends Decorator {
    public SimpleDecorator(Component component) {
        super(component);
    }
    
    @Override
    public void operation() {
        // Simple addition
        System.out.println("Before operation");
        super.operation();
        System.out.println("After operation");
    }
}

// Avoid: Complex decorator with multiple responsibilities
public class ComplexDecorator extends Decorator {
    @Override
    public void operation() {
        // Don't put complex business logic here
        complexBusinessLogic();
        dataProcessing();
        networkCommunication();
        super.operation();
    }
}
```

### 2. Use Meaningful Names
```java
// Good: Descriptive names
public class LoggingDecorator extends Decorator {
    // Clearly indicates what it does
}

public class CachingDecorator extends Decorator {
    // Clearly indicates what it does
}

// Avoid: Generic names
public class Decorator1 extends Decorator {
    // Not descriptive
}
```

### 3. Maintain Component Interface
```java
// Good: Maintain the same interface
public class GoodDecorator extends Decorator {
    @Override
    public void operation() {
        // Add behavior before
        super.operation();
        // Add behavior after
    }
    
    // Don't add new public methods that break the interface
}

// Avoid: Adding new public methods
public class BadDecorator extends Decorator {
    public void newMethod() {
        // This breaks the decorator pattern
    }
}
```

## Testing Considerations

### Testing Decorators
```java
@Test
public void testDecorator() {
    Component component = new ConcreteComponent();
    Component decorator = new ConcreteDecoratorA(component);
    
    // Test that decorator works correctly
    assertDoesNotThrow(() -> decorator.operation());
}

@Test
public void testMultipleDecorators() {
    Component component = new ConcreteComponent();
    Component decorator1 = new ConcreteDecoratorA(component);
    Component decorator2 = new ConcreteDecoratorB(decorator1);
    
    // Test that multiple decorators work together
    assertDoesNotThrow(() -> decorator2.operation());
}

@Test
public void testDecoratorOrder() {
    Coffee coffee = new SimpleCoffee();
    Coffee withMilk = new MilkDecorator(coffee);
    Coffee withMilkAndSugar = new SugarDecorator(withMilk);
    
    assertEquals(2.7, withMilkAndSugar.getCost(), 0.01);
    assertEquals("Simple coffee, milk, sugar", withMilkAndSugar.getDescription());
}
```

## Related Patterns
- **Adapter**: Changes interface while Decorator adds responsibilities
- **Composite**: Similar structure but focuses on part-whole hierarchies
- **Strategy**: Similar to Decorator but focuses on algorithms
- **Chain of Responsibility**: Similar structure but focuses on request handling

## Real-World Examples
- **I/O Streams**: Java's InputStream/OutputStream decorators
- **GUI Components**: Adding borders, scrollbars, etc.
- **Logging Frameworks**: Adding different logging behaviors
- **Caching Systems**: Adding caching behavior to services
- **Security Systems**: Adding authentication/authorization layers

## Performance Considerations
- **Method Call Overhead**: Multiple layers of indirection
- **Memory Usage**: Additional objects for each decorator
- **Object Creation**: Cost of creating decorator objects
- **Method Delegation**: Fast delegation to wrapped object

## Anti-Patterns to Avoid

### 1. Over-Decoration
```java
// Don't create too many decorators
Coffee coffee = new WhipDecorator(
    new VanillaDecorator(
        new SugarDecorator(
            new MilkDecorator(
                new CaramelDecorator(
                    new HazelnutDecorator(
                        new SimpleCoffee()
                    )
                )
            )
        )
    )
);
// Too many layers!
```

### 2. Breaking the Interface
```java
// Don't add new public methods to decorators
public class BadDecorator extends Decorator {
    public void newMethod() {
        // This breaks the decorator pattern
    }
}
```

### 3. Complex Decorators
```java
// Don't put complex logic in decorators
public class ComplexDecorator extends Decorator {
    @Override
    public void operation() {
        // Don't do complex business logic here
        complexBusinessLogic();
        dataProcessing();
        networkCommunication();
        super.operation();
    }
}
```

## Advanced Patterns

### Decorator with Factory
```java
public class DecoratorFactory {
    public static Coffee createCoffee(String... additions) {
        Coffee coffee = new SimpleCoffee();
        
        for (String addition : additions) {
            switch (addition.toLowerCase()) {
                case "milk":
                    coffee = new MilkDecorator(coffee);
                    break;
                case "sugar":
                    coffee = new SugarDecorator(coffee);
                    break;
                case "whip":
                    coffee = new WhipDecorator(coffee);
                    break;
                case "vanilla":
                    coffee = new VanillaDecorator(coffee);
                    break;
            }
        }
        
        return coffee;
    }
}
```

### Decorator with Registry
```java
public class DecoratorRegistry {
    private static final Map<String, Class<? extends Decorator>> decorators = new HashMap<>();
    
    static {
        decorators.put("milk", MilkDecorator.class);
        decorators.put("sugar", SugarDecorator.class);
        decorators.put("whip", WhipDecorator.class);
        decorators.put("vanilla", VanillaDecorator.class);
    }
    
    public static Coffee createDecoratedCoffee(Coffee coffee, String... additions) {
        Coffee result = coffee;
        
        for (String addition : additions) {
            Class<? extends Decorator> decoratorClass = decorators.get(addition);
            if (decoratorClass != null) {
                try {
                    Constructor<? extends Decorator> constructor = decoratorClass.getConstructor(Coffee.class);
                    result = constructor.newInstance(result);
                } catch (Exception e) {
                    throw new RuntimeException("Failed to create decorator", e);
                }
            }
        }
        
        return result;
    }
}
```

## Summary
The Decorator pattern is essential for adding responsibilities to objects dynamically without changing their interface. It provides a flexible alternative to inheritance and supports the Open/Closed Principle. The pattern is particularly useful when you need to combine multiple behaviors in different ways at runtime.
