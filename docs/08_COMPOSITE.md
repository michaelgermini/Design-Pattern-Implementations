# Composite Pattern

## Overview
The Composite pattern composes objects into tree structures to represent part-whole hierarchies. It allows clients to treat individual objects and compositions of objects uniformly.

## Intent
- Compose objects into tree structures
- Treat individual objects and compositions uniformly
- Represent part-whole hierarchies
- Allow clients to ignore the difference between individual objects and compositions

## Object Creation Mechanism
The Composite pattern uses a **tree-structured composition** mechanism:
- **Component**: Defines the interface for objects in the composition
- **Leaf**: Represents leaf objects in the composition (no children)
- **Composite**: Defines behavior for components having children
- **Client**: Manipulates objects in the composition through the Component interface

## Structure

```java
// Component interface
public abstract class Component {
    protected String name;
    
    public Component(String name) {
        this.name = name;
    }
    
    public abstract void operation();
    public abstract void add(Component component);
    public abstract void remove(Component component);
    public abstract Component getChild(int index);
    public abstract int getChildrenCount();
}

// Leaf class
public class Leaf extends Component {
    public Leaf(String name) {
        super(name);
    }
    
    @Override
    public void operation() {
        System.out.println("Leaf " + name + " operation");
    }
    
    @Override
    public void add(Component component) {
        throw new UnsupportedOperationException("Cannot add to leaf");
    }
    
    @Override
    public void remove(Component component) {
        throw new UnsupportedOperationException("Cannot remove from leaf");
    }
    
    @Override
    public Component getChild(int index) {
        throw new UnsupportedOperationException("Leaf has no children");
    }
    
    @Override
    public int getChildrenCount() {
        return 0;
    }
}

// Composite class
public class Composite extends Component {
    private List<Component> children = new ArrayList<>();
    
    public Composite(String name) {
        super(name);
    }
    
    @Override
    public void operation() {
        System.out.println("Composite " + name + " operation");
        for (Component child : children) {
            child.operation();
        }
    }
    
    @Override
    public void add(Component component) {
        children.add(component);
    }
    
    @Override
    public void remove(Component component) {
        children.remove(component);
    }
    
    @Override
    public Component getChild(int index) {
        return children.get(index);
    }
    
    @Override
    public int getChildrenCount() {
        return children.size();
    }
}
```

## Implementation Examples

### File System Structure
```java
// Component interface for file system
public abstract class FileSystemComponent {
    protected String name;
    protected int size;
    
    public FileSystemComponent(String name, int size) {
        this.name = name;
        this.size = size;
    }
    
    public abstract void display(String indent);
    public abstract int getSize();
    public abstract void add(FileSystemComponent component);
    public abstract void remove(FileSystemComponent component);
    public abstract FileSystemComponent getChild(int index);
    public abstract int getChildrenCount();
    
    public String getName() {
        return name;
    }
}

// Leaf class for files
public class File extends FileSystemComponent {
    public File(String name, int size) {
        super(name, size);
    }
    
    @Override
    public void display(String indent) {
        System.out.println(indent + "File: " + name + " (" + size + " bytes)");
    }
    
    @Override
    public int getSize() {
        return size;
    }
    
    @Override
    public void add(FileSystemComponent component) {
        throw new UnsupportedOperationException("Cannot add to file");
    }
    
    @Override
    public void remove(FileSystemComponent component) {
        throw new UnsupportedOperationException("Cannot remove from file");
    }
    
    @Override
    public FileSystemComponent getChild(int index) {
        throw new UnsupportedOperationException("File has no children");
    }
    
    @Override
    public int getChildrenCount() {
        return 0;
    }
}

// Composite class for directories
public class Directory extends FileSystemComponent {
    private List<FileSystemComponent> children = new ArrayList<>();
    
    public Directory(String name) {
        super(name, 0);
    }
    
    @Override
    public void display(String indent) {
        System.out.println(indent + "Directory: " + name + " (" + getSize() + " bytes)");
        for (FileSystemComponent child : children) {
            child.display(indent + "  ");
        }
    }
    
    @Override
    public int getSize() {
        int totalSize = 0;
        for (FileSystemComponent child : children) {
            totalSize += child.getSize();
        }
        return totalSize;
    }
    
    @Override
    public void add(FileSystemComponent component) {
        children.add(component);
    }
    
    @Override
    public void remove(FileSystemComponent component) {
        children.remove(component);
    }
    
    @Override
    public FileSystemComponent getChild(int index) {
        return children.get(index);
    }
    
    @Override
    public int getChildrenCount() {
        return children.size();
    }
}
```

### Organization Structure
```java
// Component interface for organization
public abstract class Employee {
    protected String name;
    protected String position;
    protected double salary;
    
    public Employee(String name, String position, double salary) {
        this.name = name;
        this.position = position;
        this.salary = salary;
    }
    
    public abstract void displayDetails(String indent);
    public abstract double getTotalSalary();
    public abstract void add(Employee employee);
    public abstract void remove(Employee employee);
    public abstract Employee getChild(int index);
    public abstract int getChildrenCount();
    
    public String getName() {
        return name;
    }
    
    public String getPosition() {
        return position;
    }
    
    public double getSalary() {
        return salary;
    }
}

// Leaf class for individual employees
public class IndividualEmployee extends Employee {
    public IndividualEmployee(String name, String position, double salary) {
        super(name, position, salary);
    }
    
    @Override
    public void displayDetails(String indent) {
        System.out.println(indent + "Employee: " + name + " (" + position + ") - $" + salary);
    }
    
    @Override
    public double getTotalSalary() {
        return salary;
    }
    
    @Override
    public void add(Employee employee) {
        throw new UnsupportedOperationException("Cannot add to individual employee");
    }
    
    @Override
    public void remove(Employee employee) {
        throw new UnsupportedOperationException("Cannot remove from individual employee");
    }
    
    @Override
    public Employee getChild(int index) {
        throw new UnsupportedOperationException("Individual employee has no children");
    }
    
    @Override
    public int getChildrenCount() {
        return 0;
    }
}

// Composite class for departments
public class Department extends Employee {
    private List<Employee> employees = new ArrayList<>();
    
    public Department(String name) {
        super(name, "Department", 0);
    }
    
    @Override
    public void displayDetails(String indent) {
        System.out.println(indent + "Department: " + name + " (Total Salary: $" + getTotalSalary() + ")");
        for (Employee employee : employees) {
            employee.displayDetails(indent + "  ");
        }
    }
    
    @Override
    public double getTotalSalary() {
        double totalSalary = 0;
        for (Employee employee : employees) {
            totalSalary += employee.getTotalSalary();
        }
        return totalSalary;
    }
    
    @Override
    public void add(Employee employee) {
        employees.add(employee);
    }
    
    @Override
    public void remove(Employee employee) {
        employees.remove(employee);
    }
    
    @Override
    public Employee getChild(int index) {
        return employees.get(index);
    }
    
    @Override
    public int getChildrenCount() {
        return employees.size();
    }
}
```

## Usage Examples

### File System Structure
```java
// Using the composite pattern for file system
Directory root = new Directory("root");
Directory documents = new Directory("documents");
Directory pictures = new Directory("pictures");

File file1 = new File("report.txt", 1024);
File file2 = new File("presentation.pptx", 2048);
File image1 = new File("photo.jpg", 512);
File image2 = new File("screenshot.png", 256);

documents.add(file1);
documents.add(file2);
pictures.add(image1);
pictures.add(image2);

root.add(documents);
root.add(pictures);

// Display the entire structure
root.display("");

// Get total size
System.out.println("Total size: " + root.getSize() + " bytes");
```

### Organization Structure
```java
// Using the composite pattern for organization
Department engineering = new Department("Engineering");
Department marketing = new Department("Marketing");

IndividualEmployee dev1 = new IndividualEmployee("John Doe", "Software Engineer", 80000);
IndividualEmployee dev2 = new IndividualEmployee("Jane Smith", "Senior Engineer", 100000);
IndividualEmployee marketer1 = new IndividualEmployee("Bob Johnson", "Marketing Manager", 70000);

engineering.add(dev1);
engineering.add(dev2);
marketing.add(marketer1);

// Display organization structure
engineering.display("");
marketing.display("");

// Get total salaries
System.out.println("Engineering total salary: $" + engineering.getTotalSalary());
System.out.println("Marketing total salary: $" + marketing.getTotalSalary());
```

## When to Use

### ✅ Use Composite When:
- You want to represent part-whole hierarchies of objects
- You want clients to be able to ignore the difference between compositions of objects and individual objects
- You want to treat a group of objects the same way as a single object
- You want to build a tree structure of objects
- You want to perform operations on the entire structure

### ❌ Don't Use Composite When:
- You have a simple hierarchy with no shared behavior
- You want to enforce strict type checking
- You need to optimize for performance (composite operations can be expensive)
- You have a flat structure with no nesting

## Benefits
- **Uniformity**: Treats individual objects and compositions uniformly
- **Flexibility**: Easy to add new types of components
- **Simplicity**: Clients don't need to know about the internal structure
- **Extensibility**: Easy to add new operations to the entire structure
- **Tree Structure**: Natural representation of hierarchical data

## Drawbacks
- **Type Safety**: Can lose type safety when treating composites and leaves uniformly
- **Performance**: Operations on large structures can be expensive
- **Complexity**: Can make the design overly general
- **Memory Usage**: Additional overhead for composite objects

## Best Practices

### 1. Use Exception Handling for Leaf Operations
```java
public class Leaf extends Component {
    @Override
    public void add(Component component) {
        throw new UnsupportedOperationException("Cannot add to leaf");
    }
    
    @Override
    public void remove(Component component) {
        throw new UnsupportedOperationException("Cannot remove from leaf");
    }
}
```

### 2. Implement Proper Child Management
```java
public class Composite extends Component {
    private List<Component> children = new ArrayList<>();
    
    @Override
    public void add(Component component) {
        if (component == null) {
            throw new IllegalArgumentException("Component cannot be null");
        }
        children.add(component);
    }
    
    @Override
    public void remove(Component component) {
        if (!children.remove(component)) {
            throw new IllegalArgumentException("Component not found");
        }
    }
}
```

### 3. Use Visitor Pattern for Complex Operations
```java
public interface ComponentVisitor {
    void visit(Leaf leaf);
    void visit(Composite composite);
}

public abstract class Component {
    public abstract void accept(ComponentVisitor visitor);
}

public class Leaf extends Component {
    @Override
    public void accept(ComponentVisitor visitor) {
        visitor.visit(this);
    }
}

public class Composite extends Component {
    @Override
    public void accept(ComponentVisitor visitor) {
        visitor.visit(this);
        for (Component child : children) {
            child.accept(visitor);
        }
    }
}
```

## Testing Considerations

### Testing Composite Pattern
```java
@Test
public void testCompositeStructure() {
    Composite composite = new Composite("root");
    Leaf leaf1 = new Leaf("leaf1");
    Leaf leaf2 = new Leaf("leaf2");
    
    composite.add(leaf1);
    composite.add(leaf2);
    
    assertEquals(2, composite.getChildrenCount());
    assertEquals(leaf1, composite.getChild(0));
    assertEquals(leaf2, composite.getChild(1));
}

@Test
public void testLeafOperations() {
    Leaf leaf = new Leaf("leaf");
    
    assertThrows(UnsupportedOperationException.class, () -> {
        leaf.add(new Leaf("child"));
    });
    
    assertThrows(UnsupportedOperationException.class, () -> {
        leaf.remove(new Leaf("child"));
    });
}

@Test
public void testCompositeOperations() {
    Composite composite = new Composite("root");
    Leaf leaf = new Leaf("leaf");
    
    composite.add(leaf);
    assertEquals(1, composite.getChildrenCount());
    
    composite.remove(leaf);
    assertEquals(0, composite.getChildrenCount());
}
```

## Related Patterns
- **Decorator**: Similar structure but focuses on adding responsibilities
- **Chain of Responsibility**: Similar structure but focuses on request handling
- **Visitor**: Often used with Composite for complex operations
- **Iterator**: Used to traverse composite structures

## Real-World Examples
- **File Systems**: Directories and files
- **Organization Charts**: Departments and employees
- **GUI Components**: Windows, panels, and widgets
- **Document Structures**: Sections, paragraphs, and sentences
- **Game Object Hierarchies**: Scenes, objects, and components

## Performance Considerations
- **Tree Traversal**: Can be expensive for deep structures
- **Memory Usage**: Additional overhead for composite objects
- **Operation Cost**: Operations on large structures can be slow
- **Caching**: Consider caching results for expensive operations

## Anti-Patterns to Avoid

### 1. Over-Generalization
```java
// Don't make everything a component if it doesn't need to be
public class SimpleObject extends Component {
    // Don't use Composite for simple objects
}
```

### 2. Ignoring Type Safety
```java
// Don't lose type safety unnecessarily
public class BadComponent {
    public void operation() {
        // Don't ignore the difference between leaves and composites
    }
}
```

### 3. Complex Child Management
```java
// Don't make child management overly complex
public class ComplexComposite extends Component {
    private Map<String, Component> children = new HashMap<>();
    private List<Component> orderedChildren = new ArrayList<>();
    private Set<Component> uniqueChildren = new HashSet<>();
    // Too complex!
}
```

## Advanced Patterns

### Composite with Observer
```java
public abstract class ObservableComponent extends Component {
    private List<ComponentObserver> observers = new ArrayList<>();
    
    public void addObserver(ComponentObserver observer) {
        observers.add(observer);
    }
    
    public void removeObserver(ComponentObserver observer) {
        observers.remove(observer);
    }
    
    protected void notifyObservers() {
        for (ComponentObserver observer : observers) {
            observer.componentChanged(this);
        }
    }
}

public interface ComponentObserver {
    void componentChanged(Component component);
}
```

### Composite with Memento
```java
public class ComponentMemento {
    private String state;
    
    public ComponentMemento(String state) {
        this.state = state;
    }
    
    public String getState() {
        return state;
    }
}

public abstract class Component {
    public abstract ComponentMemento createMemento();
    public abstract void restoreMemento(ComponentMemento memento);
}
```

## Summary
The Composite pattern is essential for representing hierarchical structures and treating individual objects and compositions uniformly. It's particularly useful for building tree structures and performing operations on entire hierarchies. The pattern promotes code reuse and simplifies client code by providing a uniform interface.
