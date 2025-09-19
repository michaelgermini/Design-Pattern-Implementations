package ch.hearc.patterns.behavioral;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Iterator Pattern - Provides a way to access elements of a collection
 * without exposing its underlying representation
 */
public class Iterator {
    
    // Iterator interface
    public interface IteratorInterface<T> {
        boolean hasNext();
        T next();
        void reset();
    }
    
    // Aggregate interface
    public interface Aggregate<T> {
        IteratorInterface<T> createIterator();
    }
    
    // Book class
    public static class Book {
        private String title;
        private String author;
        private int year;
        
        public Book(String title, String author, int year) {
            this.title = title;
            this.author = author;
            this.year = year;
        }
        
        public String getTitle() { return title; }
        public String getAuthor() { return author; }
        public int getYear() { return year; }
        
        @Override
        public String toString() {
            return title + " by " + author + " (" + year + ")";
        }
    }
    
    // Concrete Aggregate - BookCollection
    public static class BookCollection implements Aggregate<Book> {
        private List<Book> books;
        
        public BookCollection() {
            this.books = new ArrayList<>();
        }
        
        @Override
        public IteratorInterface<Book> createIterator() {
            return new BookIterator(this);
        }
        
        public void add(Book book) {
            books.add(book);
        }
        
        public int size() {
            return books.size();
        }
        
        public Book get(int index) {
            return books.get(index);
        }
    }
    
    // Concrete Iterator - BookIterator
    public static class BookIterator implements IteratorInterface<Book> {
        private BookCollection collection;
        private int currentIndex;
        
        public BookIterator(BookCollection collection) {
            this.collection = collection;
            this.currentIndex = 0;
        }
        
        @Override
        public boolean hasNext() {
            return currentIndex < collection.size();
        }
        
        @Override
        public Book next() {
            if (hasNext()) {
                return collection.get(currentIndex++);
            }
            return null;
        }
        
        @Override
        public void reset() {
            currentIndex = 0;
        }
    }
    
    // Main demonstration class
    static class IteratorDemo {
        
        public static void main(String[] args) {
            System.out.println("[ITERATOR] PATTERN DEMONSTRATION");
            System.out.println("================================");
            
            // Create a book collection
            BookCollection library = new BookCollection();
            
            // Add some books
            library.add(new Book("Design Patterns", "Gang of Four", 1994));
            library.add(new Book("Clean Code", "Robert C. Martin", 2008));
            library.add(new Book("Refactoring", "Martin Fowler", 1999));
            library.add(new Book("The Pragmatic Programmer", "Andrew Hunt", 1999));
            
            System.out.println("Library contains " + library.size() + " books:");
            System.out.println();
            
            // Use iterator to traverse the collection
            IteratorInterface<Book> iterator = library.createIterator();
            
            System.out.println("Iterating through books:");
            while (iterator.hasNext()) {
                Book book = iterator.next();
                System.out.println("- " + book);
            }
            
            System.out.println();
            System.out.println("Resetting iterator and iterating again:");
            iterator.reset();
            
            while (iterator.hasNext()) {
                Book book = iterator.next();
                System.out.println("- " + book);
            }
            
            System.out.println();
            System.out.println("[ITERATOR] PATTERN BENEFITS:");
            System.out.println("1. Encapsulates traversal logic");
            System.out.println("2. Provides uniform interface for different collections");
            System.out.println("3. Supports multiple simultaneous traversals");
            System.out.println("4. Hides collection implementation details");
        }
    }
}
