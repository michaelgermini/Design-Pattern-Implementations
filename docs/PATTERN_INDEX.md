# Design Patterns Index - Complete GoF Collection

## Overview
This index provides navigation to all 23 Gang of Four (GoF) design patterns, organized by category. Each pattern includes a brief description and link to its detailed documentation.

## Pattern Categories

### 🏗️ Creational Patterns (5)
Creational patterns deal with object creation mechanisms, trying to create objects in a manner suitable to the situation.

| # | Pattern | Description | Documentation |
|---|---------|-------------|---------------|
| 1 | **Singleton** | Ensures a class has only one instance and provides global access to it | [📖 01_SINGLETON.md](01_SINGLETON.md) |
| 2 | **Factory Method** | Defines an interface for creating objects but lets subclasses decide which class to instantiate | [📖 02_FACTORY_METHOD.md](02_FACTORY_METHOD.md) |
| 3 | **Abstract Factory** | Provides an interface for creating families of related objects without specifying their concrete classes | [📖 03_ABSTRACT_FACTORY.md](03_ABSTRACT_FACTORY.md) |
| 4 | **Builder** | Constructs complex objects step by step, allowing different representations using the same construction code | [📖 04_BUILDER.md](04_BUILDER.md) |
| 5 | **Prototype** | Creates new objects by cloning an existing object, known as the prototype | [📖 05_PROTOTYPE.md](05_PROTOTYPE.md) |

### 🏛️ Structural Patterns (7)
Structural patterns deal with object composition and relationships between entities.

| # | Pattern | Description | Documentation |
|---|---------|-------------|---------------|
| 6 | **Adapter** | Allows incompatible interfaces to work together by wrapping an existing class with a new interface | [📖 06_ADAPTER.md](06_ADAPTER.md) |
| 7 | **Bridge** | Decouples an abstraction from its implementation so that both can vary independently | [📖 07_BRIDGE.md](07_BRIDGE.md) |
| 8 | **Composite** | Composes objects into tree structures to represent part-whole hierarchies | [📖 08_COMPOSITE.md](08_COMPOSITE.md) |
| 9 | **Decorator** | Attaches additional responsibilities to an object dynamically | [📖 09_DECORATOR.md](09_DECORATOR.md) |
| 10 | **Facade** | Provides a unified interface to a set of interfaces in a subsystem | [📖 10_FACADE.md](10_FACADE.md) |
| 11 | **Flyweight** | Uses sharing to support large numbers of fine-grained objects efficiently | [📖 11_FLYWEIGHT.md](11_FLYWEIGHT.md) |
| 12 | **Proxy** | Provides a surrogate or placeholder for another object to control access to it | [📖 12_PROXY.md](12_PROXY.md) |

### 🎭 Behavioral Patterns (11)
Behavioral patterns deal with communication between objects, how objects interact and distribute responsibility.

| # | Pattern | Description | Documentation |
|---|---------|-------------|---------------|
| 13 | **Chain of Responsibility** | Passes requests along a chain of handlers until one handles it | [📖 13_CHAIN_OF_RESPONSIBILITY.md](13_CHAIN_OF_RESPONSIBILITY.md) |
| 14 | **Command** | Encapsulates a request as an object, allowing parameterization and queuing of requests | [📖 14_COMMAND.md](14_COMMAND.md) |
| 15 | **Iterator** | Provides a way to access elements of a collection without exposing its underlying representation | [📖 15_ITERATOR.md](15_ITERATOR.md) |
| 16 | **Mediator** | Defines an object that encapsulates how a set of objects interact | [📖 16_MEDIATOR.md](16_MEDIATOR.md) |
| 17 | **Memento** | Captures and externalizes an object's internal state without violating encapsulation | [📖 17_MEMENTO.md](17_MEMENTO.md) |
| 18 | **Observer** | Defines a one-to-many dependency between objects so that when one object changes state, all dependents are notified | [📖 18_OBSERVER.md](18_OBSERVER.md) |
| 19 | **State** | Allows an object to alter its behavior when its internal state changes | [📖 19_STATE.md](19_STATE.md) |
| 20 | **Strategy** | Defines a family of algorithms, encapsulates each one, and makes them interchangeable | [📖 20_STRATEGY.md](20_STRATEGY.md) |
| 21 | **Template Method** | Defines the skeleton of an algorithm in a method, deferring some steps to subclasses | [📖 21_TEMPLATE_METHOD.md](21_TEMPLATE_METHOD.md) |
| 22 | **Visitor** | Represents an operation to be performed on elements of an object structure | [📖 22_VISITOR.md](22_VISITOR.md) |

## Quick Reference by Use Case

### Object Creation
- **Need a single instance?** → [Singleton](01_SINGLETON.md)
- **Creating objects based on conditions?** → [Factory Method](02_FACTORY_METHOD.md)
- **Creating families of related objects?** → [Abstract Factory](03_ABSTRACT_FACTORY.md)
- **Complex object construction?** → [Builder](04_BUILDER.md)
- **Cloning existing objects?** → [Prototype](05_PROTOTYPE.md)

### Object Structure
- **Incompatible interfaces?** → [Adapter](06_ADAPTER.md)
- **Separate abstraction from implementation?** → [Bridge](07_BRIDGE.md)
- **Tree-like structures?** → [Composite](08_COMPOSITE.md)
- **Add responsibilities dynamically?** → [Decorator](09_DECORATOR.md)
- **Simplify complex subsystem?** → [Facade](10_FACADE.md)
- **Many similar objects?** → [Flyweight](11_FLYWEIGHT.md)
- **Control object access?** → [Proxy](12_PROXY.md)

### Object Behavior
- **Handle requests through chain?** → [Chain of Responsibility](13_CHAIN_OF_RESPONSIBILITY.md)
- **Encapsulate requests?** → [Command](14_COMMAND.md)
- **Traverse collections?** → [Iterator](15_ITERATOR.md)
- **Centralize object communication?** → [Mediator](16_MEDIATOR.md)
- **Save/restore object state?** → [Memento](17_MEMENTO.md)
- **Notify objects of changes?** → [Observer](18_OBSERVER.md)
- **Change behavior based on state?** → [State](19_STATE.md)
- **Interchangeable algorithms?** → [Strategy](20_STRATEGY.md)
- **Define algorithm skeleton?** → [Template Method](21_TEMPLATE_METHOD.md)
- **Add operations to objects?** → [Visitor](22_VISITOR.md)

## Pattern Relationships

### Common Combinations
- **Factory + Strategy** → Create objects with different behaviors
- **Observer + Command** → Execute commands and notify observers
- **Composite + Visitor** → Traverse tree structures and perform operations
- **Decorator + Factory** → Create decorated objects through factory
- **Proxy + Singleton** → Control access to singleton instances

### Alternative Patterns
- **Singleton vs Factory** → Global access vs controlled creation
- **Adapter vs Facade** → Interface conversion vs subsystem simplification
- **Strategy vs State** → Algorithm selection vs state-dependent behavior
- **Observer vs Mediator** → Loose coupling vs centralized communication

## Learning Path

### Beginner Level (Start Here)
1. [Singleton](01_SINGLETON.md) - Simple and widely used
2. [Factory Method](02_FACTORY_METHOD.md) - Fundamental creation pattern
3. [Observer](18_OBSERVER.md) - Essential for event handling
4. [Strategy](20_STRATEGY.md) - Flexible algorithm selection
5. [Decorator](09_DECORATOR.md) - Dynamic behavior addition

### Intermediate Level
6. [Abstract Factory](03_ABSTRACT_FACTORY.md) - Family creation
7. [Builder](04_BUILDER.md) - Complex object construction
8. [Adapter](06_ADAPTER.md) - Interface compatibility
9. [Command](14_COMMAND.md) - Request encapsulation
10. [State](19_STATE.md) - State-dependent behavior

### Advanced Level
11. [Bridge](07_BRIDGE.md) - Abstraction-implementation separation
12. [Composite](08_COMPOSITE.md) - Tree structures
13. [Facade](10_FACADE.md) - Subsystem simplification
14. [Flyweight](11_FLYWEIGHT.md) - Memory optimization
15. [Proxy](12_PROXY.md) - Access control

### Expert Level
16. [Prototype](05_PROTOTYPE.md) - Object cloning
17. [Chain of Responsibility](13_CHAIN_OF_RESPONSIBILITY.md) - Request handling chain
18. [Iterator](15_ITERATOR.md) - Collection traversal
19. [Mediator](16_MEDIATOR.md) - Object communication
20. [Memento](17_MEMENTO.md) - State preservation
21. [Template Method](21_TEMPLATE_METHOD.md) - Algorithm skeleton
22. [Visitor](22_VISITOR.md) - Operation separation

## Implementation Statistics

### Pattern Complexity
- **Low Complexity**: Singleton, Factory Method, Observer, Strategy
- **Medium Complexity**: Abstract Factory, Builder, Adapter, Command, State
- **High Complexity**: Bridge, Composite, Facade, Flyweight, Proxy, Visitor

### Usage Frequency
- **Very Common**: Singleton, Factory Method, Observer, Strategy, Adapter
- **Common**: Abstract Factory, Builder, Command, State, Decorator
- **Less Common**: Bridge, Composite, Facade, Flyweight, Proxy
- **Specialized**: Chain of Responsibility, Iterator, Mediator, Memento, Template Method, Visitor

## Best Practices Summary

### When to Use Each Pattern
- **Creational**: Use when object creation is complex or needs to be controlled
- **Structural**: Use when you need to organize classes and objects into larger structures
- **Behavioral**: Use when you need to manage algorithms, relationships, and responsibilities between objects

### Anti-Patterns to Avoid
- **Over-engineering**: Don't use patterns for simple problems
- **Pattern abuse**: Don't force patterns where they don't fit
- **Premature optimization**: Don't optimize before understanding the problem

## Related Documentation

### Project Overview
- [📖 PROJECT_OVERVIEW.md](PROJECT_OVERVIEW.md) - Complete project overview
- [📖 DESIGN_PATTERNS_GUIDE.md](DESIGN_PATTERNS_GUIDE.md) - Theoretical foundation
- [📖 IMPLEMENTATION_GUIDE.md](IMPLEMENTATION_GUIDE.md) - Implementation guidelines
- [📖 BEST_PRACTICES.md](BEST_PRACTICES.md) - Best practices and guidelines
- [📖 TUTORIAL.md](TUTORIAL.md) - Step-by-step tutorial
- [📖 QUICK_REFERENCE.md](QUICK_REFERENCE.md) - Quick reference guide

### Pattern Categories
- [📖 CREATIONAL_PATTERNS.md](CREATIONAL_PATTERNS.md) - All creational patterns
- [📖 STRUCTURAL_PATTERNS.md](STRUCTURAL_PATTERNS.md) - All structural patterns
- [📖 BEHAVIORAL_PATTERNS.md](BEHAVIORAL_PATTERNS.md) - All behavioral patterns

---

## Quick Navigation

### 🔍 Search by Name
- [A](01_SINGLETON.md#singleton-pattern) - [B](04_BUILDER.md#builder-pattern) - [C](13_CHAIN_OF_RESPONSIBILITY.md#chain-of-responsibility-pattern) - [D](09_DECORATOR.md#decorator-pattern) - [E](06_ADAPTER.md#adapter-pattern) - [F](02_FACTORY_METHOD.md#factory-method-pattern) - [G](11_FLYWEIGHT.md#flyweight-pattern) - [H](15_ITERATOR.md#iterator-pattern) - [I](16_MEDIATOR.md#mediator-pattern) - [J](17_MEMENTO.md#memento-pattern) - [K](18_OBSERVER.md#observer-pattern) - [L](05_PROTOTYPE.md#prototype-pattern) - [M](12_PROXY.md#proxy-pattern) - [N](19_STATE.md#state-pattern) - [O](20_STRATEGY.md#strategy-pattern) - [P](21_TEMPLATE_METHOD.md#template-method-pattern) - [Q](22_VISITOR.md#visitor-pattern)

### 📊 Pattern Matrix
| Creational | Structural | Behavioral |
|------------|------------|------------|
| [Singleton](01_SINGLETON.md) | [Adapter](06_ADAPTER.md) | [Chain of Responsibility](13_CHAIN_OF_RESPONSIBILITY.md) |
| [Factory Method](02_FACTORY_METHOD.md) | [Bridge](07_BRIDGE.md) | [Command](14_COMMAND.md) |
| [Abstract Factory](03_ABSTRACT_FACTORY.md) | [Composite](08_COMPOSITE.md) | [Iterator](15_ITERATOR.md) |
| [Builder](04_BUILDER.md) | [Decorator](09_DECORATOR.md) | [Mediator](16_MEDIATOR.md) |
| [Prototype](05_PROTOTYPE.md) | [Facade](10_FACADE.md) | [Memento](17_MEMENTO.md) |
| | [Flyweight](11_FLYWEIGHT.md) | [Observer](18_OBSERVER.md) |
| | [Proxy](12_PROXY.md) | [State](19_STATE.md) |
| | | [Strategy](20_STRATEGY.md) |
| | | [Template Method](21_TEMPLATE_METHOD.md) |
| | | [Visitor](22_VISITOR.md) |

---

*This index provides comprehensive navigation to all 23 GoF design patterns with detailed documentation, examples, and best practices for each pattern.*
