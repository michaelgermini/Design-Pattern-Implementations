# Template Method Pattern

## Overview

The **Template Method Pattern** defines the skeleton of an algorithm in a method, deferring some steps to subclasses. Template Method lets subclasses redefine certain steps of an algorithm without changing the algorithm's structure.

## Intent

- Define the skeleton of an algorithm in a method
- Defer some steps to subclasses
- Allow subclasses to redefine certain steps without changing the algorithm's structure
- Promote code reuse and maintainability
- Ensure consistent algorithm structure

## Structure

```
┌─────────────────┐
│ AbstractClass   │
│                 │
│ templateMethod()│
│ primitiveOp1()  │
│ primitiveOp2()  │
│ primitiveOp3()  │
└─────────────────┘
         │
         │
┌─────────────────┐
│ ConcreteClass   │
│                 │
│ primitiveOp1()  │
│ primitiveOp2()  │
│ primitiveOp3()  │
└─────────────────┘
```

## Participants

- **AbstractClass**: Defines abstract primitive operations that concrete subclasses define to implement steps of an algorithm
- **ConcreteClass**: Implements the primitive operations to carry out subclass-specific steps of the algorithm

## Implementation

### Abstract Class

```java
public abstract class DataMiner {
    
    // Template method - defines the algorithm structure
    public final String mine(String path) {
        String rawData = extractData(path);
        String parsedData = parseData(rawData);
        String analyzedData = analyzeData(parsedData);
        String report = generateReport(analyzedData);
        sendReport(report);
        return report;
    }
    
    // Abstract methods - must be implemented by subclasses
    protected abstract String extractData(String path);
    protected abstract String parseData(String rawData);
    protected abstract String analyzeData(String parsedData);
    
    // Concrete methods - common implementation
    protected String generateReport(String analyzedData) {
        return "Report: " + analyzedData;
    }
    
    protected void sendReport(String report) {
        System.out.println("Sending report: " + report);
    }
}
```

### Concrete Classes

```java
public class PDFDataMiner extends DataMiner {
    
    @Override
    protected String extractData(String path) {
        System.out.println("Extracting data from PDF: " + path);
        return "PDF raw data";
    }
    
    @Override
    protected String parseData(String rawData) {
        System.out.println("Parsing PDF data");
        return "Parsed PDF data";
    }
    
    @Override
    protected String analyzeData(String parsedData) {
        System.out.println("Analyzing PDF data");
        return "Analyzed PDF data";
    }
}

public class CSVDataMiner extends DataMiner {
    
    @Override
    protected String extractData(String path) {
        System.out.println("Extracting data from CSV: " + path);
        return "CSV raw data";
    }
    
    @Override
    protected String parseData(String rawData) {
        System.out.println("Parsing CSV data");
        return "Parsed CSV data";
    }
    
    @Override
    protected String analyzeData(String parsedData) {
        System.out.println("Analyzing CSV data");
        return "Analyzed CSV data";
    }
}
```

## Use Cases

### 1. Build Process

```java
public abstract class BuildProcess {
    
    public final void build() {
        checkout();
        compile();
        test();
        package();
        deploy();
    }
    
    protected abstract void checkout();
    protected abstract void compile();
    protected abstract void test();
    protected abstract void package();
    protected abstract void deploy();
}

public class JavaBuildProcess extends BuildProcess {
    
    @Override
    protected void checkout() {
        System.out.println("Checking out Java code from Git");
    }
    
    @Override
    protected void compile() {
        System.out.println("Compiling Java code with Maven");
    }
    
    @Override
    protected void test() {
        System.out.println("Running JUnit tests");
    }
    
    @Override
    protected void package() {
        System.out.println("Creating JAR file");
    }
    
    @Override
    protected void deploy() {
        System.out.println("Deploying to Tomcat server");
    }
}
```

### 2. Database Operations

```java
public abstract class DatabaseOperation {
    
    public final void execute() {
        connect();
        validate();
        performOperation();
        commit();
        disconnect();
    }
    
    protected abstract void connect();
    protected abstract void validate();
    protected abstract void performOperation();
    protected abstract void commit();
    protected abstract void disconnect();
}

public class InsertOperation extends DatabaseOperation {
    
    @Override
    protected void connect() {
        System.out.println("Connecting to database");
    }
    
    @Override
    protected void validate() {
        System.out.println("Validating insert data");
    }
    
    @Override
    protected void performOperation() {
        System.out.println("Inserting data");
    }
    
    @Override
    protected void commit() {
        System.out.println("Committing transaction");
    }
    
    @Override
    protected void disconnect() {
        System.out.println("Disconnecting from database");
    }
}
```

### 3. Game Loop

```java
public abstract class Game {
    
    public final void play() {
        initialize();
        while (!isGameOver()) {
            processInput();
            update();
            render();
        }
        cleanup();
    }
    
    protected abstract void initialize();
    protected abstract void processInput();
    protected abstract void update();
    protected abstract void render();
    protected abstract boolean isGameOver();
    protected abstract void cleanup();
}

public class ChessGame extends Game {
    
    @Override
    protected void initialize() {
        System.out.println("Setting up chess board");
    }
    
    @Override
    protected void processInput() {
        System.out.println("Processing chess move");
    }
    
    @Override
    protected void update() {
        System.out.println("Updating chess game state");
    }
    
    @Override
    protected void render() {
        System.out.println("Rendering chess board");
    }
    
    @Override
    protected boolean isGameOver() {
        return false; // Simplified
    }
    
    @Override
    protected void cleanup() {
        System.out.println("Cleaning up chess game");
    }
}
```

## Advanced Features

### 1. Hooks

```java
public abstract class DataProcessor {
    
    public final void process() {
        preProcess();
        doProcess();
        if (shouldPostProcess()) {
            postProcess();
        }
    }
    
    protected abstract void preProcess();
    protected abstract void doProcess();
    protected abstract void postProcess();
    
    // Hook method - can be overridden by subclasses
    protected boolean shouldPostProcess() {
        return true; // Default behavior
    }
}
```

### 2. Multiple Template Methods

```java
public abstract class ReportGenerator {
    
    public final String generateSimpleReport() {
        return collectData() + formatSimple() + deliver();
    }
    
    public final String generateDetailedReport() {
        return collectData() + analyzeData() + formatDetailed() + deliver();
    }
    
    protected abstract String collectData();
    protected abstract String analyzeData();
    protected abstract String formatSimple();
    protected abstract String formatDetailed();
    protected abstract String deliver();
}
```

### 3. Template Method with Strategy

```java
public abstract class PaymentProcessor {
    
    private PaymentStrategy paymentStrategy;
    
    public PaymentProcessor(PaymentStrategy paymentStrategy) {
        this.paymentStrategy = paymentStrategy;
    }
    
    public final void processPayment(double amount) {
        validatePayment(amount);
        paymentStrategy.process(amount);
        sendConfirmation();
    }
    
    protected abstract void validatePayment(double amount);
    protected abstract void sendConfirmation();
}

public interface PaymentStrategy {
    void process(double amount);
}

public class CreditCardPayment implements PaymentStrategy {
    @Override
    public void process(double amount) {
        System.out.println("Processing credit card payment: $" + amount);
    }
}

public class PayPalPayment implements PaymentStrategy {
    @Override
    public void process(double amount) {
        System.out.println("Processing PayPal payment: $" + amount);
    }
}
```

## Benefits

1. **Code Reuse**: Common algorithm structure is defined once
2. **Consistency**: Ensures consistent algorithm execution across subclasses
3. **Flexibility**: Subclasses can customize specific steps
4. **Maintainability**: Changes to algorithm structure only need to be made in one place
5. **Extensibility**: Easy to add new subclasses with different implementations
6. **Control**: Template method controls the algorithm flow

## Drawbacks

1. **Inheritance**: Requires inheritance, which can be limiting
2. **Rigidity**: Algorithm structure is fixed once defined
3. **Complexity**: Can be complex for simple algorithms
4. **Tight Coupling**: Subclasses are tightly coupled to the abstract class

## Related Patterns

- **Strategy**: Can be combined to provide different algorithm implementations
- **Factory Method**: Often used within template methods
- **Observer**: Can notify observers of algorithm progress
- **Command**: Can encapsulate algorithm steps as commands

## Best Practices

1. **Keep Template Methods Simple**: Avoid complex logic in template methods
2. **Use Hooks Sparingly**: Too many hooks can make the pattern complex
3. **Document the Algorithm**: Clearly document the algorithm structure
4. **Consider Strategy Pattern**: For more flexible algorithm selection
5. **Use Final Methods**: Make template methods final to prevent overriding

## Example: Document Processing

```java
public abstract class DocumentProcessor {
    
    public final void processDocument(String filename) {
        Document doc = loadDocument(filename);
        if (validateDocument(doc)) {
            Document processed = processContent(doc);
            saveDocument(processed);
            notifyCompletion(processed);
        } else {
            handleInvalidDocument(doc);
        }
    }
    
    protected abstract Document loadDocument(String filename);
    protected abstract boolean validateDocument(Document doc);
    protected abstract Document processContent(Document doc);
    protected abstract void saveDocument(Document doc);
    protected abstract void notifyCompletion(Document doc);
    protected abstract void handleInvalidDocument(Document doc);
}

public class PDFProcessor extends DocumentProcessor {
    
    @Override
    protected Document loadDocument(String filename) {
        System.out.println("Loading PDF document: " + filename);
        return new Document("PDF content");
    }
    
    @Override
    protected boolean validateDocument(Document doc) {
        System.out.println("Validating PDF document");
        return true;
    }
    
    @Override
    protected Document processContent(Document doc) {
        System.out.println("Processing PDF content");
        return doc;
    }
    
    @Override
    protected void saveDocument(Document doc) {
        System.out.println("Saving processed PDF");
    }
    
    @Override
    protected void notifyCompletion(Document doc) {
        System.out.println("PDF processing completed");
    }
    
    @Override
    protected void handleInvalidDocument(Document doc) {
        System.out.println("Invalid PDF document");
    }
}

public class WordProcessor extends DocumentProcessor {
    
    @Override
    protected Document loadDocument(String filename) {
        System.out.println("Loading Word document: " + filename);
        return new Document("Word content");
    }
    
    @Override
    protected boolean validateDocument(Document doc) {
        System.out.println("Validating Word document");
        return true;
    }
    
    @Override
    protected Document processContent(Document doc) {
        System.out.println("Processing Word content");
        return doc;
    }
    
    @Override
    protected void saveDocument(Document doc) {
        System.out.println("Saving processed Word document");
    }
    
    @Override
    protected void notifyCompletion(Document doc) {
        System.out.println("Word processing completed");
    }
    
    @Override
    protected void handleInvalidDocument(Document doc) {
        System.out.println("Invalid Word document");
    }
}
```

## Conclusion

The Template Method Pattern is essential for defining algorithm skeletons while allowing subclasses to customize specific steps. It's particularly useful in frameworks, libraries, and any scenario where you want to ensure consistent algorithm execution while providing flexibility for customization.
