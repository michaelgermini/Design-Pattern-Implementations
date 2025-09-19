package ch.hearc.patterns.behavioral;

/**
 * Chain of Responsibility Pattern - Passes requests along a chain of handlers
 *
 * Motivation:
 * - Avoid coupling the sender of a request to its receiver
 * - Give more than one object a chance to handle the request
 * - Chain the receiving objects and pass the request along the chain
 *
 * Usage:
 * - Event handling systems
 * - Exception handling
 * - Request processing pipelines
 * - Middleware systems
 */

// Handler interface
interface SupportHandler {
    void setNext(SupportHandler next);
    void handleRequest(SupportRequest request);
    boolean canHandle(SupportRequest request);
}

// Request class
class SupportRequest {
    private String description;
    private int priority; // 1=Low, 2=Medium, 3=High, 4=Critical
    private String customerId;
    
    public SupportRequest(String description, int priority, String customerId) {
        this.description = description;
        this.priority = priority;
        this.customerId = customerId;
    }
    
    public String getDescription() { return description; }
    public int getPriority() { return priority; }
    public String getCustomerId() { return customerId; }
    
    @Override
    public String toString() {
        return "SupportRequest{description='" + description + "', priority=" + priority + ", customerId='" + customerId + "'}";
    }
}

// Concrete handlers
class Level1Support implements SupportHandler {
    private SupportHandler next;
    
    @Override
    public void setNext(SupportHandler next) {
        this.next = next;
    }
    
    @Override
    public boolean canHandle(SupportRequest request) {
        return request.getPriority() <= 1;
    }
    
    @Override
    public void handleRequest(SupportRequest request) {
        if (canHandle(request)) {
            System.out.println("Level 1 Support: Handling request - " + request.getDescription());
            System.out.println("Resolution: Basic troubleshooting completed");
        } else if (next != null) {
            System.out.println("Level 1 Support: Cannot handle, escalating to next level");
            next.handleRequest(request);
        } else {
            System.out.println("Level 1 Support: No handler available for this request");
        }
    }
}

class Level2Support implements SupportHandler {
    private SupportHandler next;
    
    @Override
    public void setNext(SupportHandler next) {
        this.next = next;
    }
    
    @Override
    public boolean canHandle(SupportRequest request) {
        return request.getPriority() <= 2;
    }
    
    @Override
    public void handleRequest(SupportRequest request) {
        if (canHandle(request)) {
            System.out.println("Level 2 Support: Handling request - " + request.getDescription());
            System.out.println("Resolution: Advanced troubleshooting and configuration");
        } else if (next != null) {
            System.out.println("Level 2 Support: Cannot handle, escalating to next level");
            next.handleRequest(request);
        } else {
            System.out.println("Level 2 Support: No handler available for this request");
        }
    }
}

class Level3Support implements SupportHandler {
    private SupportHandler next;
    
    @Override
    public void setNext(SupportHandler next) {
        this.next = next;
    }
    
    @Override
    public boolean canHandle(SupportRequest request) {
        return request.getPriority() <= 3;
    }
    
    @Override
    public void handleRequest(SupportRequest request) {
        if (canHandle(request)) {
            System.out.println("Level 3 Support: Handling request - " + request.getDescription());
            System.out.println("Resolution: Expert-level troubleshooting and system analysis");
        } else if (next != null) {
            System.out.println("Level 3 Support: Cannot handle, escalating to next level");
            next.handleRequest(request);
        } else {
            System.out.println("Level 3 Support: No handler available for this request");
        }
    }
}

class ManagerSupport implements SupportHandler {
    private SupportHandler next;
    
    @Override
    public void setNext(SupportHandler next) {
        this.next = next;
    }
    
    @Override
    public boolean canHandle(SupportRequest request) {
        return request.getPriority() <= 4;
    }
    
    @Override
    public void handleRequest(SupportRequest request) {
        if (canHandle(request)) {
            System.out.println("Manager Support: Handling critical request - " + request.getDescription());
            System.out.println("Resolution: Immediate attention and escalation to development team");
        } else if (next != null) {
            System.out.println("Manager Support: Cannot handle, escalating to next level");
            next.handleRequest(request);
        } else {
            System.out.println("Manager Support: No handler available for this request");
        }
    }
}

// Support system that manages the chain
class SupportSystem {
    private SupportHandler firstHandler;
    
    public SupportSystem() {
        // Create the chain
        Level1Support level1 = new Level1Support();
        Level2Support level2 = new Level2Support();
        Level3Support level3 = new Level3Support();
        ManagerSupport manager = new ManagerSupport();
        
        // Set up the chain
        level1.setNext(level2);
        level2.setNext(level3);
        level3.setNext(manager);
        
        firstHandler = level1;
    }
    
    public void processRequest(SupportRequest request) {
        System.out.println("\nProcessing request: " + request);
        firstHandler.handleRequest(request);
    }
}

/**
 * Main class demonstrating Chain of Responsibility pattern usage
 */
public class ChainOfResponsibility {
    public static void main(String[] args) {
        System.out.println("[CHAIN] CHAIN OF RESPONSIBILITY PATTERN DEMONSTRATION");
        System.out.println("===============================================\n");
        
        // Create support system
        SupportSystem supportSystem = new SupportSystem();
        
        // Create different types of support requests
        SupportRequest lowPriority = new SupportRequest("Password reset", 1, "CUST001");
        SupportRequest mediumPriority = new SupportRequest("Application not starting", 2, "CUST002");
        SupportRequest highPriority = new SupportRequest("Database connection issues", 3, "CUST003");
        SupportRequest criticalPriority = new SupportRequest("System down - production affected", 4, "CUST004");
        
        // Process requests through the chain
        supportSystem.processRequest(lowPriority);
        supportSystem.processRequest(mediumPriority);
        supportSystem.processRequest(highPriority);
        supportSystem.processRequest(criticalPriority);
        
        System.out.println("\n[SUCCESS] Chain of Responsibility pattern demonstration completed!");
        System.out.println("Key benefits:");
        System.out.println("- Decouples request sender from receivers");
        System.out.println("- Allows multiple objects to handle requests");
        System.out.println("- Easy to add or remove handlers from the chain");
        System.out.println("- Flexible request processing pipeline");
    }
}
