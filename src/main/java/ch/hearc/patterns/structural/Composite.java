package ch.hearc.patterns.structural;

/**
 * Composite Pattern - Composes objects into tree structures
 *
 * Motivation:
 * - Treat individual objects and compositions uniformly
 * - Represent part-whole hierarchies
 * - Simplify client code that deals with tree structures
 *
 * Usage:
 * - File system structures
 * - GUI component hierarchies
 * - Organization charts
 * - Menu systems
 */

import java.util.ArrayList;
import java.util.List;

// Component interface
interface FileSystemComponent {
    void display(int indent);
    String getName();
    long getSize();
    void add(FileSystemComponent component);
    void remove(FileSystemComponent component);
    List<FileSystemComponent> getChildren();
}

// Leaf class (individual file)
class File implements FileSystemComponent {
    private String name;
    private long size;
    
    public File(String name, long size) {
        this.name = name;
        this.size = size;
    }
    
    @Override
    public void display(int indent) {
        StringBuilder spaces = new StringBuilder();
        for (int i = 0; i < indent; i++) {
            spaces.append("  ");
        }
        System.out.println(spaces + "[FILE] " + name + " (" + size + " bytes)");
    }
    
    @Override
    public String getName() {
        return name;
    }
    
    @Override
    public long getSize() {
        return size;
    }
    
    @Override
    public void add(FileSystemComponent component) {
        throw new UnsupportedOperationException("Cannot add to a file");
    }
    
    @Override
    public void remove(FileSystemComponent component) {
        throw new UnsupportedOperationException("Cannot remove from a file");
    }
    
    @Override
    public List<FileSystemComponent> getChildren() {
        return new ArrayList<>();
    }
}

// Composite class (directory)
class Directory implements FileSystemComponent {
    private String name;
    private List<FileSystemComponent> children;
    
    public Directory(String name) {
        this.name = name;
        this.children = new ArrayList<>();
    }
    
    @Override
    public void display(int indent) {
        StringBuilder spaces = new StringBuilder();
        for (int i = 0; i < indent; i++) {
            spaces.append("  ");
        }
        System.out.println(spaces + "[DIR] " + name + " (" + getSize() + " bytes)");
        
        for (FileSystemComponent child : children) {
            child.display(indent + 1);
        }
    }
    
    @Override
    public String getName() {
        return name;
    }
    
    @Override
    public long getSize() {
        long totalSize = 0;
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
    public List<FileSystemComponent> getChildren() {
        return new ArrayList<>(children);
    }
}

// Client class that works with the composite structure
class FileSystemManager {
    private FileSystemComponent root;
    
    public FileSystemManager(FileSystemComponent root) {
        this.root = root;
    }
    
    public void displayFileSystem() {
        System.out.println("File System Structure:");
        System.out.println("======================");
        root.display(0);
    }
    
    public void searchFiles(String name) {
        System.out.println("\nSearching for files containing '" + name + "':");
        searchRecursive(root, name.toLowerCase());
    }
    
    private void searchRecursive(FileSystemComponent component, String searchTerm) {
        if (component.getName().toLowerCase().contains(searchTerm)) {
            System.out.println("Found: " + component.getName());
        }
        
        for (FileSystemComponent child : component.getChildren()) {
            searchRecursive(child, searchTerm);
        }
    }
    
    public long getTotalSize() {
        return root.getSize();
    }
}

/**
 * Main class demonstrating Composite pattern usage
 */
public class Composite {
    public static void main(String[] args) {
        System.out.println("[COMPOSITE] COMPOSITE PATTERN DEMONSTRATION");
        System.out.println("==================================\n");
        
        // Create file system structure
        Directory root = new Directory("Root");
        
        Directory documents = new Directory("Documents");
        Directory pictures = new Directory("Pictures");
        Directory music = new Directory("Music");
        
        // Add files to documents
        documents.add(new File("report.pdf", 1024000));
        documents.add(new File("presentation.pptx", 2048000));
        documents.add(new File("notes.txt", 512));
        
        // Add files to pictures
        pictures.add(new File("vacation.jpg", 3072000));
        pictures.add(new File("family.png", 1536000));
        
        // Add files to music
        music.add(new File("song1.mp3", 5120000));
        music.add(new File("song2.mp3", 4096000));
        
        // Add subdirectories
        Directory work = new Directory("Work");
        work.add(new File("project.docx", 819200));
        work.add(new File("meeting.txt", 256));
        documents.add(work);
        
        // Build the tree
        root.add(documents);
        root.add(pictures);
        root.add(music);
        
        // Create file system manager
        FileSystemManager manager = new FileSystemManager(root);
        
        // Display the structure
        manager.displayFileSystem();
        
        // Search for files
        manager.searchFiles("song");
        manager.searchFiles("work");
        
        // Show total size
        System.out.println("\nTotal file system size: " + manager.getTotalSize() + " bytes");
        
        System.out.println("\n[SUCCESS] Composite pattern demonstration completed!");
        System.out.println("Key benefits:");
        System.out.println("- Uniform treatment of individual and composite objects");
        System.out.println("- Easy to add new types of components");
        System.out.println("- Simplifies client code dealing with tree structures");
    }
}
