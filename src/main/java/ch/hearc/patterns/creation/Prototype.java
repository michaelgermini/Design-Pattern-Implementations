package ch.hearc.patterns.creation;

import java.util.HashMap;
import java.util.Map;

/**
 * Prototype Pattern - Create new objects by cloning existing ones
 * 
 * Motivation:
 * - Avoid expensive object creation by cloning existing instances
 * - Create objects without knowing their exact classes
 * - Reduce subclassing for object creation
 * 
 * Usage:
 * - Document cloning (Word, Excel, etc.)
 * - Game object spawning
 * - Database record duplication
 */

// Prototype interface
interface Prototype extends Cloneable {
    Prototype clone();
    void configure(String name, String content);
    void display();
}

// Concrete Prototype 1
class Document implements Prototype {
    private String name;
    private String content;
    private String type;
    
    public Document(String type) {
        this.type = type;
        this.name = "Untitled " + type;
        this.content = "Default " + type + " content";
    }
    
    @Override
    public Prototype clone() {
        Document copy = new Document(this.type);
        copy.name = this.name;
        copy.content = this.content;
        return copy;
    }
    
    @Override
    public void configure(String name, String content) {
        this.name = name;
        this.content = content;
    }
    
    @Override
    public void display() {
        System.out.println("Document: " + name);
        System.out.println("Type: " + type);
        System.out.println("Content: " + content);
        System.out.println("Hash: " + this.hashCode());
    }
}

// Concrete Prototype 2
class Spreadsheet implements Prototype {
    private String name;
    private String content;
    private int rows;
    private int columns;
    
    public Spreadsheet() {
        this.name = "Untitled Spreadsheet";
        this.content = "Empty spreadsheet";
        this.rows = 10;
        this.columns = 5;
    }
    
    @Override
    public Prototype clone() {
        Spreadsheet copy = new Spreadsheet();
        copy.name = this.name;
        copy.content = this.content;
        copy.rows = this.rows;
        copy.columns = this.columns;
        return copy;
    }
    
    @Override
    public void configure(String name, String content) {
        this.name = name;
        this.content = content;
    }
    
    @Override
    public void display() {
        System.out.println("Spreadsheet: " + name);
        System.out.println("Content: " + content);
        System.out.println("Size: " + rows + "x" + columns);
        System.out.println("Hash: " + this.hashCode());
    }
    
    public void setSize(int rows, int columns) {
        this.rows = rows;
        this.columns = columns;
    }
}

// Prototype Registry
class DocumentRegistry {
    private static Map<String, Prototype> registry = new HashMap<>();
    
    static {
        // Pre-populate with common document types
        registry.put("word", new Document("Word"));
        registry.put("excel", new Document("Excel"));
        registry.put("powerpoint", new Document("PowerPoint"));
        registry.put("spreadsheet", new Spreadsheet());
    }
    
    public static Prototype getDocument(String type) {
        Prototype prototype = registry.get(type.toLowerCase());
        if (prototype != null) {
            return prototype.clone();
        }
        throw new IllegalArgumentException("Unknown document type: " + type);
    }
    
    public static void registerDocument(String name, Prototype prototype) {
        registry.put(name.toLowerCase(), prototype);
    }
}

// Client Application
class DocumentManager {
    public static void createDocument(String type, String name, String content) {
        try {
            System.out.println("Creating " + type + " document...");
            Prototype document = DocumentRegistry.getDocument(type);
            document.configure(name, content);
            document.display();
            System.out.println();
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    public static void createMultipleCopies(String type, String name, String content, int count) {
        System.out.println("Creating " + count + " copies of " + type + " document...");
        for (int i = 1; i <= count; i++) {
            Prototype document = DocumentRegistry.getDocument(type);
            document.configure(name + " - Copy " + i, content);
            document.display();
        }
        System.out.println();
    }
}


