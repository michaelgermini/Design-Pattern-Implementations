package ch.hearc.patterns.behavioral;

import java.util.ArrayList;
import java.util.List;

/**
 * Visitor Pattern - Separates algorithms from the objects on which they operate
 */
public class Visitor {
    
    // Visitor interface
    public interface VisitorInterface {
        void visit(LibraryBook book);
        void visit(Magazine magazine);
        void visit(Journal journal);
    }
    
    // Element interface
    public interface Element {
        void accept(VisitorInterface visitor);
    }
    
    // Concrete Element - LibraryBook
    public static class LibraryBook implements Element {
        private String title;
        private String author;
        private int pages;
        private double price;
        
        public LibraryBook(String title, String author, int pages, double price) {
            this.title = title;
            this.author = author;
            this.pages = pages;
            this.price = price;
        }
        
        public String getTitle() { return title; }
        public String getAuthor() { return author; }
        public int getPages() { return pages; }
        public double getPrice() { return price; }
        
        @Override
        public void accept(VisitorInterface visitor) {
            visitor.visit(this);
        }
    }
    
    // Concrete Element - Magazine
    public static class Magazine implements Element {
        private String title;
        private String publisher;
        private int issue;
        private double price;
        
        public Magazine(String title, String publisher, int issue, double price) {
            this.title = title;
            this.publisher = publisher;
            this.issue = issue;
            this.price = price;
        }
        
        public String getTitle() { return title; }
        public String getPublisher() { return publisher; }
        public int getIssue() { return issue; }
        public double getPrice() { return price; }
        
        @Override
        public void accept(VisitorInterface visitor) {
            visitor.visit(this);
        }
    }
    
    // Concrete Element - Journal
    public static class Journal implements Element {
        private String title;
        private String editor;
        private int volume;
        private double price;
        
        public Journal(String title, String editor, int volume, double price) {
            this.title = title;
            this.editor = editor;
            this.volume = volume;
            this.price = price;
        }
        
        public String getTitle() { return title; }
        public String getEditor() { return editor; }
        public int getVolume() { return volume; }
        public double getPrice() { return price; }
        
        @Override
        public void accept(VisitorInterface visitor) {
            visitor.visit(this);
        }
    }
    
    // Concrete Visitor - PriceCalculator
    public static class PriceCalculator implements VisitorInterface {
        private double totalPrice = 0.0;
        
        @Override
        public void visit(LibraryBook book) {
            totalPrice += book.getPrice();
            System.out.println("Book: " + book.getTitle() + " - $" + book.getPrice());
        }
        
        @Override
        public void visit(Magazine magazine) {
            totalPrice += magazine.getPrice();
            System.out.println("Magazine: " + magazine.getTitle() + " - $" + magazine.getPrice());
        }
        
        @Override
        public void visit(Journal journal) {
            totalPrice += journal.getPrice();
            System.out.println("Journal: " + journal.getTitle() + " - $" + journal.getPrice());
        }
        
        public double getTotalPrice() {
            return totalPrice;
        }
        
        public void reset() {
            totalPrice = 0.0;
        }
    }
    
    // Concrete Visitor - InventoryManager
    public static class InventoryManager implements VisitorInterface {
        
        @Override
        public void visit(LibraryBook book) {
            System.out.println("Inventory: Book '" + book.getTitle() + "' by " + book.getAuthor() + 
                             " (" + book.getPages() + " pages)");
        }
        
        @Override
        public void visit(Magazine magazine) {
            System.out.println("Inventory: Magazine '" + magazine.getTitle() + "' by " + magazine.getPublisher() + 
                             " (Issue " + magazine.getIssue() + ")");
        }
        
        @Override
        public void visit(Journal journal) {
            System.out.println("Inventory: Journal '" + journal.getTitle() + "' edited by " + journal.getEditor() + 
                             " (Volume " + journal.getVolume() + ")");
        }
    }
    
    // Object Structure - Library
    public static class Library {
        private List<Element> items;
        
        public Library() {
            this.items = new ArrayList<>();
        }
        
        public void addItem(Element item) {
            items.add(item);
        }
        
        public void accept(VisitorInterface visitor) {
            for (Element item : items) {
                item.accept(visitor);
            }
        }
    }
    
    // Main demonstration class
    static class VisitorDemo {
        
        public static void main(String[] args) {
            System.out.println("[VISITOR] PATTERN DEMONSTRATION");
            System.out.println("===============================");
            
            // Create library items
            LibraryBook book1 = new LibraryBook("Design Patterns", "Gang of Four", 416, 49.99);
            LibraryBook book2 = new LibraryBook("Clean Code", "Robert C. Martin", 464, 39.99);
            Magazine magazine1 = new Magazine("Java World", "Oracle", 15, 12.99);
            Journal journal1 = new Journal("Software Engineering", "IEEE", 8, 25.99);
            
            // Create library and add items
            Library library = new Library();
            library.addItem(book1);
            library.addItem(book2);
            library.addItem(magazine1);
            library.addItem(journal1);
            
            // Use PriceCalculator visitor
            System.out.println("Price Calculation:");
            System.out.println("------------------");
            PriceCalculator priceCalculator = new PriceCalculator();
            library.accept(priceCalculator);
            System.out.println("Total Price: $" + priceCalculator.getTotalPrice());
            
            System.out.println();
            
            // Use InventoryManager visitor
            System.out.println("Inventory Management:");
            System.out.println("---------------------");
            InventoryManager inventoryManager = new InventoryManager();
            library.accept(inventoryManager);
            
            System.out.println();
            System.out.println("[VISITOR] PATTERN BENEFITS:");
            System.out.println("1. Separates algorithms from object structure");
            System.out.println("2. Easy to add new operations without changing classes");
            System.out.println("3. Centralizes related operations");
            System.out.println("4. Supports double dispatch");
        }
    }
}
