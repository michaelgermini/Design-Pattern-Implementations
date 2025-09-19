package ch.hearc.patterns.improvements;

import java.util.Objects;

/**
 * Improved Builder Pattern Implementation
 * 
 * This demonstrates several improvements over the basic Builder pattern:
 * - Immutable objects
 * - Input validation
 * - Better error handling
 * - Builder validation
 * - Optional parameters
 */
public class BuilderImprovements {
    
    // Improved immutable Computer class
    public static final class Computer {
        private final String cpu;
        private final String ram;
        private final String storage;
        private final String gpu;
        private final String motherboard;
        private final String powerSupply;
        private final String cooling;
        
        private Computer(Builder builder) {
            this.cpu = builder.cpu;
            this.ram = builder.ram;
            this.storage = builder.storage;
            this.gpu = builder.gpu;
            this.motherboard = builder.motherboard;
            this.powerSupply = builder.powerSupply;
            this.cooling = builder.cooling;
        }
        
        // Getters
        public String getCpu() { return cpu; }
        public String getRam() { return ram; }
        public String getStorage() { return storage; }
        public String getGpu() { return gpu; }
        public String getMotherboard() { return motherboard; }
        public String getPowerSupply() { return powerSupply; }
        public String getCooling() { return cooling; }
        
        @Override
        public String toString() {
            return String.format("Computer{cpu='%s', ram='%s', storage='%s', gpu='%s', motherboard='%s', powerSupply='%s', cooling='%s'}",
                    cpu, ram, storage, gpu, motherboard, powerSupply, cooling);
        }
        
        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            Computer computer = (Computer) obj;
            return Objects.equals(cpu, computer.cpu) &&
                   Objects.equals(ram, computer.ram) &&
                   Objects.equals(storage, computer.storage) &&
                   Objects.equals(gpu, computer.gpu) &&
                   Objects.equals(motherboard, computer.motherboard) &&
                   Objects.equals(powerSupply, computer.powerSupply) &&
                   Objects.equals(cooling, computer.cooling);
        }
        
        @Override
        public int hashCode() {
            return Objects.hash(cpu, ram, storage, gpu, motherboard, powerSupply, cooling);
        }
        
        // Static builder method
        public static Builder builder() {
            return new Builder();
        }
        
        // Improved Builder with validation
        public static class Builder {
            private String cpu;
            private String ram;
            private String storage;
            private String gpu;
            private String motherboard;
            private String powerSupply = "Default 550W"; // Default value
            private String cooling = "Stock Cooler";     // Default value
            
            public Builder cpu(String cpu) {
                if (cpu == null || cpu.trim().isEmpty()) {
                    throw new IllegalArgumentException("CPU cannot be null or empty");
                }
                this.cpu = cpu;
                return this;
            }
            
            public Builder ram(String ram) {
                if (ram == null || ram.trim().isEmpty()) {
                    throw new IllegalArgumentException("RAM cannot be null or empty");
                }
                this.ram = ram;
                return this;
            }
            
            public Builder storage(String storage) {
                if (storage == null || storage.trim().isEmpty()) {
                    throw new IllegalArgumentException("Storage cannot be null or empty");
                }
                this.storage = storage;
                return this;
            }
            
            public Builder gpu(String gpu) {
                if (gpu == null || gpu.trim().isEmpty()) {
                    throw new IllegalArgumentException("GPU cannot be null or empty");
                }
                this.gpu = gpu;
                return this;
            }
            
            public Builder motherboard(String motherboard) {
                if (motherboard == null || motherboard.trim().isEmpty()) {
                    throw new IllegalArgumentException("Motherboard cannot be null or empty");
                }
                this.motherboard = motherboard;
                return this;
            }
            
            public Builder powerSupply(String powerSupply) {
                this.powerSupply = powerSupply != null ? powerSupply : "Default 550W";
                return this;
            }
            
            public Builder cooling(String cooling) {
                this.cooling = cooling != null ? cooling : "Stock Cooler";
                return this;
            }
            
            public Computer build() {
                // Validate required fields
                if (cpu == null) {
                    throw new IllegalStateException("CPU is required");
                }
                if (ram == null) {
                    throw new IllegalStateException("RAM is required");
                }
                if (storage == null) {
                    throw new IllegalStateException("Storage is required");
                }
                if (gpu == null) {
                    throw new IllegalStateException("GPU is required");
                }
                if (motherboard == null) {
                    throw new IllegalStateException("Motherboard is required");
                }
                
                return new Computer(this);
            }
        }
    }
    
    // Improved Director with preset configurations
    public static class ComputerDirector {
        
        public Computer buildGamingComputer() {
            return Computer.builder()
                    .cpu("Intel i9-12900K")
                    .ram("32GB DDR5-5600")
                    .storage("2TB NVMe SSD")
                    .gpu("RTX 4090")
                    .motherboard("ASUS ROG Maximus Z690")
                    .powerSupply("850W Gold")
                    .cooling("Liquid Cooling 360mm")
                    .build();
        }
        
        public Computer buildOfficeComputer() {
            return Computer.builder()
                    .cpu("Intel i5-12400")
                    .ram("16GB DDR4-3200")
                    .storage("512GB SSD")
                    .gpu("Intel UHD Graphics 730")
                    .motherboard("MSI B660M")
                    .powerSupply("550W Bronze")
                    .cooling("Stock Cooler")
                    .build();
        }
        
        public Computer buildWorkstationComputer() {
            return Computer.builder()
                    .cpu("AMD Ryzen 9 7950X")
                    .ram("64GB DDR5-6000")
                    .storage("4TB NVMe SSD")
                    .gpu("RTX A5000")
                    .motherboard("ASUS Pro WS X670E")
                    .powerSupply("1000W Platinum")
                    .cooling("Custom Water Loop")
                    .build();
        }
    }
    
    // Main demonstration
    public static void main(String[] args) {
        System.out.println("[PERFORMANCE] IMPROVED BUILDER PATTERN DEMONSTRATION");
        System.out.println("=========================================\n");
        
        ComputerDirector director = new ComputerDirector();
        
        try {
            // Build preset configurations
            System.out.println("1. GAMING COMPUTER:");
            Computer gamingPC = director.buildGamingComputer();
            System.out.println(gamingPC);
            
            System.out.println("\n2. OFFICE COMPUTER:");
            Computer officePC = director.buildOfficeComputer();
            System.out.println(officePC);
            
            System.out.println("\n3. WORKSTATION COMPUTER:");
            Computer workstationPC = director.buildWorkstationComputer();
            System.out.println(workstationPC);
            
            // Custom build with validation
            System.out.println("\n4. CUSTOM BUILD:");
            Computer customPC = Computer.builder()
                    .cpu("AMD Ryzen 7 7700X")
                    .ram("32GB DDR5-5200")
                    .storage("1TB NVMe SSD")
                    .gpu("RTX 4070")
                    .motherboard("Gigabyte B650 Aorus")
                    .powerSupply("750W Gold")
                    .cooling("Noctua NH-D15")
                    .build();
            System.out.println(customPC);
            
            // Demonstrate error handling
            System.out.println("\n5. ERROR HANDLING DEMONSTRATION:");
            try {
                Computer invalidPC = Computer.builder()
                        .cpu("") // Invalid: empty CPU
                        .ram("16GB")
                        .storage("1TB")
                        .gpu("RTX 3060")
                        .motherboard("ASUS B550")
                        .build();
            } catch (IllegalArgumentException e) {
                System.out.println("[SUCCESS] Caught validation error: " + e.getMessage());
            }
            
            try {
                Computer incompletePC = Computer.builder()
                        .cpu("Intel i7")
                        .ram("16GB")
                        // Missing required fields
                        .build();
            } catch (IllegalStateException e) {
                System.out.println("[SUCCESS] Caught build error: " + e.getMessage());
            }
            
        } catch (Exception e) {
            System.err.println("❌ Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("\n[SUCCESS] Improved Builder pattern demonstration completed!");
        System.out.println("\nKey improvements:");
        System.out.println("• Immutable objects with final fields");
        System.out.println("• Input validation with meaningful error messages");
        System.out.println("• Builder validation before object creation");
        System.out.println("• Optional parameters with default values");
        System.out.println("• Proper equals/hashCode/toString methods");
        System.out.println("• Static builder method for cleaner API");
        System.out.println("• Exception handling for invalid configurations");
    }
}
