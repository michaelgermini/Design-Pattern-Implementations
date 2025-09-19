package ch.hearc.patterns.structural;

/**
 * Adapter Pattern - Enables interoperability between incompatible interfaces
 * 
 * Motivation:
 * - Allow classes with incompatible interfaces to collaborate
 * - Reuse existing code with a new interface
 * - Integrate third-party libraries
 * 
 * Usage:
 * - External library integration
 * - Legacy code migration
 * - API adaptation
 */

// Target interface (the one the client expects)
interface Target {
    void request();
}

// Existing interface (incompatible)
interface Adaptee {
    void specificRequest();
}

// Implementation of the existing interface
class ConcreteAdaptee implements Adaptee {
    @Override
    public void specificRequest() {
        System.out.println("Specific request from Adaptee");
    }
}

// Adapter - bridges Target and Adaptee
class Adapter implements Target {
    private Adaptee adaptee;
    
    public Adapter(Adaptee adaptee) {
        this.adaptee = adaptee;
    }
    
    @Override
    public void request() {
        System.out.println("Adapter: converting the request");
        adaptee.specificRequest();
    }
}

// Client that uses the Target interface
class Client {
    public void useTarget(Target target) {
        System.out.println("Client: using the Target interface");
        target.request();
    }
}
