package ch.hearc.patterns.behavioral;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Test suite for Observer Pattern
 */
@DisplayName("Observer Pattern Tests")
public class ObserverTest {

    private TestSubject subject;
    private TestObserver observer1;
    private TestObserver observer2;

    @BeforeEach
    void setUp() {
        subject = new TestSubject();
        observer1 = new TestObserver("Observer1");
        observer2 = new TestObserver("Observer2");
    }

    @Test
    @DisplayName("Observer should receive notifications from subject")
    public void testObserverNotification() {
        subject.attach(observer1);

        subject.setState("Test State");

        assertEquals(1, observer1.getNotificationCount(),
                    "Observer should receive notification");
        assertEquals("Test State", observer1.getLastMessage(),
                    "Observer should receive correct message");
    }

    @Test
    @DisplayName("Multiple observers should receive notifications")
    public void testMultipleObservers() {
        subject.attach(observer1);
        subject.attach(observer2);

        subject.setState("Broadcast Message");

        assertEquals(1, observer1.getNotificationCount(),
                    "First observer should receive notification");
        assertEquals(1, observer2.getNotificationCount(),
                    "Second observer should receive notification");
        assertEquals("Broadcast Message", observer1.getLastMessage());
        assertEquals("Broadcast Message", observer2.getLastMessage());
    }

    @Test
    @DisplayName("Detached observer should not receive notifications")
    public void testObserverDetach() {
        subject.attach(observer1);
        subject.attach(observer2);

        subject.setState("First Message");

        subject.detach(observer1);

        subject.setState("Second Message");

        assertEquals(1, observer1.getNotificationCount(),
                    "Detached observer should not receive new notifications");
        assertEquals(2, observer2.getNotificationCount(),
                    "Attached observer should receive all notifications");
        assertEquals("First Message", observer1.getLastMessage());
        assertEquals("Second Message", observer2.getLastMessage());
    }

    @Test
    @DisplayName("Observer should handle subject state correctly")
    public void testObserverStateHandling() {
        subject.attach(observer1);

        subject.setState("State 1");
        subject.setState("State 2");
        subject.setState("State 3");

        assertEquals(3, observer1.getNotificationCount());
        assertEquals("State 3", observer1.getLastMessage());
    }

    @Test
    @DisplayName("Observer pattern should support different message types")
    public void testDifferentMessageTypes() {
        subject.attach(observer1);

        subject.setState("String message");
        subject.setState("Another message");

        assertEquals(2, observer1.getNotificationCount());
    }

    // Test helper classes
    private static class TestSubject implements Subject {
        private List<Observer> observers = new ArrayList<>();
        private String state;

        @Override
        public void attach(Observer observer) {
            if (!observers.contains(observer)) {
                observers.add(observer);
            }
        }

        @Override
        public void detach(Observer observer) {
            observers.remove(observer);
        }

        @Override
        public void notifyObservers() {
            for (Observer observer : observers) {
                observer.update(this);
            }
        }

        @Override
        public void notifyObservers(String message) {
            for (Observer observer : observers) {
                observer.update(message);
            }
        }

        public void setState(String state) {
            this.state = state;
            notifyObservers();
        }

        public String getState() {
            return state;
        }
    }

    private static class TestObserver implements Observer {
        private String name;
        private int notificationCount = 0;
        private String lastMessage;

        public TestObserver(String name) {
            this.name = name;
        }

        @Override
        public void update(String message) {
            notificationCount++;
            lastMessage = message;
            System.out.println(name + " received: " + message);
        }

        @Override
        public void update(Subject subject) {
            notificationCount++;
            if (subject instanceof TestSubject) {
                lastMessage = ((TestSubject) subject).getState();
                System.out.println(name + " received state update: " + lastMessage);
            }
        }

        public int getNotificationCount() {
            return notificationCount;
        }

        public String getLastMessage() {
            return lastMessage;
        }

        public String getName() {
            return name;
        }
    }
}
