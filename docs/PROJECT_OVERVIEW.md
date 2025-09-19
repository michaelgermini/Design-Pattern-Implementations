# Design Patterns and Frameworks Project

## Project Overview

This project is a comprehensive implementation of the Gang of Four (GoF) design patterns in Java. It serves as both a learning resource and a practical reference for understanding and implementing design patterns in real-world applications.

## 🎯 Project Goals

- **Educational**: Provide clear, well-documented examples of all major design patterns
- **Practical**: Demonstrate real-world usage scenarios for each pattern
- **Comprehensive**: Cover all three categories of design patterns (Creational, Structural, Behavioral)
- **Interactive**: Allow users to run and experiment with different patterns
- **Professional**: Maintain high code quality and documentation standards

## 📁 Project Structure

```
Design Pattern et Frameworks/
├── src/
│   ├── main/java/ch/hearc/patterns/
│   │   ├── creation/           # Creational Patterns
│   │   │   ├── Singleton.java
│   │   │   ├── SingletonImproved.java
│   │   │   ├── FactoryMethod.java
│   │   │   ├── AbstractFactory.java
│   │   │   ├── Builder.java
│   │   │   ├── Prototype.java
│   │   │   └── PrototypeDemo.java
│   │   ├── structural/         # Structural Patterns
│   │   │   ├── Adapter.java
│   │   │   └── AdapterDemo.java
│   │   ├── behavioral/         # Behavioral Patterns
│   │   │   ├── Observer.java
│   │   │   ├── ObserverDemo.java
│   │   │   └── Strategy.java
│   │   ├── examples/           # Combined Examples
│   │   │   └── PatternDemo.java
│   │   └── Main.java           # Main Application Entry Point
│   └── test/java/ch/hearc/patterns/
│       └── creation/
│           └── SingletonTest.java
├── docs/                       # Documentation
│   ├── CREATIONAL_PATTERNS.md
│   ├── STRUCTURAL_PATTERNS.md
│   ├── BEHAVIORAL_PATTERNS.md
│   ├── DESIGN_PATTERNS_GUIDE.md
│   └── PROJECT_OVERVIEW.md
├── pom.xml                     # Maven Configuration
├── README.md                   # Main Documentation
└── GUIDE_UTILISATION.md        # Usage Guide
```

## 🚀 Getting Started

### Prerequisites

- **Java 8 or higher** (OpenJDK recommended)
- **Apache Maven 3.6+**
- **IDE**: IntelliJ IDEA, Eclipse, or VS Code

### Installation

1. **Clone or download the project**
   ```bash
   git clone <repository-url>
   cd "Design Pattern et Frameworks"
   ```

2. **Compile the project**
   ```bash
   mvn clean compile
   ```

3. **Run the application**
   ```bash
   java -cp "target/classes" ch.hearc.patterns.Main
   ```

## 🎮 Usage

### Interactive Menu

The application provides an interactive menu system:

```bash
java -cp "target/classes" ch.hearc.patterns.Main
```

### Available Commands

| Command | Description | Pattern Category |
|---------|-------------|------------------|
| `singleton` | Singleton Pattern | Creational |
| `factory` | Factory Method Pattern | Creational |
| `builder` | Builder Pattern | Creational |
| `abstract` | Abstract Factory Pattern | Creational |
| `prototype` | Prototype Pattern | Creational |
| `singleton+` | Improved Singleton Patterns | Creational |
| `adapter` | Adapter Pattern | Structural |
| `observer` | Observer Pattern | Behavioral |
| `strategy` | Strategy Pattern | Behavioral |
| `demo` | Complete Demonstration | All |
| `all` | Execute All Patterns | All |

### Examples

```bash
# Run Singleton pattern
java -cp "target/classes" ch.hearc.patterns.Main singleton

# Run Abstract Factory pattern
java -cp "target/classes" ch.hearc.patterns.Main abstract

# Run all patterns
java -cp "target/classes" ch.hearc.patterns.Main all
```

## 📚 Pattern Categories

### 1. Creational Patterns (6 patterns)

**Purpose**: Deal with object creation mechanisms, trying to create objects in a manner suitable to the situation.

| Pattern | Purpose | Complexity | Use Case |
|---------|---------|------------|----------|
| **Singleton** | Ensure single instance | Low | Global state |
| **Factory Method** | Defer instantiation | Medium | Object creation |
| **Abstract Factory** | Create families of objects | High | Product families |
| **Builder** | Construct complex objects | Medium | Complex construction |
| **Prototype** | Clone existing objects | Medium | Object cloning |
| **Improved Singleton** | Thread-safe singletons | Medium | Concurrent access |

### 2. Structural Patterns (1 pattern implemented)

**Purpose**: Deal with object composition and relationships between entities.

| Pattern | Purpose | Complexity | Use Case |
|---------|---------|------------|----------|
| **Adapter** | Interface compatibility | Medium | Legacy integration |

### 3. Behavioral Patterns (2 patterns implemented)

**Purpose**: Deal with communication between objects and assignment of responsibilities.

| Pattern | Purpose | Complexity | Use Case |
|---------|---------|------------|----------|
| **Observer** | Event notification | Medium | Event handling |
| **Strategy** | Algorithm selection | Low | Runtime algorithms |

## 🔧 Technical Details

### Build Configuration

- **Java Version**: 8 (OpenJDK 1.8.0_452)
- **Maven Version**: 3.9.11
- **Encoding**: UTF-8
- **JUnit Version**: 5.8.2

### Dependencies

```xml
<dependencies>
    <!-- JUnit 5 for testing -->
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <version>5.8.2</version>
        <scope>test</scope>
    </dependency>
</dependencies>
```

### Compilation

```bash
# Clean and compile
mvn clean compile

# Run tests
mvn test

# Package
mvn package
```

## 📖 Documentation

### Available Documentation

1. **CREATIONAL_PATTERNS.md** - Comprehensive guide to creational patterns
2. **STRUCTURAL_PATTERNS.md** - Guide to structural patterns
3. **BEHAVIORAL_PATTERNS.md** - Guide to behavioral patterns
4. **DESIGN_PATTERNS_GUIDE.md** - Theoretical background
5. **PROJECT_OVERVIEW.md** - This file

### Documentation Features

- ✅ **Code Examples**: Complete, runnable implementations
- ✅ **Use Cases**: Real-world application scenarios
- ✅ **Benefits & Drawbacks**: Honest assessment of each pattern
- ✅ **Comparison Tables**: Pattern comparison and selection guidance
- ✅ **Best Practices**: Professional development guidelines
- ✅ **Anti-Patterns**: Common mistakes to avoid

## 🎓 Learning Path

### Beginner Level
1. Start with **Singleton** pattern
2. Learn **Factory Method** pattern
3. Understand **Strategy** pattern
4. Practice with **Observer** pattern

### Intermediate Level
1. Study **Abstract Factory** pattern
2. Implement **Builder** pattern
3. Explore **Prototype** pattern
4. Master **Adapter** pattern

### Advanced Level
1. Implement **Improved Singleton** variants
2. Combine multiple patterns
3. Create custom pattern implementations
4. Apply patterns to real-world problems

## 🧪 Testing

### Running Tests

```bash
# Run all tests
mvn test

# Run specific test
mvn test -Dtest=SingletonTest

# Generate test report
mvn surefire-report:report
```

### Test Coverage

- **Unit Tests**: Individual pattern implementations
- **Integration Tests**: Pattern combinations
- **Thread Safety Tests**: Concurrent access scenarios

## 🔄 Development Workflow

### Adding New Patterns

1. **Create Implementation**
   ```java
   package ch.hearc.patterns.structural;
   
   public class NewPattern {
       // Implementation
   }
   ```

2. **Add to Main Menu**
   ```java
   case "newpattern":
       runNewPattern();
       break;
   ```

3. **Create Documentation**
   - Add to appropriate pattern category
   - Include code examples
   - Document use cases

4. **Write Tests**
   ```java
   @Test
   void testNewPattern() {
       // Test implementation
   }
   ```

### Code Standards

- **Naming**: Use descriptive class and method names
- **Documentation**: Include comprehensive JavaDoc
- **Testing**: Maintain high test coverage
- **Examples**: Provide practical usage scenarios

## 🌟 Features

### Interactive Demonstrations

Each pattern includes:
- ✅ **Live demonstrations** with console output
- ✅ **Multiple examples** showing different use cases
- ✅ **Step-by-step explanations** of pattern execution
- ✅ **Real-world scenarios** for practical understanding

### Professional Quality

- ✅ **Clean Code**: Following Robert C. Martin's principles
- ✅ **SOLID Principles**: Proper object-oriented design
- ✅ **Error Handling**: Robust exception management
- ✅ **Performance**: Optimized implementations

### Educational Value

- ✅ **Theory**: Clear explanations of pattern concepts
- ✅ **Practice**: Hands-on implementation examples
- ✅ **Comparison**: Pattern selection guidance
- ✅ **Best Practices**: Professional development tips

## 🚀 Future Enhancements

### Planned Features

1. **Additional Patterns**
   - Decorator Pattern
   - Command Pattern
   - State Pattern
   - Template Method Pattern
   - Chain of Responsibility Pattern

2. **Advanced Features**
   - GUI demonstrations
   - Performance benchmarks
   - Pattern combination examples
   - Real-world case studies

3. **Documentation Improvements**
   - Video tutorials
   - Interactive diagrams
   - Code walkthroughs
   - Pattern selection wizard

## 🤝 Contributing

### How to Contribute

1. **Fork the repository**
2. **Create a feature branch**
3. **Implement your changes**
4. **Add tests and documentation**
5. **Submit a pull request**

### Contribution Guidelines

- Follow existing code style
- Add comprehensive documentation
- Include unit tests
- Provide practical examples
- Update relevant documentation

## 📄 License

This project is provided as educational material. Feel free to use, modify, and distribute for learning purposes.

## 🙏 Acknowledgments

- **Gang of Four**: Original design patterns authors
- **Java Community**: For excellent documentation and examples
- **Open Source Community**: For tools and frameworks used

## 📞 Support

### Getting Help

- **Documentation**: Check the `docs/` directory
- **Examples**: Run the interactive demonstrations
- **Issues**: Report problems through the issue tracker

### Resources

- [Design Patterns: Elements of Reusable Object-Oriented Software](https://en.wikipedia.org/wiki/Design_Patterns)
- [Head First Design Patterns](https://www.oreilly.com/library/view/head-first-design/0596007124/)
- [Clean Code by Robert C. Martin](https://www.amazon.com/Clean-Code-Handbook-Software-Craftsmanship/dp/0132350884)

---

**Happy Learning! 🎓**

This project aims to make design patterns accessible, understandable, and practical for developers at all levels.
