# Iterator Pattern

## Overview

The **Iterator Pattern** provides a way to access the elements of an aggregate object sequentially without exposing its underlying representation.

## Intent

- Provide a way to access the elements of an aggregate object sequentially
- Hide the internal structure of the aggregate
- Support multiple traversal methods
- Provide a uniform interface for different collection types
- Support concurrent iteration

## Structure

```
┌─────────────┐    ┌─────────────────┐    ┌─────────────┐
│   Client    │───▶│   Iterator      │───▶│  Aggregate  │
│             │    │                 │    │             │
└─────────────┘    └─────────────────┘    └─────────────┘
                           │                       │
                    ┌─────────────────┐    ┌─────────────────┐
                    │ ConcreteIterator│    │ ConcreteAggregate│
                    └─────────────────┘    └─────────────────┘
```

## Participants

- **Iterator**: Defines an interface for accessing and traversing elements
- **ConcreteIterator**: Implements the Iterator interface and keeps track of the current position
- **Aggregate**: Defines an interface for creating an Iterator object
- **ConcreteAggregate**: Implements the Iterator creation interface to return an instance of the proper ConcreteIterator

## Implementation

### Iterator Interface

```java
public interface Iterator<T> {
    boolean hasNext();
    T next();
    void remove();
    void reset();
}
```

### Aggregate Interface

```java
public interface Aggregate<T> {
    Iterator<T> createIterator();
    int size();
    T get(int index);
}
```

### Concrete Aggregate

```java
public class BookCollection implements Aggregate<Book> {
    private List<Book> books;
    
    public BookCollection() {
        this.books = new ArrayList<>();
    }
    
    @Override
    public Iterator<Book> createIterator() {
        return new BookIterator(this);
    }
    
    @Override
    public int size() {
        return books.size();
    }
    
    @Override
    public Book get(int index) {
        return books.get(index);
    }
    
    public void addBook(Book book) {
        books.add(book);
    }
}
```

### Concrete Iterator

```java
public class BookIterator implements Iterator<Book> {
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
        throw new NoSuchElementException();
    }
    
    @Override
    public void remove() {
        // Implementation depends on collection type
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void reset() {
        currentIndex = 0;
    }
}
```

## Use Cases

### 1. Custom Collection Iteration

```java
public class TreeNode<T> {
    private T data;
    private List<TreeNode<T>> children;
    
    public TreeNode(T data) {
        this.data = data;
        this.children = new ArrayList<>();
    }
    
    public void addChild(TreeNode<T> child) {
        children.add(child);
    }
    
    public T getData() {
        return data;
    }
    
    public List<TreeNode<T>> getChildren() {
        return children;
    }
}

public class TreeIterator<T> implements Iterator<T> {
    private Stack<TreeNode<T>> stack;
    
    public TreeIterator(TreeNode<T> root) {
        this.stack = new Stack<>();
        if (root != null) {
            stack.push(root);
        }
    }
    
    @Override
    public boolean hasNext() {
        return !stack.isEmpty();
    }
    
    @Override
    public T next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        
        TreeNode<T> current = stack.pop();
        
        // Push children in reverse order (for pre-order traversal)
        for (int i = current.getChildren().size() - 1; i >= 0; i--) {
            stack.push(current.getChildren().get(i));
        }
        
        return current.getData();
    }
    
    @Override
    public void remove() {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void reset() {
        // Would need to store root reference to reset
        throw new UnsupportedOperationException();
    }
}
```

### 2. Multiple Iterator Types

```java
public class ArrayIterator<T> implements Iterator<T> {
    private T[] array;
    private int currentIndex;
    private boolean forward;
    
    public ArrayIterator(T[] array, boolean forward) {
        this.array = array;
        this.forward = forward;
        this.currentIndex = forward ? 0 : array.length - 1;
    }
    
    @Override
    public boolean hasNext() {
        return forward ? currentIndex < array.length : currentIndex >= 0;
    }
    
    @Override
    public T next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        
        T element = array[currentIndex];
        currentIndex += forward ? 1 : -1;
        return element;
    }
    
    @Override
    public void remove() {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void reset() {
        currentIndex = forward ? 0 : array.length - 1;
    }
}
```

### 3. Filtered Iterator

```java
public class FilteredIterator<T> implements Iterator<T> {
    private Iterator<T> iterator;
    private Predicate<T> filter;
    private T nextElement;
    private boolean hasNext;
    
    public FilteredIterator(Iterator<T> iterator, Predicate<T> filter) {
        this.iterator = iterator;
        this.filter = filter;
        findNext();
    }
    
    @Override
    public boolean hasNext() {
        return hasNext;
    }
    
    @Override
    public T next() {
        if (!hasNext) {
            throw new NoSuchElementException();
        }
        
        T result = nextElement;
        findNext();
        return result;
    }
    
    private void findNext() {
        hasNext = false;
        while (iterator.hasNext()) {
            T element = iterator.next();
            if (filter.test(element)) {
                nextElement = element;
                hasNext = true;
                break;
            }
        }
    }
    
    @Override
    public void remove() {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void reset() {
        throw new UnsupportedOperationException();
    }
}
```

## Advanced Features

### 1. Bidirectional Iterator

```java
public interface BidirectionalIterator<T> extends Iterator<T> {
    boolean hasPrevious();
    T previous();
    int nextIndex();
    int previousIndex();
}

public class BidirectionalArrayIterator<T> implements BidirectionalIterator<T> {
    private T[] array;
    private int currentIndex;
    
    public BidirectionalArrayIterator(T[] array) {
        this.array = array;
        this.currentIndex = -1; // Before first element
    }
    
    @Override
    public boolean hasNext() {
        return currentIndex < array.length - 1;
    }
    
    @Override
    public T next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        return array[++currentIndex];
    }
    
    @Override
    public boolean hasPrevious() {
        return currentIndex > 0;
    }
    
    @Override
    public T previous() {
        if (!hasPrevious()) {
            throw new NoSuchElementException();
        }
        return array[--currentIndex];
    }
    
    @Override
    public int nextIndex() {
        return currentIndex + 1;
    }
    
    @Override
    public int previousIndex() {
        return currentIndex - 1;
    }
    
    @Override
    public void remove() {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void reset() {
        currentIndex = -1;
    }
}
```

### 2. Thread-Safe Iterator

```java
public class ThreadSafeIterator<T> implements Iterator<T> {
    private final List<T> snapshot;
    private int currentIndex;
    
    public ThreadSafeIterator(Collection<T> collection) {
        // Create a snapshot to avoid concurrent modification
        this.snapshot = new ArrayList<>(collection);
        this.currentIndex = 0;
    }
    
    @Override
    public boolean hasNext() {
        return currentIndex < snapshot.size();
    }
    
    @Override
    public T next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        return snapshot.get(currentIndex++);
    }
    
    @Override
    public void remove() {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void reset() {
        currentIndex = 0;
    }
}
```

### 3. Composite Iterator

```java
public class CompositeIterator<T> implements Iterator<T> {
    private Stack<Iterator<T>> iterators;
    
    public CompositeIterator(Iterator<T>... iterators) {
        this.iterators = new Stack<>();
        // Push iterators in reverse order
        for (int i = iterators.length - 1; i >= 0; i--) {
            this.iterators.push(iterators[i]);
        }
    }
    
    @Override
    public boolean hasNext() {
        while (!iterators.isEmpty()) {
            Iterator<T> current = iterators.peek();
            if (current.hasNext()) {
                return true;
            }
            iterators.pop();
        }
        return false;
    }
    
    @Override
    public T next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        
        Iterator<T> current = iterators.peek();
        return current.next();
    }
    
    @Override
    public void remove() {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void reset() {
        throw new UnsupportedOperationException();
    }
}
```

## Benefits

1. **Encapsulation**: Hides the internal structure of the aggregate
2. **Multiple Traversal**: Supports different traversal algorithms
3. **Uniform Interface**: Provides consistent interface for different collections
4. **Concurrent Access**: Allows multiple iterators on the same collection
5. **Lazy Evaluation**: Can implement lazy evaluation for large collections
6. **Separation of Concerns**: Separates traversal logic from collection logic

## Drawbacks

1. **Complexity**: Can add complexity for simple collections
2. **Performance**: May have overhead compared to direct access
3. **State Management**: Iterator state can be complex to manage
4. **Concurrent Modification**: Need to handle concurrent modification issues

## Related Patterns

- **Composite**: Can be used to iterate over composite structures
- **Factory Method**: Often used to create iterators
- **Memento**: Can be used to store iterator state
- **Visitor**: Can be combined for complex traversal operations

## Best Practices

1. **Fail Fast**: Throw exceptions for concurrent modification
2. **Immutable Snapshots**: Consider creating snapshots for thread safety
3. **Reset Capability**: Provide reset functionality when possible
4. **Remove Support**: Implement remove() carefully if needed
5. **Documentation**: Clearly document iterator behavior and limitations

## Example: File System Iterator

```java
public class FileSystemIterator implements Iterator<File> {
    private Queue<File> queue;
    
    public FileSystemIterator(File root) {
        this.queue = new LinkedList<>();
        if (root != null && root.exists()) {
            queue.offer(root);
        }
    }
    
    @Override
    public boolean hasNext() {
        return !queue.isEmpty();
    }
    
    @Override
    public File next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        
        File current = queue.poll();
        
        if (current.isDirectory()) {
            File[] children = current.listFiles();
            if (children != null) {
                for (File child : children) {
                    queue.offer(child);
                }
            }
        }
        
        return current;
    }
    
    @Override
    public void remove() {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void reset() {
        throw new UnsupportedOperationException();
    }
}

// Usage
public class FileSystemTraversal {
    public static void main(String[] args) {
        File root = new File("/path/to/root");
        Iterator<File> iterator = new FileSystemIterator(root);
        
        while (iterator.hasNext()) {
            File file = iterator.next();
            System.out.println(file.getAbsolutePath());
        }
    }
}
```

## Conclusion

The Iterator Pattern is essential for providing a clean, uniform way to traverse collections without exposing their internal structure. It's particularly useful in frameworks, libraries, and any scenario where you need to provide flexible traversal capabilities while maintaining encapsulation.
