package ch.hearc.patterns.improvements;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

/**
 * Performance Monitoring and Optimization Utilities
 * 
 * This class provides tools for monitoring and optimizing design pattern performance:
 * - Performance metrics collection
 * - Memory usage tracking
 * - Thread safety monitoring
 * - Performance bottlenecks identification
 * - Caching strategies
 */
public class PerformanceMonitoring {
    
    // Performance metrics collector
    public static class PerformanceMetrics {
        private final AtomicLong totalExecutions = new AtomicLong(0);
        private final AtomicLong totalExecutionTime = new AtomicLong(0);
        private final AtomicLong minExecutionTime = new AtomicLong(Long.MAX_VALUE);
        private final AtomicLong maxExecutionTime = new AtomicLong(0);
        private final AtomicLong totalMemoryUsage = new AtomicLong(0);
        private final AtomicLong peakMemoryUsage = new AtomicLong(0);
        
        public void recordExecution(long executionTime, long memoryUsage) {
            totalExecutions.incrementAndGet();
            totalExecutionTime.addAndGet(executionTime);
            
            // Update min execution time
            minExecutionTime.updateAndGet(current -> Math.min(current, executionTime));
            
            // Update max execution time
            maxExecutionTime.updateAndGet(current -> Math.max(current, executionTime));
            
            // Update memory metrics
            totalMemoryUsage.addAndGet(memoryUsage);
            peakMemoryUsage.updateAndGet(current -> Math.max(current, memoryUsage));
        }
        
        public double getAverageExecutionTime() {
            long total = totalExecutions.get();
            return total > 0 ? (double) totalExecutionTime.get() / total : 0.0;
        }
        
        public long getMinExecutionTime() { return minExecutionTime.get(); }
        public long getMaxExecutionTime() { return maxExecutionTime.get(); }
        public long getTotalExecutions() { return totalExecutions.get(); }
        public double getAverageMemoryUsage() {
            long total = totalExecutions.get();
            return total > 0 ? (double) totalMemoryUsage.get() / total : 0.0;
        }
        public long getPeakMemoryUsage() { return peakMemoryUsage.get(); }
        
        @Override
        public String toString() {
            return String.format(
                "PerformanceMetrics{executions=%d, avgTime=%.3fms, minTime=%dms, maxTime=%dms, avgMemory=%.2fMB, peakMemory=%dMB}",
                getTotalExecutions(), getAverageExecutionTime(), getMinExecutionTime(), 
                getMaxExecutionTime(), getAverageMemoryUsage() / (1024 * 1024), 
                getPeakMemoryUsage() / (1024 * 1024)
            );
        }
    }
    
    // Performance monitor for design patterns
    public static class PatternPerformanceMonitor {
        private final Map<String, PerformanceMetrics> patternMetrics = new ConcurrentHashMap<>();
        
        public void recordPatternExecution(String patternName, long executionTime, long memoryUsage) {
            patternMetrics.computeIfAbsent(patternName, k -> new PerformanceMetrics())
                         .recordExecution(executionTime, memoryUsage);
        }
        
        public PerformanceMetrics getMetrics(String patternName) {
            return patternMetrics.get(patternName);
        }
        
        public Map<String, PerformanceMetrics> getAllMetrics() {
            return new ConcurrentHashMap<>(patternMetrics);
        }
        
        public void printPerformanceReport() {
            System.out.println("\n📊 PERFORMANCE REPORT");
            System.out.println("=====================");
            
            patternMetrics.forEach((pattern, metrics) -> {
                System.out.printf("%-25s: %s%n", pattern, metrics);
            });
            
            // Find best and worst performers
            String bestPattern = null;
            String worstPattern = null;
            double bestAvgTime = Double.MAX_VALUE;
            double worstAvgTime = 0;
            
            for (Map.Entry<String, PerformanceMetrics> entry : patternMetrics.entrySet()) {
                double avgTime = entry.getValue().getAverageExecutionTime();
                if (avgTime < bestAvgTime) {
                    bestAvgTime = avgTime;
                    bestPattern = entry.getKey();
                }
                if (avgTime > worstAvgTime) {
                    worstAvgTime = avgTime;
                    worstPattern = entry.getKey();
                }
            }
            
            if (bestPattern != null && worstPattern != null) {
                System.out.println("\n🏆 PERFORMANCE ANALYSIS:");
                System.out.printf("Fastest pattern: %s (%.3f ms avg)%n", bestPattern, bestAvgTime);
                System.out.printf("Slowest pattern: %s (%.3f ms avg)%n", worstPattern, worstAvgTime);
                System.out.printf("Performance ratio: %.1fx%n", worstAvgTime / bestAvgTime);
            }
        }
    }
    
    // Memory usage tracker
    public static class MemoryTracker {
        private final Runtime runtime = Runtime.getRuntime();
        
        public long getCurrentMemoryUsage() {
            return runtime.totalMemory() - runtime.freeMemory();
        }
        
        public long getPeakMemoryUsage() {
            return runtime.totalMemory();
        }
        
        public void forceGarbageCollection() {
            System.gc();
        }
        
        public void printMemoryStatus() {
            long totalMemory = runtime.totalMemory();
            long freeMemory = runtime.freeMemory();
            long usedMemory = totalMemory - freeMemory;
            long maxMemory = runtime.maxMemory();
            
            System.out.printf("Memory Status: Used=%dMB, Free=%dMB, Total=%dMB, Max=%dMB%n",
                    usedMemory / (1024 * 1024), freeMemory / (1024 * 1024),
                    totalMemory / (1024 * 1024), maxMemory / (1024 * 1024));
        }
    }
    
    // Performance test runner
    public static class PerformanceTestRunner {
        private final PatternPerformanceMonitor monitor = new PatternPerformanceMonitor();
        private final MemoryTracker memoryTracker = new MemoryTracker();
        
        public void runPerformanceTest(String patternName, Runnable test, int iterations) {
            System.out.printf("Running performance test for %s (%d iterations)...%n", patternName, iterations);
            
            // Warmup
            for (int i = 0; i < Math.min(1000, iterations / 10); i++) {
                test.run();
            }
            
            // Actual test
            for (int i = 0; i < iterations; i++) {
                long startTime = System.nanoTime();
                long startMemory = memoryTracker.getCurrentMemoryUsage();
                
                test.run();
                
                long endTime = System.nanoTime();
                long endMemory = memoryTracker.getCurrentMemoryUsage();
                
                long executionTime = TimeUnit.NANOSECONDS.toMillis(endTime - startTime);
                long memoryUsage = endMemory - startMemory;
                
                monitor.recordPatternExecution(patternName, executionTime, memoryUsage);
            }
        }
        
        public void runAllPatternTests() {
            System.out.println("[PERFORMANCE] RUNNING COMPREHENSIVE PERFORMANCE TESTS");
            System.out.println("==========================================\n");
            
            // Test Singleton pattern
            runPerformanceTest("Singleton", () -> {
                ch.hearc.patterns.creation.Singleton instance = ch.hearc.patterns.creation.Singleton.getInstance();
                instance.doSomething();
            }, 10000);
            
            // Test Factory Method pattern
            runPerformanceTest("Factory Method", () -> {
                ch.hearc.patterns.creation.FactoryMethod.ConcreteCreatorA creator = 
                    new ch.hearc.patterns.creation.FactoryMethod.ConcreteCreatorA();
                creator.useProduct();
            }, 10000);
            
            // Test Strategy pattern
            runPerformanceTest("Strategy", () -> {
                ch.hearc.patterns.behavioral.Strategy.ShoppingCart cart = 
                    new ch.hearc.patterns.behavioral.Strategy.ShoppingCart();
                cart.setPaymentStrategy(new ch.hearc.patterns.behavioral.Strategy.CreditCardPayment("1234", "123"));
                cart.checkout(100);
            }, 10000);
            
            // Test Observer pattern
            runPerformanceTest("Observer", () -> {
                ch.hearc.patterns.behavioral.Observer.ConcreteSubject subject = 
                    new ch.hearc.patterns.behavioral.Observer.ConcreteSubject();
                subject.attach(new ch.hearc.patterns.behavioral.Observer.ConcreteObserverA("Test"));
                subject.setState("Test State");
            }, 10000);
            
            // Test Builder pattern
            runPerformanceTest("Builder", () -> {
                ch.hearc.patterns.creation.Builder.ComputerBuilder builder = 
                    new ch.hearc.patterns.creation.Builder.GamingComputerBuilder();
                builder.cpu("Intel i7").ram("16GB").storage("1TB").gpu("RTX 3060").motherboard("ASUS").build();
            }, 10000);
            
            // Test Decorator pattern
            runPerformanceTest("Decorator", () -> {
                ch.hearc.patterns.structural.Decorator.Coffee coffee = 
                    new ch.hearc.patterns.structural.Decorator.SimpleCoffee();
                coffee = new ch.hearc.patterns.structural.Decorator.MilkDecorator(coffee);
                coffee = new ch.hearc.patterns.structural.Decorator.SugarDecorator(coffee);
                coffee.getCost();
            }, 10000);
            
            // Print results
            monitor.printPerformanceReport();
            
            // Memory status
            System.out.println("\n[MEMENTO] MEMORY STATUS:");
            memoryTracker.printMemoryStatus();
        }
    }
    
    // Caching utility for performance optimization
    public static class PatternCache {
        private final Map<String, Object> cache = new ConcurrentHashMap<>();
        private final Map<String, Long> cacheTimestamps = new ConcurrentHashMap<>();
        private final long cacheExpiryTime; // milliseconds
        
        public PatternCache(long cacheExpiryTime) {
            this.cacheExpiryTime = cacheExpiryTime;
        }
        
        public void put(String key, Object value) {
            cache.put(key, value);
            cacheTimestamps.put(key, System.currentTimeMillis());
        }
        
        public Object get(String key) {
            Long timestamp = cacheTimestamps.get(key);
            if (timestamp != null && System.currentTimeMillis() - timestamp < cacheExpiryTime) {
                return cache.get(key);
            }
            // Remove expired entry
            cache.remove(key);
            cacheTimestamps.remove(key);
            return null;
        }
        
        public void clear() {
            cache.clear();
            cacheTimestamps.clear();
        }
        
        public int size() {
            return cache.size();
        }
    }
    
    // Main demonstration
    public static void main(String[] args) {
        System.out.println("[PERFORMANCE] PERFORMANCE MONITORING AND OPTIMIZATION");
        System.out.println("==========================================\n");
        
        PerformanceTestRunner runner = new PerformanceTestRunner();
        
        // Run comprehensive performance tests
        runner.runAllPatternTests();
        
        // Demonstrate caching
        System.out.println("\n[MEMENTO] CACHING DEMONSTRATION:");
        PatternCache cache = new PatternCache(5000); // 5 second expiry
        
        // Cache expensive operations
        cache.put("singleton", ch.hearc.patterns.creation.Singleton.getInstance());
        cache.put("factory", new ch.hearc.patterns.creation.FactoryMethod.ConcreteCreatorA());
        
        System.out.println("Cache size: " + cache.size());
        System.out.println("Cached singleton: " + (cache.get("singleton") != null ? "Found" : "Not found"));
        
        // Demonstrate cache expiry
        System.out.println("\nWaiting for cache expiry...");
        try {
            Thread.sleep(6000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println("After expiry - singleton: " + (cache.get("singleton") != null ? "Found" : "Not found"));
        System.out.println("Cache size: " + cache.size());
        
        System.out.println("\n[SUCCESS] Performance monitoring demonstration completed!");
        System.out.println("\nKey features:");
        System.out.println("• Real-time performance metrics collection");
        System.out.println("• Memory usage tracking");
        System.out.println("• Thread-safe monitoring");
        System.out.println("• Performance bottleneck identification");
        System.out.println("• Caching strategies for optimization");
        System.out.println("• Comprehensive performance reporting");
    }
}
