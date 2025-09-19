# Strategy Pattern

## Overview

The **Strategy Pattern** defines a family of algorithms, encapsulates each one, and makes them interchangeable. Strategy lets the algorithm vary independently from clients that use it.

## Intent

- Define a family of algorithms
- Encapsulate each algorithm
- Make algorithms interchangeable
- Allow algorithm to vary independently from clients
- Eliminate conditional statements for algorithm selection

## Structure

```
┌─────────────┐    ┌─────────────────┐
│   Context   │───▶│    Strategy     │
│             │    │                 │
└─────────────┘    └─────────────────┘
                           │
                    ┌─────────────────┐
                    │ ConcreteStrategy│
                    └─────────────────┘
```

## Participants

- **Strategy**: Declares an interface common to all supported algorithms
- **ConcreteStrategy**: Implements the algorithm using the Strategy interface
- **Context**: Maintains a reference to a Strategy object and may define an interface that lets Strategy access its data

## Implementation

### Strategy Interface

```java
public interface PaymentStrategy {
    void pay(double amount);
    String getPaymentMethod();
}
```

### Concrete Strategies

```java
public class CreditCardPayment implements PaymentStrategy {
    private String cardNumber;
    private String expiryDate;
    private String cvv;

    public CreditCardPayment(String cardNumber, String expiryDate, String cvv) {
        this.cardNumber = cardNumber;
        this.expiryDate = expiryDate;
        this.cvv = cvv;
    }

    @Override
    public void pay(double amount) {
        System.out.println("Paying $" + amount + " using Credit Card: " + cardNumber);
        // Process credit card payment
        validateCard();
        processPayment(amount);
    }

    @Override
    public String getPaymentMethod() {
        return "Credit Card";
    }

    private void validateCard() {
        System.out.println("Validating credit card...");
    }

    private void processPayment(double amount) {
        System.out.println("Processing credit card payment of $" + amount);
    }
}

public class PayPalPayment implements PaymentStrategy {
    private String email;
    private String password;

    public PayPalPayment(String email, String password) {
        this.email = email;
        this.password = password;
    }

    @Override
    public void pay(double amount) {
        System.out.println("Paying $" + amount + " using PayPal: " + email);
        // Process PayPal payment
        authenticateUser();
        processPayment(amount);
    }

    @Override
    public String getPaymentMethod() {
        return "PayPal";
    }

    private void authenticateUser() {
        System.out.println("Authenticating PayPal user...");
    }

    private void processPayment(double amount) {
        System.out.println("Processing PayPal payment of $" + amount);
    }
}

public class BankTransferPayment implements PaymentStrategy {
    private String accountNumber;
    private String routingNumber;

    public BankTransferPayment(String accountNumber, String routingNumber) {
        this.accountNumber = accountNumber;
        this.routingNumber = routingNumber;
    }

    @Override
    public void pay(double amount) {
        System.out.println("Paying $" + amount + " using Bank Transfer");
        System.out.println("Account: " + accountNumber + ", Routing: " + routingNumber);
        // Process bank transfer
        validateAccount();
        initiateTransfer(amount);
    }

    @Override
    public String getPaymentMethod() {
        return "Bank Transfer";
    }

    private void validateAccount() {
        System.out.println("Validating bank account...");
    }

    private void initiateTransfer(double amount) {
        System.out.println("Initiating bank transfer of $" + amount);
    }
}
```

### Context

```java
public class ShoppingCart {
    private List<Item> items;
    private PaymentStrategy paymentStrategy;

    public ShoppingCart() {
        this.items = new ArrayList<>();
    }

    public void addItem(Item item) {
        items.add(item);
    }

    public void removeItem(Item item) {
        items.remove(item);
    }

    public void setPaymentStrategy(PaymentStrategy paymentStrategy) {
        this.paymentStrategy = paymentStrategy;
    }

    public void checkout() {
        if (paymentStrategy == null) {
            throw new IllegalStateException("Payment strategy not set");
        }

        double total = calculateTotal();
        System.out.println("Total amount: $" + total);
        System.out.println("Payment method: " + paymentStrategy.getPaymentMethod());

        paymentStrategy.pay(total);

        // Clear cart after successful payment
        items.clear();
        System.out.println("Payment completed successfully!");
    }

    public double calculateTotal() {
        return items.stream()
                   .mapToDouble(Item::getPrice)
                   .sum();
    }

    public void displayItems() {
        System.out.println("Shopping Cart Items:");
        for (Item item : items) {
            System.out.println("- " + item.getName() + ": $" + item.getPrice());
        }
        System.out.println("Total: $" + calculateTotal());
    }
}

public class Item {
    private String name;
    private double price;

    public Item(String name, double price) {
        this.name = name;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }
}
```

## Use Cases

### 1. Sorting Algorithms

```java
public interface SortStrategy {
    void sort(int[] array);
    String getAlgorithmName();
}

public class BubbleSortStrategy implements SortStrategy {
    @Override
    public void sort(int[] array) {
        // Bubble sort implementation
        for (int i = 0; i < array.length - 1; i++) {
            for (int j = 0; j < array.length - i - 1; j++) {
                if (array[j] > array[j + 1]) {
                    int temp = array[j];
                    array[j] = array[j + 1];
                    array[j + 1] = temp;
                }
            }
        }
    }

    @Override
    public String getAlgorithmName() {
        return "Bubble Sort";
    }
}

public class QuickSortStrategy implements SortStrategy {
    @Override
    public void sort(int[] array) {
        quickSort(array, 0, array.length - 1);
    }

    private void quickSort(int[] array, int low, int high) {
        if (low < high) {
            int pivotIndex = partition(array, low, high);
            quickSort(array, low, pivotIndex - 1);
            quickSort(array, pivotIndex + 1, high);
        }
    }

    private int partition(int[] array, int low, int high) {
        int pivot = array[high];
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (array[j] < pivot) {
                i++;
                int temp = array[i];
                array[i] = array[j];
                array[j] = temp;
            }
        }
        int temp = array[i + 1];
        array[i + 1] = array[high];
        array[high] = temp;
        return i + 1;
    }

    @Override
    public String getAlgorithmName() {
        return "Quick Sort";
    }
}

public class Sorter {
    private SortStrategy strategy;

    public void setStrategy(SortStrategy strategy) {
        this.strategy = strategy;
    }

    public void sort(int[] array) {
        if (strategy == null) {
            throw new IllegalStateException("Sorting strategy not set");
        }
        System.out.println("Sorting using: " + strategy.getAlgorithmName());
        strategy.sort(array);
    }
}
```

### 2. Compression Algorithms

```java
public interface CompressionStrategy {
    byte[] compress(byte[] data);
    byte[] decompress(byte[] compressedData);
    String getAlgorithmName();
}

public class ZipCompressionStrategy implements CompressionStrategy {
    @Override
    public byte[] compress(byte[] data) {
        // ZIP compression implementation
        System.out.println("Compressing data using ZIP algorithm");
        return data; // Placeholder
    }

    @Override
    public byte[] decompress(byte[] compressedData) {
        // ZIP decompression implementation
        System.out.println("Decompressing data using ZIP algorithm");
        return compressedData; // Placeholder
    }

    @Override
    public String getAlgorithmName() {
        return "ZIP Compression";
    }
}

public class GZipCompressionStrategy implements CompressionStrategy {
    @Override
    public byte[] compress(byte[] data) {
        // GZIP compression implementation
        System.out.println("Compressing data using GZIP algorithm");
        return data; // Placeholder
    }

    @Override
    public byte[] decompress(byte[] compressedData) {
        // GZIP decompression implementation
        System.out.println("Decompressing data using GZIP algorithm");
        return compressedData; // Placeholder
    }

    @Override
    public String getAlgorithmName() {
        return "GZIP Compression";
    }
}

public class DataProcessor {
    private CompressionStrategy compressionStrategy;

    public void setCompressionStrategy(CompressionStrategy strategy) {
        this.compressionStrategy = strategy;
    }

    public byte[] processData(byte[] data, boolean compress) {
        if (compressionStrategy == null) {
            throw new IllegalStateException("Compression strategy not set");
        }

        if (compress) {
            System.out.println("Compressing data...");
            return compressionStrategy.compress(data);
        } else {
            System.out.println("Decompressing data...");
            return compressionStrategy.decompress(data);
        }
    }
}
```

### 3. Route Calculation Strategies

```java
public interface RouteStrategy {
    List<String> calculateRoute(String start, String end);
    String getStrategyName();
}

public class FastestRouteStrategy implements RouteStrategy {
    @Override
    public List<String> calculateRoute(String start, String end) {
        // Calculate fastest route (prioritize highways, etc.)
        System.out.println("Calculating fastest route from " + start + " to " + end);
        return Arrays.asList(start, "Highway A", "Expressway B", end);
    }

    @Override
    public String getStrategyName() {
        return "Fastest Route";
    }
}

public class ShortestRouteStrategy implements RouteStrategy {
    @Override
    public List<String> calculateRoute(String start, String end) {
        // Calculate shortest route (minimum distance)
        System.out.println("Calculating shortest route from " + start + " to " + end);
        return Arrays.asList(start, "Side Street C", "Main Road D", end);
    }

    @Override
    public String getStrategyName() {
        return "Shortest Route";
    }
}

public class ScenicRouteStrategy implements RouteStrategy {
    @Override
    public List<String> calculateRoute(String start, String end) {
        // Calculate scenic route (prioritize scenic views)
        System.out.println("Calculating scenic route from " + start + " to " + end);
        return Arrays.asList(start, "Mountain View Road", "Lake Drive", "Valley Path", end);
    }

    @Override
    public String getStrategyName() {
        return "Scenic Route";
    }
}

public class NavigationSystem {
    private RouteStrategy routeStrategy;

    public void setRouteStrategy(RouteStrategy strategy) {
        this.routeStrategy = strategy;
    }

    public void navigate(String start, String end) {
        if (routeStrategy == null) {
            throw new IllegalStateException("Route strategy not set");
        }

        System.out.println("Using " + routeStrategy.getStrategyName());
        List<String> route = routeStrategy.calculateRoute(start, end);

        System.out.println("Route: " + String.join(" -> ", route));
    }
}
```

## Advanced Features

### 1. Strategy with Context Data

```java
public interface ValidationStrategy {
    ValidationResult validate(Object data, ValidationContext context);
}

public class ValidationContext {
    private Map<String, Object> properties;

    public ValidationContext() {
        this.properties = new HashMap<>();
    }

    public void setProperty(String key, Object value) {
        properties.put(key, value);
    }

    public Object getProperty(String key) {
        return properties.get(key);
    }

    public boolean hasProperty(String key) {
        return properties.containsKey(key);
    }
}

public class EmailValidationStrategy implements ValidationStrategy {
    @Override
    public ValidationResult validate(Object data, ValidationContext context) {
        if (!(data instanceof String)) {
            return new ValidationResult(false, "Data must be a string");
        }

        String email = (String) data;
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";

        if (email.matches(emailRegex)) {
            return new ValidationResult(true, "Valid email");
        } else {
            return new ValidationResult(false, "Invalid email format");
        }
    }
}

public class ValidationResult {
    private boolean valid;
    private String message;

    public ValidationResult(boolean valid, String message) {
        this.valid = valid;
        this.message = message;
    }

    public boolean isValid() { return valid; }
    public String getMessage() { return message; }
}
```

### 2. Composite Strategy

```java
public class CompositeStrategy implements PaymentStrategy {
    private List<PaymentStrategy> strategies;
    private String name;

    public CompositeStrategy(String name) {
        this.name = name;
        this.strategies = new ArrayList<>();
    }

    public void addStrategy(PaymentStrategy strategy) {
        strategies.add(strategy);
    }

    public void removeStrategy(PaymentStrategy strategy) {
        strategies.remove(strategy);
    }

    @Override
    public void pay(double amount) {
        System.out.println("Processing payment of $" + amount + " using " + name);

        double remainingAmount = amount;
        for (PaymentStrategy strategy : strategies) {
            if (remainingAmount <= 0) break;

            double strategyAmount = Math.min(remainingAmount, getStrategyLimit(strategy));
            strategy.pay(strategyAmount);
            remainingAmount -= strategyAmount;
        }
    }

    @Override
    public String getPaymentMethod() {
        return name + " (Composite)";
    }

    private double getStrategyLimit(PaymentStrategy strategy) {
        // Define limits for different strategies
        if (strategy instanceof CreditCardPayment) {
            return 1000.0; // Credit card limit
        } else if (strategy instanceof PayPalPayment) {
            return 500.0;  // PayPal limit
        } else {
            return Double.MAX_VALUE; // No limit for bank transfer
        }
    }
}
```

### 3. Strategy Factory

```java
public class StrategyFactory {
    private static final Map<String, Supplier<PaymentStrategy>> strategies = new HashMap<>();

    static {
        strategies.put("credit_card", () -> new CreditCardPayment("1234-5678-9012-3456", "12/25", "123"));
        strategies.put("paypal", () -> new PayPalPayment("user@example.com", "password"));
        strategies.put("bank_transfer", () -> new BankTransferPayment("123456789", "021000021"));
    }

    public static PaymentStrategy createStrategy(String type) {
        Supplier<PaymentStrategy> supplier = strategies.get(type.toLowerCase());
        if (supplier == null) {
            throw new IllegalArgumentException("Unknown payment strategy: " + type);
        }
        return supplier.get();
    }

    public static Set<String> getAvailableStrategies() {
        return strategies.keySet();
    }
}
```

## Benefits

1. **Algorithm Encapsulation**: Each algorithm is encapsulated in its own class
2. **Interchangeability**: Algorithms can be swapped at runtime
3. **Maintainability**: Easy to add new algorithms without modifying existing code
4. **Testing**: Each algorithm can be tested independently
5. **Flexibility**: Client code doesn't need to know algorithm details
6. **Open/Closed Principle**: Open for extension, closed for modification

## Drawbacks

1. **Complexity**: Adds complexity for simple cases
2. **Strategy Proliferation**: Can lead to many similar strategy classes
3. **Client Responsibility**: Client must choose appropriate strategy
4. **Communication**: Strategies may need context information

## Related Patterns

- **Factory Method**: Can be used to create strategy objects
- **Command**: Similar intent but different scope
- **State**: Strategy is stateless, State is stateful
- **Template Method**: Strategy uses composition, Template Method uses inheritance

## Best Practices

1. **Keep Strategies Simple**: Each strategy should have a single responsibility
2. **Use Strategy Factory**: Centralize strategy creation
3. **Consider Strategy Context**: Provide necessary context to strategies
4. **Document Strategy Usage**: Clearly document when to use each strategy
5. **Test Strategies Independently**: Unit test each strategy separately

## Example: Text Processing Pipeline

```java
public interface TextProcessingStrategy {
    String process(String text);
    String getStrategyName();
}

public class UppercaseStrategy implements TextProcessingStrategy {
    @Override
    public String process(String text) {
        return text.toUpperCase();
    }

    @Override
    public String getStrategyName() {
        return "Uppercase";
    }
}

public class LowercaseStrategy implements TextProcessingStrategy {
    @Override
    public String process(String text) {
        return text.toLowerCase();
    }

    @Override
    public String getStrategyName() {
        return "Lowercase";
    }
}

public class CapitalizeStrategy implements TextProcessingStrategy {
    @Override
    public String process(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
    }

    @Override
    public String getStrategyName() {
        return "Capitalize";
    }
}

public class TextProcessor {
    private TextProcessingStrategy strategy;

    public void setStrategy(TextProcessingStrategy strategy) {
        this.strategy = strategy;
    }

    public String processText(String text) {
        if (strategy == null) {
            throw new IllegalStateException("Text processing strategy not set");
        }

        System.out.println("Processing text using: " + strategy.getStrategyName());
        return strategy.process(text);
    }
}

// Usage
public class TextProcessingDemo {
    public static void main(String[] args) {
        TextProcessor processor = new TextProcessor();
        String text = "hello world";

        // Use different strategies
        processor.setStrategy(new UppercaseStrategy());
        System.out.println("Result: " + processor.processText(text));

        processor.setStrategy(new CapitalizeStrategy());
        System.out.println("Result: " + processor.processText(text));

        processor.setStrategy(new LowercaseStrategy());
        System.out.println("Result: " + processor.processText(text));
    }
}
```

## Conclusion

The Strategy Pattern is essential for implementing families of algorithms that can be interchanged at runtime. It's particularly useful in scenarios where you need to select different algorithms based on runtime conditions, such as payment processing, sorting, compression, or route calculation.
