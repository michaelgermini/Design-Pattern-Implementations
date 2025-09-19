package ch.hearc.patterns.benchmarks;

import java.util.concurrent.TimeUnit;

/**
 * Performance Benchmarking Utility for Design Patterns
 * 
 * This class provides utilities to measure and compare the performance
 * of different design pattern implementations.
 */
public class PatternBenchmark {
    
    private static final int WARMUP_ITERATIONS = 1000;
    private static final int BENCHMARK_ITERATIONS = 10000;
    
    /**
     * Benchmark result container
     */
    public static class BenchmarkResult {
        private final String patternName;
        private final long totalTime;
        private final int iterations;
        private final double averageTime;
        
        public BenchmarkResult(String patternName, long totalTime, int iterations) {
            this.patternName = patternName;
            this.totalTime = totalTime;
            this.iterations = iterations;
            this.averageTime = (double) totalTime / iterations;
        }
        
        public String getPatternName() { return patternName; }
        public long getTotalTime() { return totalTime; }
        public int getIterations() { return iterations; }
        public double getAverageTime() { return averageTime; }
        
        @Override
        public String toString() {
            return String.format("%-25s | %8d iterations | %8d ms total | %8.3f μs avg",
                    patternName, iterations, totalTime, averageTime * 1000);
        }
    }
    
    /**
     * Benchmark a pattern implementation
     */
    public static BenchmarkResult benchmark(String patternName, Runnable operation) {
        // Warmup
        for (int i = 0; i < WARMUP_ITERATIONS; i++) {
            operation.run();
        }
        
        // Actual benchmark
        long startTime = System.nanoTime();
        for (int i = 0; i < BENCHMARK_ITERATIONS; i++) {
            operation.run();
        }
        long endTime = System.nanoTime();
        
        long totalTime = TimeUnit.NANOSECONDS.toMillis(endTime - startTime);
        return new BenchmarkResult(patternName, totalTime, BENCHMARK_ITERATIONS);
    }
    
    /**
     * Run comprehensive pattern benchmarks
     */
    public static void runAllBenchmarks() {
        System.out.println("[PERFORMANCE] DESIGN PATTERN PERFORMANCE BENCHMARKS");
        System.out.println("========================================\n");
        
        System.out.println("Benchmarking pattern implementations...");
        System.out.println("Warmup iterations: " + WARMUP_ITERATIONS);
        System.out.println("Benchmark iterations: " + BENCHMARK_ITERATIONS);
        System.out.println();
        
        // Singleton benchmark
        BenchmarkResult singletonResult = benchmark("Singleton", () -> {
            ch.hearc.patterns.creation.Singleton instance = ch.hearc.patterns.creation.Singleton.getInstance();
            instance.doSomething();
        });
        
        // Factory Method benchmark
        BenchmarkResult factoryResult = benchmark("Factory Method", () -> {
            ch.hearc.patterns.creation.FactoryMethod.ConcreteCreatorA creator = 
                new ch.hearc.patterns.creation.FactoryMethod.ConcreteCreatorA();
            creator.useProduct();
        });
        
        // Strategy benchmark
        BenchmarkResult strategyResult = benchmark("Strategy", () -> {
            ch.hearc.patterns.behavioral.Strategy.ShoppingCart cart = 
                new ch.hearc.patterns.behavioral.Strategy.ShoppingCart();
            cart.setPaymentStrategy(new ch.hearc.patterns.behavioral.Strategy.CreditCardPayment("1234", "123"));
            cart.checkout(100);
        });
        
        // Observer benchmark
        BenchmarkResult observerResult = benchmark("Observer", () -> {
            ch.hearc.patterns.behavioral.Observer.ConcreteSubject subject = 
                new ch.hearc.patterns.behavioral.Observer.ConcreteSubject();
            subject.attach(new ch.hearc.patterns.behavioral.Observer.ConcreteObserverA("Observer1"));
            subject.setState("Test State");
        });
        
        // Adapter benchmark
        BenchmarkResult adapterResult = benchmark("Adapter", () -> {
            ch.hearc.patterns.structural.Adapter.Adaptee adaptee = 
                new ch.hearc.patterns.structural.Adapter.ConcreteAdaptee();
            ch.hearc.patterns.structural.Adapter.Target adapter = 
                new ch.hearc.patterns.structural.Adapter.Adapter(adaptee);
            adapter.request();
        });
        
        // Decorator benchmark
        BenchmarkResult decoratorResult = benchmark("Decorator", () -> {
            ch.hearc.patterns.structural.Decorator.Coffee coffee = 
                new ch.hearc.patterns.structural.Decorator.SimpleCoffee();
            coffee = new ch.hearc.patterns.structural.Decorator.MilkDecorator(coffee);
            coffee = new ch.hearc.patterns.structural.Decorator.SugarDecorator(coffee);
            coffee.getCost();
        });
        
        // Print results
        System.out.println("PATTERN NAME              | ITERATIONS | TOTAL (ms) | AVG (μs)");
        System.out.println("--------------------------|------------|------------|----------");
        System.out.println(singletonResult);
        System.out.println(factoryResult);
        System.out.println(strategyResult);
        System.out.println(observerResult);
        System.out.println(adapterResult);
        System.out.println(decoratorResult);
        
        System.out.println("\n📊 PERFORMANCE ANALYSIS");
        System.out.println("=======================");
        
        // Find fastest and slowest
        BenchmarkResult[] results = {singletonResult, factoryResult, strategyResult, 
                                   observerResult, adapterResult, decoratorResult};
        
        BenchmarkResult fastest = results[0];
        BenchmarkResult slowest = results[0];
        
        for (BenchmarkResult result : results) {
            if (result.getAverageTime() < fastest.getAverageTime()) {
                fastest = result;
            }
            if (result.getAverageTime() > slowest.getAverageTime()) {
                slowest = result;
            }
        }
        
        System.out.println("Fastest pattern: " + fastest.getPatternName() + 
                          " (" + String.format("%.3f", fastest.getAverageTime() * 1000) + " μs)");
        System.out.println("Slowest pattern: " + slowest.getPatternName() + 
                          " (" + String.format("%.3f", slowest.getAverageTime() * 1000) + " μs)");
        
        double speedup = slowest.getAverageTime() / fastest.getAverageTime();
        System.out.println("Speedup factor: " + String.format("%.1fx", speedup));
        
        System.out.println("\n💡 PERFORMANCE INSIGHTS");
        System.out.println("=======================");
        System.out.println("• Singleton is typically fastest due to simple object access");
        System.out.println("• Decorator can be slower due to multiple object wrappings");
        System.out.println("• Observer performance depends on number of observers");
        System.out.println("• Factory patterns add minimal overhead");
        System.out.println("• Strategy pattern overhead is usually negligible");
        
        System.out.println("\n[SUCCESS] Benchmarking completed!");
    }
    
    /**
     * Main method to run benchmarks
     */
    public static void main(String[] args) {
        runAllBenchmarks();
    }
}
