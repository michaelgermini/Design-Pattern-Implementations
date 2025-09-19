package ch.hearc.patterns.creation;

/**
 * Factory Method Pattern - Defines an interface for creating objects
 * 
 * Motivation:
 * - Define an interface for creating objects
 * - Let subclasses decide which class to instantiate
 * - Defer instantiation to subclasses
 * 
 * Usage:
 * - Object creation based on parameters
 * - Plugin frameworks
 * - Object creation in libraries
 */

// Product interface
interface Product {
    void operation();
    String getName();
}

// Concrete product A
class ConcreteProductA implements Product {
    @Override
    public void operation() {
        System.out.println("Product A operation");
    }
    
    @Override
    public String getName() {
        return "Product A";
    }
}

// Concrete product B
class ConcreteProductB implements Product {
    @Override
    public void operation() {
        System.out.println("Product B operation");
    }
    
    @Override
    public String getName() {
        return "Product B";
    }
}

// Creator interface (Factory)
interface Creator {
    Product createProduct();
    void useProduct();
}

// Concrete creator A
class ConcreteCreatorA implements Creator {
    @Override
    public Product createProduct() {
        return new ConcreteProductA();
    }
    
    @Override
    public void useProduct() {
        Product product = createProduct();
        System.out.println("Creator A uses: " + product.getName());
        product.operation();
    }
}

// Concrete creator B
class ConcreteCreatorB implements Creator {
    @Override
    public Product createProduct() {
        return new ConcreteProductB();
    }
    
    @Override
    public void useProduct() {
        Product product = createProduct();
        System.out.println("Creator B uses: " + product.getName());
        product.operation();
    }
}

/**
 * Main class demonstrating Factory Method usage
 */
public class FactoryMethod {
    
    public static void main(String[] args) {
        // Usage with different creators
        Creator creatorA = new ConcreteCreatorA();
        Creator creatorB = new ConcreteCreatorB();
        
        creatorA.useProduct();
        creatorB.useProduct();
        
        // Direct product creation
        Product productA = creatorA.createProduct();
        Product productB = creatorB.createProduct();
        
        System.out.println("Produits créés: " + productA.getName() + ", " + productB.getName());
    }
}
