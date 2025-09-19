package ch.hearc.patterns.creation;

/**
 * Abstract Factory Pattern - Creates families of related objects
 * 
 * Motivation:
 * - Create families of related objects without specifying their concrete classes
 * - Ensure that created objects are compatible with each other
 * - Support multiple product families
 * 
 * Usage:
 * - UI frameworks (Windows/Mac/Linux components)
 * - Database access layers
 * - Cross-platform applications
 */

// Abstract Product A
interface Button {
    void render();
    void onClick();
}

// Abstract Product B
interface Checkbox {
    void render();
    void onCheck();
}

// Concrete Product A1
class WindowsButton implements Button {
    @Override
    public void render() {
        System.out.println("Rendering Windows-style button");
    }
    
    @Override
    public void onClick() {
        System.out.println("Windows button clicked");
    }
}

// Concrete Product A2
class MacButton implements Button {
    @Override
    public void render() {
        System.out.println("Rendering Mac-style button");
    }
    
    @Override
    public void onClick() {
        System.out.println("Mac button clicked");
    }
}

// Concrete Product B1
class WindowsCheckbox implements Checkbox {
    @Override
    public void render() {
        System.out.println("Rendering Windows-style checkbox");
    }
    
    @Override
    public void onCheck() {
        System.out.println("Windows checkbox checked");
    }
}

// Concrete Product B2
class MacCheckbox implements Checkbox {
    @Override
    public void render() {
        System.out.println("Rendering Mac-style checkbox");
    }
    
    @Override
    public void onCheck() {
        System.out.println("Mac checkbox checked");
    }
}

// Abstract Factory
interface GUIFactory {
    Button createButton();
    Checkbox createCheckbox();
}

// Concrete Factory 1
class WindowsFactory implements GUIFactory {
    @Override
    public Button createButton() {
        return new WindowsButton();
    }
    
    @Override
    public Checkbox createCheckbox() {
        return new WindowsCheckbox();
    }
}

// Concrete Factory 2
class MacFactory implements GUIFactory {
    @Override
    public Button createButton() {
        return new MacButton();
    }
    
    @Override
    public Checkbox createCheckbox() {
        return new MacCheckbox();
    }
}

// Client Application
class Application {
    private Button button;
    private Checkbox checkbox;
    
    public Application(GUIFactory factory) {
        this.button = factory.createButton();
        this.checkbox = factory.createCheckbox();
    }
    
    public void render() {
        System.out.println("=== Application Rendering ===");
        button.render();
        checkbox.render();
    }
    
    public void interact() {
        System.out.println("=== Application Interaction ===");
        button.onClick();
        checkbox.onCheck();
    }
}

/**
 * Main class demonstrating the Abstract Factory pattern
 */
public class AbstractFactory {
    
    public static void main(String[] args) {
        System.out.println("=== ABSTRACT FACTORY PATTERN DEMO ===\n");
        
        // Create Windows application
        System.out.println("Creating Windows Application:");
        GUIFactory windowsFactory = new WindowsFactory();
        Application windowsApp = new Application(windowsFactory);
        windowsApp.render();
        windowsApp.interact();
        
        System.out.println();
        
        // Create Mac application
        System.out.println("Creating Mac Application:");
        GUIFactory macFactory = new MacFactory();
        Application macApp = new Application(macFactory);
        macApp.render();
        macApp.interact();
        
        System.out.println("\n=== Pattern Benefits ===");
        System.out.println("✓ Products from same family are compatible");
        System.out.println("✓ Easy to add new product families");
        System.out.println("✓ Client code is independent of concrete classes");
    }
}
