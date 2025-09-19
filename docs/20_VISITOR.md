# Visitor Pattern

## Overview

The **Visitor Pattern** represents an operation to be performed on the elements of an object structure. Visitor lets you define a new operation without changing the classes of the elements on which it operates.

## Intent

- Separate algorithms from the objects on which they operate
- Add new operations to existing object structures without modifying them
- Define operations that can be applied to different types of objects
- Support double dispatch
- Maintain open/closed principle

## Structure

```
┌─────────────┐    ┌─────────────────┐    ┌─────────────┐
│   Visitor   │───▶│    Element      │◀───│   Client    │
│             │    │                 │    │             │
└─────────────┘    └─────────────────┘    └─────────────┘
       │                    │
       │                    │
┌─────────────┐    ┌─────────────────┐
│ConcreteVisitor│  │ ConcreteElement │
└─────────────┘    └─────────────────┘
```

## Participants

- **Visitor**: Declares a visit operation for each class of ConcreteElement
- **ConcreteVisitor**: Implements each operation declared by Visitor
- **Element**: Defines an accept operation that takes a visitor as an argument
- **ConcreteElement**: Implements an accept operation that takes a visitor as an argument

## Implementation

### Visitor Interface

```java
public interface Visitor {
    void visit(LibraryBook book);
    void visit(Magazine magazine);
    void visit(Journal journal);
}
```

### Element Interface

```java
public interface Element {
    void accept(Visitor visitor);
}
```

### Concrete Elements

```java
public class LibraryBook implements Element {
    private String title;
    private String author;
    private int pages;
    private double price;
    
    public LibraryBook(String title, String author, int pages, double price) {
        this.title = title;
        this.author = author;
        this.pages = pages;
        this.price = price;
    }
    
    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }
    
    // Getters
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getPages() { return pages; }
    public double getPrice() { return price; }
}

public class Magazine implements Element {
    private String title;
    private String publisher;
    private int issue;
    private double price;
    
    public Magazine(String title, String publisher, int issue, double price) {
        this.title = title;
        this.publisher = publisher;
        this.issue = issue;
        this.price = price;
    }
    
    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }
    
    // Getters
    public String getTitle() { return title; }
    public String getPublisher() { return publisher; }
    public int getIssue() { return issue; }
    public double getPrice() { return price; }
}

public class Journal implements Element {
    private String title;
    private String editor;
    private int volume;
    private double price;
    
    public Journal(String title, String editor, int volume, double price) {
        this.title = title;
        this.editor = editor;
        this.volume = volume;
        this.price = price;
    }
    
    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }
    
    // Getters
    public String getTitle() { return title; }
    public String getEditor() { return editor; }
    public int getVolume() { return volume; }
    public double getPrice() { return price; }
}
```

### Concrete Visitors

```java
public class PriceCalculator implements Visitor {
    private double totalPrice = 0.0;
    
    @Override
    public void visit(LibraryBook book) {
        totalPrice += book.getPrice();
        System.out.println("Book: " + book.getTitle() + " - $" + book.getPrice());
    }
    
    @Override
    public void visit(Magazine magazine) {
        totalPrice += magazine.getPrice();
        System.out.println("Magazine: " + magazine.getTitle() + " - $" + magazine.getPrice());
    }
    
    @Override
    public void visit(Journal journal) {
        totalPrice += journal.getPrice();
        System.out.println("Journal: " + journal.getTitle() + " - $" + journal.getPrice());
    }
    
    public double getTotalPrice() {
        return totalPrice;
    }
}

public class CatalogPrinter implements Visitor {
    
    @Override
    public void visit(LibraryBook book) {
        System.out.println("Book: " + book.getTitle() + " by " + book.getAuthor() + 
                          " (" + book.getPages() + " pages)");
    }
    
    @Override
    public void visit(Magazine magazine) {
        System.out.println("Magazine: " + magazine.getTitle() + " by " + 
                          magazine.getPublisher() + " (Issue " + magazine.getIssue() + ")");
    }
    
    @Override
    public void visit(Journal journal) {
        System.out.println("Journal: " + journal.getTitle() + " edited by " + 
                          journal.getEditor() + " (Volume " + journal.getVolume() + ")");
    }
}
```

## Use Cases

### 1. Document Structure Processing

```java
public interface DocumentVisitor {
    void visit(Paragraph paragraph);
    void visit(Heading heading);
    void visit(Table table);
    void visit(Image image);
}

public interface DocumentElement {
    void accept(DocumentVisitor visitor);
}

public class Paragraph implements DocumentElement {
    private String text;
    private String style;
    
    public Paragraph(String text, String style) {
        this.text = text;
        this.style = style;
    }
    
    @Override
    public void accept(DocumentVisitor visitor) {
        visitor.visit(this);
    }
    
    public String getText() { return text; }
    public String getStyle() { return style; }
}

public class Heading implements DocumentElement {
    private String text;
    private int level;
    
    public Heading(String text, int level) {
        this.text = text;
        this.level = level;
    }
    
    @Override
    public void accept(DocumentVisitor visitor) {
        visitor.visit(this);
    }
    
    public String getText() { return text; }
    public int getLevel() { return level; }
}

public class Table implements DocumentElement {
    private List<List<String>> data;
    private String caption;
    
    public Table(List<List<String>> data, String caption) {
        this.data = data;
        this.caption = caption;
    }
    
    @Override
    public void accept(DocumentVisitor visitor) {
        visitor.visit(this);
    }
    
    public List<List<String>> getData() { return data; }
    public String getCaption() { return caption; }
}

public class Image implements DocumentElement {
    private String src;
    private String alt;
    private int width;
    private int height;
    
    public Image(String src, String alt, int width, int height) {
        this.src = src;
        this.alt = alt;
        this.width = width;
        this.height = height;
    }
    
    @Override
    public void accept(DocumentVisitor visitor) {
        visitor.visit(this);
    }
    
    public String getSrc() { return src; }
    public String getAlt() { return alt; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
}

// Concrete Visitors
public class HTMLExporter implements DocumentVisitor {
    private StringBuilder html = new StringBuilder();
    
    @Override
    public void visit(Paragraph paragraph) {
        html.append("<p class=\"").append(paragraph.getStyle()).append("\">");
        html.append(paragraph.getText());
        html.append("</p>\n");
    }
    
    @Override
    public void visit(Heading heading) {
        html.append("<h").append(heading.getLevel()).append(">");
        html.append(heading.getText());
        html.append("</h").append(heading.getLevel()).append(">\n");
    }
    
    @Override
    public void visit(Table table) {
        html.append("<table>\n");
        html.append("<caption>").append(table.getCaption()).append("</caption>\n");
        
        for (List<String> row : table.getData()) {
            html.append("<tr>\n");
            for (String cell : row) {
                html.append("<td>").append(cell).append("</td>\n");
            }
            html.append("</tr>\n");
        }
        html.append("</table>\n");
    }
    
    @Override
    public void visit(Image image) {
        html.append("<img src=\"").append(image.getSrc()).append("\" ");
        html.append("alt=\"").append(image.getAlt()).append("\" ");
        html.append("width=\"").append(image.getWidth()).append("\" ");
        html.append("height=\"").append(image.getHeight()).append("\" />\n");
    }
    
    public String getHTML() {
        return html.toString();
    }
}

public class WordCountVisitor implements DocumentVisitor {
    private int wordCount = 0;
    
    @Override
    public void visit(Paragraph paragraph) {
        wordCount += countWords(paragraph.getText());
    }
    
    @Override
    public void visit(Heading heading) {
        wordCount += countWords(heading.getText());
    }
    
    @Override
    public void visit(Table table) {
        for (List<String> row : table.getData()) {
            for (String cell : row) {
                wordCount += countWords(cell);
            }
        }
    }
    
    @Override
    public void visit(Image image) {
        wordCount += countWords(image.getAlt());
    }
    
    private int countWords(String text) {
        return text.split("\\s+").length;
    }
    
    public int getWordCount() {
        return wordCount;
    }
}
```

### 2. Expression Tree Evaluation

```java
public interface ExpressionVisitor {
    int visit(NumberExpression number);
    int visit(AdditionExpression addition);
    int visit(SubtractionExpression subtraction);
    int visit(MultiplicationExpression multiplication);
    int visit(DivisionExpression division);
}

public interface Expression {
    int accept(ExpressionVisitor visitor);
}

public class NumberExpression implements Expression {
    private int value;
    
    public NumberExpression(int value) {
        this.value = value;
    }
    
    @Override
    public int accept(ExpressionVisitor visitor) {
        return visitor.visit(this);
    }
    
    public int getValue() {
        return value;
    }
}

public class AdditionExpression implements Expression {
    private Expression left;
    private Expression right;
    
    public AdditionExpression(Expression left, Expression right) {
        this.left = left;
        this.right = right;
    }
    
    @Override
    public int accept(ExpressionVisitor visitor) {
        return visitor.visit(this);
    }
    
    public Expression getLeft() { return left; }
    public Expression getRight() { return right; }
}

public class SubtractionExpression implements Expression {
    private Expression left;
    private Expression right;
    
    public SubtractionExpression(Expression left, Expression right) {
        this.left = left;
        this.right = right;
    }
    
    @Override
    public int accept(ExpressionVisitor visitor) {
        return visitor.visit(this);
    }
    
    public Expression getLeft() { return left; }
    public Expression getRight() { return right; }
}

public class MultiplicationExpression implements Expression {
    private Expression left;
    private Expression right;
    
    public MultiplicationExpression(Expression left, Expression right) {
        this.left = left;
        this.right = right;
    }
    
    @Override
    public int accept(ExpressionVisitor visitor) {
        return visitor.visit(this);
    }
    
    public Expression getLeft() { return left; }
    public Expression getRight() { return right; }
}

public class DivisionExpression implements Expression {
    private Expression left;
    private Expression right;
    
    public DivisionExpression(Expression left, Expression right) {
        this.left = left;
        this.right = right;
    }
    
    @Override
    public int accept(ExpressionVisitor visitor) {
        return visitor.visit(this);
    }
    
    public Expression getLeft() { return left; }
    public Expression getRight() { return right; }
}

// Concrete Visitors
public class ExpressionEvaluator implements ExpressionVisitor {
    
    @Override
    public int visit(NumberExpression number) {
        return number.getValue();
    }
    
    @Override
    public int visit(AdditionExpression addition) {
        return addition.getLeft().accept(this) + addition.getRight().accept(this);
    }
    
    @Override
    public int visit(SubtractionExpression subtraction) {
        return subtraction.getLeft().accept(this) - subtraction.getRight().accept(this);
    }
    
    @Override
    public int visit(MultiplicationExpression multiplication) {
        return multiplication.getLeft().accept(this) * multiplication.getRight().accept(this);
    }
    
    @Override
    public int visit(DivisionExpression division) {
        int right = division.getRight().accept(this);
        if (right == 0) {
            throw new ArithmeticException("Division by zero");
        }
        return division.getLeft().accept(this) / right;
    }
}

public class ExpressionPrinter implements ExpressionVisitor {
    
    @Override
    public int visit(NumberExpression number) {
        System.out.print(number.getValue());
        return number.getValue();
    }
    
    @Override
    public int visit(AdditionExpression addition) {
        System.out.print("(");
        int left = addition.getLeft().accept(this);
        System.out.print(" + ");
        int right = addition.getRight().accept(this);
        System.out.print(")");
        return left + right;
    }
    
    @Override
    public int visit(SubtractionExpression subtraction) {
        System.out.print("(");
        int left = subtraction.getLeft().accept(this);
        System.out.print(" - ");
        int right = subtraction.getRight().accept(this);
        System.out.print(")");
        return left - right;
    }
    
    @Override
    public int visit(MultiplicationExpression multiplication) {
        System.out.print("(");
        int left = multiplication.getLeft().accept(this);
        System.out.print(" * ");
        int right = multiplication.getRight().accept(this);
        System.out.print(")");
        return left * right;
    }
    
    @Override
    public int visit(DivisionExpression division) {
        System.out.print("(");
        int left = division.getLeft().accept(this);
        System.out.print(" / ");
        int right = division.getRight().accept(this);
        System.out.print(")");
        return left / right;
    }
}
```

### 3. File System Operations

```java
public interface FileSystemVisitor {
    void visit(File file);
    void visit(Directory directory);
    void visit(SymLink symLink);
}

public interface FileSystemElement {
    void accept(FileSystemVisitor visitor);
    String getName();
    long getSize();
}

public class File implements FileSystemElement {
    private String name;
    private long size;
    private String content;
    
    public File(String name, long size, String content) {
        this.name = name;
        this.size = size;
        this.content = content;
    }
    
    @Override
    public void accept(FileSystemVisitor visitor) {
        visitor.visit(this);
    }
    
    @Override
    public String getName() { return name; }
    
    @Override
    public long getSize() { return size; }
    
    public String getContent() { return content; }
}

public class Directory implements FileSystemElement {
    private String name;
    private List<FileSystemElement> children;
    
    public Directory(String name) {
        this.name = name;
        this.children = new ArrayList<>();
    }
    
    public void addChild(FileSystemElement child) {
        children.add(child);
    }
    
    @Override
    public void accept(FileSystemVisitor visitor) {
        visitor.visit(this);
    }
    
    @Override
    public String getName() { return name; }
    
    @Override
    public long getSize() {
        return children.stream().mapToLong(FileSystemElement::getSize).sum();
    }
    
    public List<FileSystemElement> getChildren() { return children; }
}

public class SymLink implements FileSystemElement {
    private String name;
    private FileSystemElement target;
    
    public SymLink(String name, FileSystemElement target) {
        this.name = name;
        this.target = target;
    }
    
    @Override
    public void accept(FileSystemVisitor visitor) {
        visitor.visit(this);
    }
    
    @Override
    public String getName() { return name; }
    
    @Override
    public long getSize() { return target.getSize(); }
    
    public FileSystemElement getTarget() { return target; }
}

// Concrete Visitors
public class FileSystemPrinter implements FileSystemVisitor {
    private int depth = 0;
    
    @Override
    public void visit(File file) {
        printIndent();
        System.out.println("File: " + file.getName() + " (" + file.getSize() + " bytes)");
    }
    
    @Override
    public void visit(Directory directory) {
        printIndent();
        System.out.println("Directory: " + directory.getName() + " (" + directory.getSize() + " bytes)");
        
        depth++;
        for (FileSystemElement child : directory.getChildren()) {
            child.accept(this);
        }
        depth--;
    }
    
    @Override
    public void visit(SymLink symLink) {
        printIndent();
        System.out.println("SymLink: " + symLink.getName() + " -> " + symLink.getTarget().getName());
    }
    
    private void printIndent() {
        for (int i = 0; i < depth; i++) {
            System.out.print("  ");
        }
    }
}

public class FileSystemSearcher implements FileSystemVisitor {
    private String searchTerm;
    private List<FileSystemElement> results;
    
    public FileSystemSearcher(String searchTerm) {
        this.searchTerm = searchTerm.toLowerCase();
        this.results = new ArrayList<>();
    }
    
    @Override
    public void visit(File file) {
        if (file.getName().toLowerCase().contains(searchTerm) ||
            file.getContent().toLowerCase().contains(searchTerm)) {
            results.add(file);
        }
    }
    
    @Override
    public void visit(Directory directory) {
        if (directory.getName().toLowerCase().contains(searchTerm)) {
            results.add(directory);
        }
        
        for (FileSystemElement child : directory.getChildren()) {
            child.accept(this);
        }
    }
    
    @Override
    public void visit(SymLink symLink) {
        if (symLink.getName().toLowerCase().contains(searchTerm)) {
            results.add(symLink);
        }
    }
    
    public List<FileSystemElement> getResults() {
        return results;
    }
}
```

## Advanced Features

### 1. Stateful Visitor

```java
public class StatefulVisitor implements Visitor {
    private Map<String, Integer> statistics;
    
    public StatefulVisitor() {
        this.statistics = new HashMap<>();
    }
    
    @Override
    public void visit(LibraryBook book) {
        statistics.merge("books", 1, Integer::sum);
        statistics.merge("total_pages", book.getPages(), Integer::sum);
        statistics.merge("total_price", (int)book.getPrice(), Integer::sum);
    }
    
    @Override
    public void visit(Magazine magazine) {
        statistics.merge("magazines", 1, Integer::sum);
        statistics.merge("total_price", (int)magazine.getPrice(), Integer::sum);
    }
    
    @Override
    public void visit(Journal journal) {
        statistics.merge("journals", 1, Integer::sum);
        statistics.merge("total_price", (int)journal.getPrice(), Integer::sum);
    }
    
    public Map<String, Integer> getStatistics() {
        return statistics;
    }
    
    public void printReport() {
        System.out.println("=== Library Statistics ===");
        statistics.forEach((key, value) -> 
            System.out.println(key + ": " + value));
    }
}
```

### 2. Composite Visitor

```java
public class CompositeVisitor implements Visitor {
    private List<Visitor> visitors;
    
    public CompositeVisitor(Visitor... visitors) {
        this.visitors = Arrays.asList(visitors);
    }
    
    @Override
    public void visit(LibraryBook book) {
        for (Visitor visitor : visitors) {
            visitor.visit(book);
        }
    }
    
    @Override
    public void visit(Magazine magazine) {
        for (Visitor visitor : visitors) {
            visitor.visit(magazine);
        }
    }
    
    @Override
    public void visit(Journal journal) {
        for (Visitor visitor : visitors) {
            visitor.visit(journal);
        }
    }
}
```

### 3. Generic Visitor

```java
public interface GenericVisitor<T> {
    T visit(LibraryBook book);
    T visit(Magazine magazine);
    T visit(Journal journal);
}

public class GenericPriceCalculator implements GenericVisitor<Double> {
    
    @Override
    public Double visit(LibraryBook book) {
        return book.getPrice();
    }
    
    @Override
    public Double visit(Magazine magazine) {
        return magazine.getPrice();
    }
    
    @Override
    public Double visit(Journal journal) {
        return journal.getPrice();
    }
}

public class GenericStringFormatter implements GenericVisitor<String> {
    
    @Override
    public String visit(LibraryBook book) {
        return String.format("Book: %s by %s", book.getTitle(), book.getAuthor());
    }
    
    @Override
    public String visit(Magazine magazine) {
        return String.format("Magazine: %s (Issue %d)", magazine.getTitle(), magazine.getIssue());
    }
    
    @Override
    public String visit(Journal journal) {
        return String.format("Journal: %s (Volume %d)", journal.getTitle(), journal.getVolume());
    }
}
```

## Benefits

1. **Open/Closed Principle**: Easy to add new operations without modifying existing classes
2. **Separation of Concerns**: Separates algorithms from data structures
3. **Double Dispatch**: Supports polymorphic operations
4. **Extensibility**: Easy to add new visitors for new operations
5. **Reusability**: Visitors can be reused across different object structures
6. **Type Safety**: Compile-time type checking for operations

## Drawbacks

1. **Complexity**: Can add complexity for simple operations
2. **Tight Coupling**: Visitors need to know about all concrete element types
3. **Breaking Encapsulation**: Visitors may need access to internal state
4. **Performance**: Virtual method calls can impact performance
5. **Maintenance**: Adding new element types requires updating all visitors

## Related Patterns

- **Composite**: Often used together for tree structures
- **Strategy**: Can be used to select different visitor implementations
- **Command**: Can encapsulate visitor operations as commands
- **Interpreter**: Can be used to interpret expressions in visitor operations

## Best Practices

1. **Keep Visitors Simple**: Each visitor should have a single responsibility
2. **Use Stateful Visitors**: When you need to accumulate results
3. **Consider Performance**: For performance-critical applications
4. **Document Element Interface**: Clearly document what visitors can access
5. **Use Generic Visitors**: When you need to return different types

## Example: Shopping Cart with Different Tax Calculations

```java
public interface TaxVisitor {
    double visit(Book book);
    double visit(Electronics electronics);
    double visit(Clothing clothing);
}

public interface Product {
    void accept(TaxVisitor visitor);
    String getName();
    double getPrice();
}

public class Book implements Product {
    private String name;
    private double price;
    private String author;
    
    public Book(String name, double price, String author) {
        this.name = name;
        this.price = price;
        this.author = author;
    }
    
    @Override
    public void accept(TaxVisitor visitor) {
        visitor.visit(this);
    }
    
    @Override
    public String getName() { return name; }
    
    @Override
    public double getPrice() { return price; }
    
    public String getAuthor() { return author; }
}

public class Electronics implements Product {
    private String name;
    private double price;
    private String brand;
    
    public Electronics(String name, double price, String brand) {
        this.name = name;
        this.price = price;
        this.brand = brand;
    }
    
    @Override
    public void accept(TaxVisitor visitor) {
        visitor.visit(this);
    }
    
    @Override
    public String getName() { return name; }
    
    @Override
    public double getPrice() { return price; }
    
    public String getBrand() { return brand; }
}

public class Clothing implements Product {
    private String name;
    private double price;
    private String size;
    
    public Clothing(String name, double price, String size) {
        this.name = name;
        this.price = price;
        this.size = size;
    }
    
    @Override
    public void accept(TaxVisitor visitor) {
        visitor.visit(this);
    }
    
    @Override
    public String getName() { return name; }
    
    @Override
    public double getPrice() { return price; }
    
    public String getSize() { return size; }
}

// Concrete Visitors
public class USATaxVisitor implements TaxVisitor {
    
    @Override
    public double visit(Book book) {
        return book.getPrice() * 0.05; // 5% tax on books
    }
    
    @Override
    public double visit(Electronics electronics) {
        return electronics.getPrice() * 0.08; // 8% tax on electronics
    }
    
    @Override
    public double visit(Clothing clothing) {
        return clothing.getPrice() * 0.06; // 6% tax on clothing
    }
}

public class EuropeTaxVisitor implements TaxVisitor {
    
    @Override
    public double visit(Book book) {
        return book.getPrice() * 0.20; // 20% VAT on books
    }
    
    @Override
    public double visit(Electronics electronics) {
        return electronics.getPrice() * 0.25; // 25% VAT on electronics
    }
    
    @Override
    public double visit(Clothing clothing) {
        return clothing.getPrice() * 0.15; // 15% VAT on clothing
    }
}

public class ShoppingCart {
    private List<Product> products;
    
    public ShoppingCart() {
        this.products = new ArrayList<>();
    }
    
    public void addProduct(Product product) {
        products.add(product);
    }
    
    public double calculateTax(TaxVisitor visitor) {
        double totalTax = 0.0;
        for (Product product : products) {
            totalTax += product.accept(visitor);
        }
        return totalTax;
    }
    
    public double getTotalPrice() {
        return products.stream().mapToDouble(Product::getPrice).sum();
    }
    
    public void printReceipt(TaxVisitor visitor) {
        System.out.println("=== Shopping Cart Receipt ===");
        for (Product product : products) {
            System.out.println(product.getName() + ": $" + product.getPrice());
        }
        System.out.println("Subtotal: $" + getTotalPrice());
        System.out.println("Tax: $" + calculateTax(visitor));
        System.out.println("Total: $" + (getTotalPrice() + calculateTax(visitor)));
    }
}
```

## Conclusion

The Visitor Pattern is essential for implementing operations that need to work with different types of objects without modifying their classes. It's particularly useful in compilers, interpreters, document processors, and any scenario where you need to perform different operations on a heterogeneous object structure.
