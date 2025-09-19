# Usage Guide - Design Patterns and Frameworks

## 🎯 Project Objective

This project contains complete implementations of GoF (Gang of Four) design patterns with practical examples and tests.

## 📁 Project Structure

```
Design Pattern et Frameworks/
├── src/
│   ├── main/java/ch/hearc/patterns/
│   │   ├── creation/           # Creational patterns
│   │   │   ├── Singleton.java
│   │   │   ├── FactoryMethod.java
│   │   │   └── Builder.java
│   │   ├── structural/         # Structural patterns
│   │   │   └── Adapter.java
│   │   ├── behavioral/         # Behavioral patterns
│   │   │   ├── Observer.java
│   │   │   └── Strategy.java
│   │   ├── examples/           # Combined examples
│   │   │   └── PatternDemo.java
│   │   └── Main.java           # Main entry point
│   └── test/java/ch/hearc/patterns/
│       └── creation/
│           └── SingletonTest.java
├── docs/
│   └── DESIGN_PATTERNS_GUIDE.md
├── pom.xml                     # Maven Configuration
├── README.md                   # Main Documentation
└── GUIDE_UTILISATION.md        # This guide
```

## 🚀 Quick Start

### Prerequisites
- Java 11 or higher
- Maven 3.6 or higher
- Recommended IDE: IntelliJ IDEA, Eclipse, or VS Code

### Installation and Compilation

1. **Clone or download the project**
   ```bash
   # If you have Git
   git clone <project-url>
   cd "Design Pattern et Frameworks"
   ```

2. **Compile the project with Maven**
   ```bash
   mvn clean compile
   ```

3. **Run tests**
   ```bash
   mvn test
   ```

4. **Launch the application**
   ```bash
   mvn exec:java -Dexec.mainClass="ch.hearc.patterns.Main"
   ```

## 🎮 Application Usage

### Main Menu
The application provides an interactive menu to explore different patterns:

```bash
java -cp target/classes ch.hearc.patterns.Main
```

### Available Options

1. **singleton** - Singleton pattern demonstration
2. **factory** - Factory Method pattern demonstration
3. **builder** - Builder pattern demonstration
4. **adapter** - Adapter pattern demonstration
5. **observer** - Observer pattern demonstration
6. **strategy** - Strategy pattern demonstration
7. **demo** - Complete demonstration combining several patterns
8. **all** - Execute all patterns

### Usage Examples

```bash
# Run only the Singleton pattern
java -cp target/classes ch.hearc.patterns.Main singleton

# Run all patterns
java -cp target/classes ch.hearc.patterns.Main all

# Show help menu
java -cp target/classes ch.hearc.patterns.Main
```

## 📚 Implemented Patterns

### 1. Creational Patterns

#### Singleton
- **File**: `src/main/java/ch/hearc/patterns/creation/Singleton.java`
- **Test**: `src/test/java/ch/hearc/patterns/creation/SingletonTest.java`
- **Description**: Ensures a class has only one instance
- **Usage**: Global configuration, database connection

#### Factory Method
- **File**: `src/main/java/ch/hearc/patterns/creation/FactoryMethod.java`
- **Description**: Defines an interface for creating objects
- **Usage**: Object creation based on parameters

#### Builder
- **File**: `src/main/java/ch/hearc/patterns/creation/Builder.java`
- **Description**: Constructs complex objects step by step
- **Usage**: Computer construction with different configurations

### 2. Structural Patterns

#### Adapter
- **File**: `src/main/java/ch/hearc/patterns/structural/Adapter.java`
- **Description**: Enables interoperability between incompatible interfaces
- **Usage**: Legacy system integration

### 3. Behavioral Patterns

#### Observer
- **File**: `src/main/java/ch/hearc/patterns/behavioral/Observer.java`
- **Description**: Defines a one-to-many dependency between objects
- **Usage**: Notification system, MVC model

#### Strategy
- **File**: `src/main/java/ch/hearc/patterns/behavioral/Strategy.java`
- **Description**: Defines a family of interchangeable algorithms
- **Usage**: Different payment methods

## 🧪 Testing

### Running Tests
```bash
# All tests
mvn test

# Specific tests
mvn test -Dtest=SingletonTest

# Tests with detailed report
mvn surefire-report:report
```

### Test Structure
- Unit tests for each pattern
- Thread-safety tests for Singleton
- Integration tests for pattern combinations

## 📖 Documentation

### Available Guides
1. **README.md** - Project overview
2. **GUIDE_UTILISATION.md** - This usage guide
3. **docs/DESIGN_PATTERNS_GUIDE.md** - Theoretical guide of patterns

### Code Comments
Each class contains:
- Pattern description
- Usage motivation
- Typical use cases
- Implementation examples

## 🔧 Development

### Adding a New Pattern

1. **Create the class in the correct package**
   ```java
   package ch.hearc.patterns.creation; // or structural/behavioral
   
   /**
    * Pattern [Name] - [Description]
    */
   public class [Name] {
       // Implementation
   }
   ```

2. **Add corresponding tests**
   ```java
   package ch.hearc.patterns.creation;
   
   public class [Name]Test {
       @Test
       void test[Name]() {
           // Tests
       }
   }
   ```

3. **Update Main.java**
   ```java
   case "[name]":
       run[Name]();
       break;
   ```

### Best Practices
- Follow Java naming conventions
- Add explanatory comments
- Include unit tests
- Document use cases

## 🎓 Learning Objectives

This project will allow you to:

✅ **Explain** the need and motivations behind the use of design patterns

✅ **Describe** the main design patterns proposed by GoF

✅ **Implement** a design pattern in Java

✅ **Design** object-oriented systems using patterns

✅ **Adapt and combine** design patterns in complex designs

## 📞 Support

### Common Issues

**Java compilation error**
```bash
# Check Java version
java -version

# Use Java 11+
export JAVA_HOME=/path/to/java11
```

**Maven error**
```bash
# Clean and recompile
mvn clean compile

# Check dependencies
mvn dependency:resolve
```

### Additional Resources
- [Java Documentation](https://docs.oracle.com/en/java/)
- [Maven Guide](https://maven.apache.org/guides/)
- [Design Patterns - GoF](https://en.wikipedia.org/wiki/Design_Patterns)

## 📝 Notes for Students

### Evaluation
- Practical grade based on laboratories
- Presentations and developments
- Final grade ≥ 4.0 to validate the module

### Personal Work
- Study each pattern individually
- Experiment with provided examples
- Create your own implementations
- Prepare group presentations

### Tips
- Start by understanding the problem each pattern solves
- Experiment with provided examples
- Try combining multiple patterns
- Document your discoveries

---

**Good luck in your design patterns learning! 🚀**
