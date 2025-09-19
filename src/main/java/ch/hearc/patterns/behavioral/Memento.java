package ch.hearc.patterns.behavioral;

import java.util.Stack;

/**
 * Memento Pattern - Captures and externalizes an object's internal state
 */
public class Memento {
    
    // Memento interface
    public interface MementoInterface {
        String getState();
    }
    
    // Originator interface
    public interface Originator {
        MementoInterface createMemento();
        void restoreFromMemento(MementoInterface memento);
    }
    
    // Caretaker interface
    public interface Caretaker {
        void saveMemento(MementoInterface memento);
        MementoInterface getMemento(int index);
        int getMementoCount();
        void clearMementos();
    }
    
    // Concrete Memento - TextMemento
    public static class TextMemento implements MementoInterface {
        private final String state;
        
        public TextMemento(String state) {
            this.state = state;
        }
        
        @Override
        public String getState() {
            return state;
        }
    }
    
    // Concrete Originator - TextEditor
    public static class TextEditor implements Originator {
        private String content;
        
        public TextEditor() {
            this.content = "";
        }
        
        public void write(String text) {
            content += text;
        }
        
        public void clear() {
            content = "";
        }
        
        public String getContent() {
            return content;
        }
        
        @Override
        public MementoInterface createMemento() {
            return new TextMemento(content);
        }
        
        @Override
        public void restoreFromMemento(MementoInterface memento) {
            this.content = memento.getState();
        }
    }
    
    // Concrete Caretaker - TextHistory
    public static class TextHistory implements Caretaker {
        private Stack<MementoInterface> mementos;
        
        public TextHistory() {
            this.mementos = new Stack<>();
        }
        
        @Override
        public void saveMemento(MementoInterface memento) {
            mementos.push(memento);
        }
        
        @Override
        public MementoInterface getMemento(int index) {
            if (index >= 0 && index < mementos.size()) {
                return mementos.get(mementos.size() - 1 - index);
            }
            return null;
        }
        
        @Override
        public int getMementoCount() {
            return mementos.size();
        }
        
        @Override
        public void clearMementos() {
            mementos.clear();
        }
        
        public MementoInterface undo() {
            if (!mementos.isEmpty()) {
                return mementos.pop();
            }
            return null;
        }
    }
    
    // Main demonstration class
    static class MementoDemo {
        
        public static void main(String[] args) {
            System.out.println("[MEMENTO] PATTERN DEMONSTRATION");
            System.out.println("===============================");
            
            // Create text editor and history
            TextEditor editor = new TextEditor();
            TextHistory history = new TextHistory();
            
            // Write some text and save states
            System.out.println("Writing text and saving states:");
            System.out.println("-------------------------------");
            
            editor.write("Hello");
            System.out.println("Content: " + editor.getContent());
            history.saveMemento(editor.createMemento());
            
            editor.write(" World");
            System.out.println("Content: " + editor.getContent());
            history.saveMemento(editor.createMemento());
            
            editor.write("!");
            System.out.println("Content: " + editor.getContent());
            history.saveMemento(editor.createMemento());
            
            System.out.println();
            System.out.println("Undoing changes:");
            System.out.println("----------------");
            
            // Undo changes
            MementoInterface memento = history.undo();
            if (memento != null) {
                editor.restoreFromMemento(memento);
                System.out.println("After undo: " + editor.getContent());
            }
            
            memento = history.undo();
            if (memento != null) {
                editor.restoreFromMemento(memento);
                System.out.println("After undo: " + editor.getContent());
            }
            
            memento = history.undo();
            if (memento != null) {
                editor.restoreFromMemento(memento);
                System.out.println("After undo: " + editor.getContent());
            }
            
            System.out.println();
            System.out.println("[MEMENTO] PATTERN BENEFITS:");
            System.out.println("1. Captures object state without violating encapsulation");
            System.out.println("2. Provides undo/redo functionality");
            System.out.println("3. Maintains object integrity");
            System.out.println("4. Supports state history management");
        }
    }
}
