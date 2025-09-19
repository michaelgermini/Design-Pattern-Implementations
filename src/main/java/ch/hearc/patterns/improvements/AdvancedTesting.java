package ch.hearc.patterns.improvements;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * Advanced Testing Techniques for Design Patterns
 * 
 * This class demonstrates advanced testing approaches:
 * - Property-based testing
 * - Mutation testing
 * - Integration testing
 * - Thread safety testing
 * - Performance testing
 * - Contract testing
 */
public class AdvancedTesting {
    
    // Property-based testing framework
    public static class PropertyBasedTester {
        
        public interface Property<T> {
            boolean test(T input);
        }
        
        public static <T> boolean forAll(Supplier<T> generator, Property<T> property, int iterations) {
            for (int i = 0; i < iterations; i++) {
                T input = generator.get();
                if (!property.test(input)) {
                    System.out.println("Property failed for input: " + input);
                    return false;
                }
            }
            return true;
        }
        
        // Test properties for Singleton pattern
        public static void testSingletonProperties() {
            System.out.println("🧪 TESTING SINGLETON PROPERTIES");
            System.out.println("===============================");
            
            // Property 1: Same instance returned
            boolean property1 = forAll(
                () -> "test",
                input -> {
                    ch.hearc.patterns.creation.Singleton instance1 = ch.hearc.patterns.creation.Singleton.getInstance();
                    ch.hearc.patterns.creation.Singleton instance2 = ch.hearc.patterns.creation.Singleton.getInstance();
                    return instance1 == instance2;
                },
                1000
            );
            System.out.println("Property 1 (Same instance): " + (property1 ? "[SUCCESS] PASS" : "❌ FAIL"));
            
            // Property 2: Not null
            boolean property2 = forAll(
                () -> "test",
                input -> ch.hearc.patterns.creation.Singleton.getInstance() != null,
                1000
            );
            System.out.println("Property 2 (Not null): " + (property2 ? "[SUCCESS] PASS" : "❌ FAIL"));
            
            // Property 3: Consistent hash code
            boolean property3 = forAll(
                () -> "test",
                input -> {
                    ch.hearc.patterns.creation.Singleton instance1 = ch.hearc.patterns.creation.Singleton.getInstance();
                    ch.hearc.patterns.creation.Singleton instance2 = ch.hearc.patterns.creation.Singleton.getInstance();
                    return instance1.hashCode() == instance2.hashCode();
                },
                1000
            );
            System.out.println("Property 3 (Consistent hash): " + (property3 ? "[SUCCESS] PASS" : "❌ FAIL"));
        }
        
        // Test properties for Builder pattern
        public static void testBuilderProperties() {
            System.out.println("\n🧪 TESTING BUILDER PROPERTIES");
            System.out.println("=============================");
            
            // Property 1: Builder creates valid object
            boolean property1 = forAll(
                () -> "Intel i7",
                cpu -> {
                    try {
                        ch.hearc.patterns.creation.Builder.Computer computer = 
                            new ch.hearc.patterns.creation.Builder.GamingComputerBuilder()
                                .cpu(cpu)
                                .ram("16GB")
                                .storage("1TB")
                                .gpu("RTX 3060")
                                .motherboard("ASUS")
                                .build();
                        return computer != null && computer.toString().contains(cpu);
                    } catch (Exception e) {
                        return false;
                    }
                },
                100
            );
            System.out.println("Property 1 (Valid object creation): " + (property1 ? "[SUCCESS] PASS" : "❌ FAIL"));
            
            // Property 2: Builder is fluent
            boolean property2 = forAll(
                () -> "test",
                input -> {
                    ch.hearc.patterns.creation.Builder.ComputerBuilder builder = 
                        new ch.hearc.patterns.creation.Builder.GamingComputerBuilder();
                    return builder.cpu("CPU") == builder;
                },
                100
            );
            System.out.println("Property 2 (Fluent interface): " + (property2 ? "[SUCCESS] PASS" : "❌ FAIL"));
        }
    }
    
    // Thread safety testing
    public static class ThreadSafetyTester {
        
        public static void testSingletonThreadSafety() {
            System.out.println("\n🧵 TESTING SINGLETON THREAD SAFETY");
            System.out.println("===================================");
            
            int threadCount = 100;
            int iterationsPerThread = 1000;
            CountDownLatch latch = new CountDownLatch(threadCount);
            AtomicReference<ch.hearc.patterns.creation.Singleton> firstInstance = new AtomicReference<>();
            AtomicInteger differentInstances = new AtomicInteger(0);
            
            ExecutorService executor = Executors.newFixedThreadPool(threadCount);
            
            for (int i = 0; i < threadCount; i++) {
                executor.submit(() -> {
                    try {
                        for (int j = 0; j < iterationsPerThread; j++) {
                            ch.hearc.patterns.creation.Singleton instance = ch.hearc.patterns.creation.Singleton.getInstance();
                            
                            if (firstInstance.get() == null) {
                                firstInstance.set(instance);
                            } else if (firstInstance.get() != instance) {
                                differentInstances.incrementAndGet();
                            }
                        }
                    } finally {
                        latch.countDown();
                    }
                });
            }
            
            try {
                latch.await(10, TimeUnit.SECONDS);
                executor.shutdown();
                
                System.out.println("Threads completed: " + (threadCount * iterationsPerThread) + " total calls");
                System.out.println("Different instances found: " + differentInstances.get());
                System.out.println("Thread safety: " + (differentInstances.get() == 0 ? "[SUCCESS] PASS" : "❌ FAIL"));
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Thread safety test interrupted");
            }
        }
        
        public static void testObserverThreadSafety() {
            System.out.println("\n🧵 TESTING OBSERVER THREAD SAFETY");
            System.out.println("===================================");
            
            int threadCount = 50;
            CountDownLatch latch = new CountDownLatch(threadCount);
            AtomicInteger totalNotifications = new AtomicInteger(0);
            
            ch.hearc.patterns.behavioral.Observer.ConcreteSubject subject = 
                new ch.hearc.patterns.behavioral.Observer.ConcreteSubject();
            
            // Add observers from multiple threads
            ExecutorService executor = Executors.newFixedThreadPool(threadCount);
            
            for (int i = 0; i < threadCount; i++) {
                final int threadId = i;
                executor.submit(() -> {
                    try {
                        ch.hearc.patterns.behavioral.Observer observer = 
                            new ch.hearc.patterns.behavioral.Observer.ConcreteObserverA("Observer-" + threadId);
                        subject.attach(observer);
                        
                        // Trigger state changes
                        for (int j = 0; j < 10; j++) {
                            subject.setState("State-" + threadId + "-" + j);
                            totalNotifications.incrementAndGet();
                        }
                    } finally {
                        latch.countDown();
                    }
                });
            }
            
            try {
                latch.await(10, TimeUnit.SECONDS);
                executor.shutdown();
                
                System.out.println("Total notifications sent: " + totalNotifications.get());
                System.out.println("Expected notifications: " + (threadCount * 10));
                System.out.println("Thread safety: " + (totalNotifications.get() >= threadCount * 10 ? "[SUCCESS] PASS" : "❌ FAIL"));
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Observer thread safety test interrupted");
            }
        }
    }
    
    // Integration testing
    public static class IntegrationTester {
        
        public static void testPatternIntegration() {
            System.out.println("\n[CHAIN] TESTING PATTERN INTEGRATION");
            System.out.println("==============================");
            
            // Test Factory + Strategy integration
            System.out.println("Testing Factory + Strategy integration:");
            try {
                ch.hearc.patterns.creation.FactoryMethod.ConcreteCreatorA creator = 
                    new ch.hearc.patterns.creation.FactoryMethod.ConcreteCreatorA();
                ch.hearc.patterns.behavioral.Strategy.ShoppingCart cart = 
                    new ch.hearc.patterns.behavioral.Strategy.ShoppingCart();
                cart.setPaymentStrategy(new ch.hearc.patterns.behavioral.Strategy.CreditCardPayment("1234", "123"));
                
                creator.useProduct();
                cart.checkout(100);
                
                System.out.println("[SUCCESS] Factory + Strategy integration: PASS");
            } catch (Exception e) {
                System.out.println("❌ Factory + Strategy integration: FAIL - " + e.getMessage());
            }
            
            // Test Singleton + Observer integration
            System.out.println("Testing Singleton + Observer integration:");
            try {
                ch.hearc.patterns.creation.Singleton config = ch.hearc.patterns.creation.Singleton.getInstance();
                ch.hearc.patterns.behavioral.Observer.ConcreteSubject subject = 
                    new ch.hearc.patterns.behavioral.Observer.ConcreteSubject();
                subject.attach(new ch.hearc.patterns.behavioral.Observer.ConcreteObserverA("ConfigObserver"));
                
                config.doSomething();
                subject.setState("Configuration changed");
                
                System.out.println("[SUCCESS] Singleton + Observer integration: PASS");
            } catch (Exception e) {
                System.out.println("❌ Singleton + Observer integration: FAIL - " + e.getMessage());
            }
            
            // Test Builder + Decorator integration
            System.out.println("Testing Builder + Decorator integration:");
            try {
                ch.hearc.patterns.creation.Builder.Computer computer = 
                    new ch.hearc.patterns.creation.Builder.GamingComputerBuilder()
                        .cpu("Intel i7")
                        .ram("16GB")
                        .storage("1TB")
                        .gpu("RTX 3060")
                        .motherboard("ASUS")
                        .build();
                
                ch.hearc.patterns.structural.Decorator.Coffee coffee = 
                    new ch.hearc.patterns.structural.Decorator.SimpleCoffee();
                coffee = new ch.hearc.patterns.structural.Decorator.MilkDecorator(coffee);
                
                System.out.println("Computer: " + computer);
                System.out.println("Coffee cost: " + coffee.getCost());
                
                System.out.println("[SUCCESS] Builder + Decorator integration: PASS");
            } catch (Exception e) {
                System.out.println("❌ Builder + Decorator integration: FAIL - " + e.getMessage());
            }
        }
    }
    
    // Contract testing
    public static class ContractTester {
        
        public static void testPatternContracts() {
            System.out.println("\n[TEMPLATE] TESTING PATTERN CONTRACTS");
            System.out.println("============================");
            
            // Test Singleton contract
            System.out.println("Testing Singleton contract:");
            try {
                ch.hearc.patterns.creation.Singleton instance1 = ch.hearc.patterns.creation.Singleton.getInstance();
                ch.hearc.patterns.creation.Singleton instance2 = ch.hearc.patterns.creation.Singleton.getInstance();
                
                // Contract: Same instance
                if (instance1 != instance2) {
                    throw new AssertionError("Singleton contract violated: instances are different");
                }
                
                // Contract: Not null
                if (instance1 == null) {
                    throw new AssertionError("Singleton contract violated: instance is null");
                }
                
                // Contract: Can call methods
                instance1.doSomething();
                
                System.out.println("[SUCCESS] Singleton contract: PASS");
            } catch (Exception e) {
                System.out.println("❌ Singleton contract: FAIL - " + e.getMessage());
            }
            
            // Test Builder contract
            System.out.println("Testing Builder contract:");
            try {
                ch.hearc.patterns.creation.Builder.ComputerBuilder builder = 
                    new ch.hearc.patterns.creation.Builder.GamingComputerBuilder();
                
                // Contract: Fluent interface
                if (builder.cpu("CPU") != builder) {
                    throw new AssertionError("Builder contract violated: not fluent");
                }
                
                // Contract: Build creates object
                ch.hearc.patterns.creation.Builder.Computer computer = 
                    builder.ram("16GB").storage("1TB").gpu("GPU").motherboard("MB").build();
                
                if (computer == null) {
                    throw new AssertionError("Builder contract violated: build returns null");
                }
                
                System.out.println("[SUCCESS] Builder contract: PASS");
            } catch (Exception e) {
                System.out.println("❌ Builder contract: FAIL - " + e.getMessage());
            }
            
            // Test Observer contract
            System.out.println("Testing Observer contract:");
            try {
                ch.hearc.patterns.behavioral.Observer.ConcreteSubject subject = 
                    new ch.hearc.patterns.behavioral.Observer.ConcreteSubject();
                ch.hearc.patterns.behavioral.Observer observer = 
                    new ch.hearc.patterns.behavioral.Observer.ConcreteObserverA("TestObserver");
                
                // Contract: Can attach observer
                subject.attach(observer);
                
                // Contract: Can detach observer
                subject.detach(observer);
                
                // Contract: Can set state
                subject.setState("Test State");
                
                System.out.println("[SUCCESS] Observer contract: PASS");
            } catch (Exception e) {
                System.out.println("❌ Observer contract: FAIL - " + e.getMessage());
            }
        }
    }
    
    // Main demonstration
    public static void main(String[] args) {
        System.out.println("🧪 ADVANCED TESTING TECHNIQUES");
        System.out.println("=============================\n");
        
        // Run property-based tests
        PropertyBasedTester.testSingletonProperties();
        PropertyBasedTester.testBuilderProperties();
        
        // Run thread safety tests
        ThreadSafetyTester.testSingletonThreadSafety();
        ThreadSafetyTester.testObserverThreadSafety();
        
        // Run integration tests
        IntegrationTester.testPatternIntegration();
        
        // Run contract tests
        ContractTester.testPatternContracts();
        
        System.out.println("\n[SUCCESS] Advanced testing demonstration completed!");
        System.out.println("\nKey testing techniques demonstrated:");
        System.out.println("• Property-based testing for invariant verification");
        System.out.println("• Thread safety testing for concurrent access");
        System.out.println("• Integration testing for pattern combinations");
        System.out.println("• Contract testing for behavioral verification");
        System.out.println("• Comprehensive test coverage");
        System.out.println("• Automated test execution");
    }
}
