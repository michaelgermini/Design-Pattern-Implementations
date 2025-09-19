package ch.hearc.patterns.behavioral;

import java.util.List;
import java.util.ArrayList;

/**
 * Template Method Pattern
 * 
 * Define the skeleton of an algorithm in a method, deferring some steps
 * to subclasses, allowing subclasses to redefine certain steps without
 * changing the algorithm's structure.
 * 
 * Use cases:
 * - Data processing pipelines
 * - Build systems
 * - Test frameworks
 * - Algorithm frameworks
 * - Report generation
 */
public class TemplateMethod {
    
    // Abstract class with template method
    static abstract class DataMiner {
        // Template method - defines the algorithm structure
        public final void mine(String path) {
            System.out.println("🔍 Starting data mining process...");
            
            String data = extractData(path);
            String parsedData = parseData(data);
            String analysis = analyzeData(parsedData);
            sendReport(analysis);
            
            System.out.println("[SUCCESS] Data mining process completed!");
        }
        
        // Abstract methods to be implemented by subclasses
        protected abstract String extractData(String path);
        protected abstract String parseData(String data);
        protected abstract String analyzeData(String data);
        
        // Concrete method with default implementation
        protected void sendReport(String analysis) {
            System.out.println("📧 Sending report: " + analysis);
        }
        
        // Hook method - can be overridden by subclasses
        protected boolean shouldSendReport() {
            return true;
        }
    }
    
    // Concrete implementations
    static class PDFDataMiner extends DataMiner {
        @Override
        protected String extractData(String path) {
            System.out.println("📄 Extracting data from PDF: " + path);
            return "PDF data content";
        }
        
        @Override
        protected String parseData(String data) {
            System.out.println("[SINGLETON] Parsing PDF data");
            return "Parsed PDF data";
        }
        
        @Override
        protected String analyzeData(String data) {
            System.out.println("📊 Analyzing PDF data");
            return "PDF analysis result";
        }
        
        @Override
        protected void sendReport(String analysis) {
            System.out.println("📧 Sending PDF report via email: " + analysis);
        }
    }
    
    static class CSVDataMiner extends DataMiner {
        @Override
        protected String extractData(String path) {
            System.out.println("📊 Extracting data from CSV: " + path);
            return "CSV data content";
        }
        
        @Override
        protected String parseData(String data) {
            System.out.println("[SINGLETON] Parsing CSV data");
            return "Parsed CSV data";
        }
        
        @Override
        protected String analyzeData(String data) {
            System.out.println("📊 Analyzing CSV data");
            return "CSV analysis result";
        }
        
        @Override
        protected void sendReport(String analysis) {
            System.out.println("📧 Sending CSV report via Slack: " + analysis);
        }
    }
    
    static class DatabaseDataMiner extends DataMiner {
        @Override
        protected String extractData(String path) {
            System.out.println("🗄️ Extracting data from database: " + path);
            return "Database data content";
        }
        
        @Override
        protected String parseData(String data) {
            System.out.println("[SINGLETON] Parsing database data");
            return "Parsed database data";
        }
        
        @Override
        protected String analyzeData(String data) {
            System.out.println("📊 Analyzing database data");
            return "Database analysis result";
        }
        
        @Override
        protected boolean shouldSendReport() {
            return false; // Don't send report for database mining
        }
        
        @Override
        protected void sendReport(String analysis) {
            if (shouldSendReport()) {
                System.out.println("📧 Sending database report: " + analysis);
            } else {
                System.out.println("🚫 Report sending skipped for database mining");
            }
        }
    }
    
    // Advanced template method with more hooks
    static abstract class AdvancedDataProcessor {
        // Template method with multiple hooks
        public final void process(String input) {
            System.out.println("[PERFORMANCE] Starting advanced data processing...");
            
            // Pre-processing hook
            if (shouldPreprocess()) {
                input = preprocess(input);
            }
            
            // Main processing
            String extracted = extract(input);
            String transformed = transform(extracted);
            String validated = validate(transformed);
            String result = analyze(validated);
            
            // Post-processing hook
            if (shouldPostprocess()) {
                result = postprocess(result);
            }
            
            // Output hook
            output(result);
            
            System.out.println("[SUCCESS] Advanced data processing completed!");
        }
        
        // Abstract methods
        protected abstract String extract(String input);
        protected abstract String transform(String data);
        protected abstract String validate(String data);
        protected abstract String analyze(String data);
        
        // Hook methods with default implementations
        protected boolean shouldPreprocess() { return false; }
        protected boolean shouldPostprocess() { return true; }
        
        protected String preprocess(String input) {
            System.out.println("[SINGLETON] Preprocessing data");
            return input.toUpperCase();
        }
        
        protected String postprocess(String result) {
            System.out.println("[SINGLETON] Postprocessing result");
            return result + " [POST-PROCESSED]";
        }
        
        protected void output(String result) {
            System.out.println("📤 Output: " + result);
        }
    }
    
    // Concrete advanced processor
    static class TextProcessor extends AdvancedDataProcessor {
        @Override
        protected String extract(String input) {
            System.out.println("📝 Extracting text data");
            return input;
        }
        
        @Override
        protected String transform(String data) {
            System.out.println("[STATE] Transforming text data");
            return data.replaceAll("[^a-zA-Z\\s]", "");
        }
        
        @Override
        protected String validate(String data) {
            System.out.println("[SUCCESS] Validating text data");
            if (data.trim().isEmpty()) {
                throw new RuntimeException("Empty text data");
            }
            return data;
        }
        
        @Override
        protected String analyze(String data) {
            System.out.println("📊 Analyzing text data");
            return "Text analysis: " + data.length() + " characters";
        }
        
        @Override
        protected boolean shouldPreprocess() {
            return true; // Enable preprocessing for text
        }
    }
    
    // Build system example
    static abstract class BuildSystem {
        public final void build() {
            System.out.println("[BUILDER] Starting build process...");
            
            clean();
            fetchDependencies();
            compile();
            test();
            
            if (shouldDeploy()) {
                deploy();
            }
            
            System.out.println("[SUCCESS] Build process completed!");
        }
        
        protected abstract void clean();
        protected abstract void fetchDependencies();
        protected abstract void compile();
        protected abstract void test();
        protected abstract void deploy();
        
        protected boolean shouldDeploy() {
            return true;
        }
    }
    
    static class JavaBuildSystem extends BuildSystem {
        @Override
        protected void clean() {
            System.out.println("🧹 Cleaning Java project");
        }
        
        @Override
        protected void fetchDependencies() {
            System.out.println("📦 Fetching Maven dependencies");
        }
        
        @Override
        protected void compile() {
            System.out.println("[BUILDER] Compiling Java code");
        }
        
        @Override
        protected void test() {
            System.out.println("🧪 Running JUnit tests");
        }
        
        @Override
        protected void deploy() {
            System.out.println("[PERFORMANCE] Deploying to Tomcat server");
        }
    }
    
    static class PythonBuildSystem extends BuildSystem {
        @Override
        protected void clean() {
            System.out.println("🧹 Cleaning Python project");
        }
        
        @Override
        protected void fetchDependencies() {
            System.out.println("📦 Installing pip dependencies");
        }
        
        @Override
        protected void compile() {
            System.out.println("[BUILDER] Compiling Python code");
        }
        
        @Override
        protected void test() {
            System.out.println("🧪 Running pytest");
        }
        
        @Override
        protected void deploy() {
            System.out.println("[PERFORMANCE] Deploying to AWS Lambda");
        }
        
        @Override
        protected boolean shouldDeploy() {
            return false; // Don't deploy for development builds
        }
    }
    
    // Report generation example
    static abstract class ReportGenerator {
        public final void generateReport() {
            System.out.println("[TEMPLATE] Starting report generation...");
            
            String data = collectData();
            String processedData = processData(data);
            String report = formatReport(processedData);
            
            if (shouldIncludeCharts()) {
                report = addCharts(report);
            }
            
            if (shouldIncludeSummary()) {
                report = addSummary(report);
            }
            
            saveReport(report);
            
            System.out.println("[SUCCESS] Report generation completed!");
        }
        
        protected abstract String collectData();
        protected abstract String processData(String data);
        protected abstract String formatReport(String data);
        protected abstract void saveReport(String report);
        
        protected boolean shouldIncludeCharts() { return true; }
        protected boolean shouldIncludeSummary() { return true; }
        
        protected String addCharts(String report) {
            System.out.println("📊 Adding charts to report");
            return report + " [WITH CHARTS]";
        }
        
        protected String addSummary(String report) {
            System.out.println("📝 Adding summary to report");
            return report + " [WITH SUMMARY]";
        }
    }
    
    static class SalesReportGenerator extends ReportGenerator {
        @Override
        protected String collectData() {
            System.out.println("💰 Collecting sales data");
            return "Sales data for Q4 2024";
        }
        
        @Override
        protected String processData(String data) {
            System.out.println("[SINGLETON] Processing sales data");
            return "Processed sales data";
        }
        
        @Override
        protected String formatReport(String data) {
            System.out.println("[TEMPLATE] Formatting sales report");
            return "Sales Report: " + data;
        }
        
        @Override
        protected void saveReport(String report) {
            System.out.println("[MEMENTO] Saving sales report to PDF");
        }
    }
    
    static class InventoryReportGenerator extends ReportGenerator {
        @Override
        protected String collectData() {
            System.out.println("📦 Collecting inventory data");
            return "Inventory data for warehouse";
        }
        
        @Override
        protected String processData(String data) {
            System.out.println("[SINGLETON] Processing inventory data");
            return "Processed inventory data";
        }
        
        @Override
        protected String formatReport(String data) {
            System.out.println("[TEMPLATE] Formatting inventory report");
            return "Inventory Report: " + data;
        }
        
        @Override
        protected void saveReport(String report) {
            System.out.println("[MEMENTO] Saving inventory report to Excel");
        }
        
        @Override
        protected boolean shouldIncludeCharts() {
            return false; // No charts for inventory reports
        }
    }
    
    // Demonstration
    static class TemplateMethodDemo {
        public static void demonstrateTemplateMethod() {
            System.out.println("[TEMPLATE] TEMPLATE METHOD PATTERN");
            System.out.println("=========================");
            
            // Data mining examples
            System.out.println("🔍 DATA MINING EXAMPLES");
            System.out.println("=======================");
            
            DataMiner pdfMiner = new PDFDataMiner();
            pdfMiner.mine("document.pdf");
            
            System.out.println();
            
            DataMiner csvMiner = new CSVDataMiner();
            csvMiner.mine("data.csv");
            
            System.out.println();
            
            DataMiner dbMiner = new DatabaseDataMiner();
            dbMiner.mine("database://localhost:3306/mydb");
            
            System.out.println();
            
            // Advanced data processing
            System.out.println("[PERFORMANCE] ADVANCED DATA PROCESSING");
            System.out.println("===========================");
            
            AdvancedDataProcessor textProcessor = new TextProcessor();
            textProcessor.process("Hello, World! 123");
            
            System.out.println();
            
            // Build systems
            System.out.println("[BUILDER] BUILD SYSTEMS");
            System.out.println("================");
            
            BuildSystem javaBuild = new JavaBuildSystem();
            javaBuild.build();
            
            System.out.println();
            
            BuildSystem pythonBuild = new PythonBuildSystem();
            pythonBuild.build();
            
            System.out.println();
            
            // Report generation
            System.out.println("[TEMPLATE] REPORT GENERATION");
            System.out.println("====================");
            
            ReportGenerator salesReport = new SalesReportGenerator();
            salesReport.generateReport();
            
            System.out.println();
            
            ReportGenerator inventoryReport = new InventoryReportGenerator();
            inventoryReport.generateReport();
        }
    }
    
    public static void main(String[] args) {
        TemplateMethodDemo.demonstrateTemplateMethod();
    }
}
