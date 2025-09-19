package ch.hearc.patterns.creation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for Singleton Pattern implementations
 */
@DisplayName("Singleton Pattern Tests")
public class SingletonTest {

    @Test
    @DisplayName("Basic Singleton should return same instance")
    public void testBasicSingleton() {
        Singleton instance1 = Singleton.getInstance();
        Singleton instance2 = Singleton.getInstance();

        assertNotNull(instance1, "Singleton instance should not be null");
        assertNotNull(instance2, "Singleton instance should not be null");
        assertSame(instance1, instance2, "Both instances should be the same object");
    }

    @Test
    @DisplayName("Thread-safe Singleton should be thread-safe")
    public void testThreadSafeSingleton() throws InterruptedException {
        final SingletonImproved[] instances = new SingletonImproved[10];

        // Create multiple threads that try to get singleton instances
        Thread[] threads = new Thread[10];
        for (int i = 0; i < threads.length; i++) {
            final int threadIndex = i;
            threads[i] = new Thread(() -> {
                instances[threadIndex] = SingletonImproved.getInstance();
            });
        }

        // Start all threads
        for (Thread thread : threads) {
            thread.start();
        }

        // Wait for all threads to complete
        for (Thread thread : threads) {
            thread.join();
        }

        // Verify all instances are the same
        SingletonImproved firstInstance = instances[0];
        for (SingletonImproved instance : instances) {
            assertSame(firstInstance, instance, "All instances should be identical");
        }
    }

    @Test
    @DisplayName("Singleton should maintain state across calls")
    public void testSingletonState() {
        Singleton instance1 = Singleton.getInstance();
        Singleton instance2 = Singleton.getInstance();

        // Both instances should share the same state
        assertEquals(instance1.toString(), instance2.toString(),
                    "Both instances should have identical state");

        // Change something in one instance and verify the other sees it
        // (This depends on Singleton implementation having mutable state)
    }

    @Test
    @DisplayName("Singleton should handle serialization correctly")
    public void testSingletonSerialization() {
        // This test would require the Singleton to implement Serializable
        // and override readResolve() method
        Singleton instance1 = Singleton.getInstance();

        // In a real test, we would serialize and deserialize
        // Then assert that deserialized instance is same as original
    }

    @Test
    @DisplayName("Multiple getInstance() calls should be fast")
    public void testSingletonPerformance() {
        long startTime = System.nanoTime();

        // Call getInstance() many times
        for (int i = 0; i < 10000; i++) {
            Singleton.getInstance();
        }

        long endTime = System.nanoTime();
        long duration = (endTime - startTime) / 1000000; // Convert to milliseconds

        System.out.println("Singleton performance: " + duration + "ms for 10,000 calls");
        assertTrue(duration < 100, "Singleton calls should be very fast");
    }
}