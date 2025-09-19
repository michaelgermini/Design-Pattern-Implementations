package ch.hearc.patterns.creation;

/**
 * Main class demonstrating the Prototype pattern
 */
public class PrototypeDemo {
    
    public static void main(String[] args) {
        System.out.println("=== PROTOTYPE PATTERN DEMO ===\n");
        
        // Create different types of documents
        DocumentManager.createDocument("word", "My Document", "This is a Word document");
        DocumentManager.createDocument("excel", "My Spreadsheet", "This is an Excel document");
        DocumentManager.createDocument("spreadsheet", "Custom Spreadsheet", "This is a custom spreadsheet");
        
        // Create multiple copies
        DocumentManager.createMultipleCopies("word", "Template Document", "This is a template", 3);
        
        // Demonstrate cloning with custom document
        System.out.println("=== Custom Document Cloning ===");
        Document customDoc = new Document("Custom");
        customDoc.configure("Original", "Original content");
        System.out.println("Original document:");
        customDoc.display();
        
        System.out.println("\nCloned document:");
        Document clonedDoc = (Document) customDoc.clone();
        clonedDoc.configure("Cloned", "Modified content");
        clonedDoc.display();
        
        System.out.println("\n=== Pattern Benefits ===");
        System.out.println("✓ Avoid expensive object creation");
        System.out.println("✓ Create objects without knowing their classes");
        System.out.println("✓ Reduce subclassing for object creation");
        System.out.println("✓ Pre-configured objects in registry");
    }
}
