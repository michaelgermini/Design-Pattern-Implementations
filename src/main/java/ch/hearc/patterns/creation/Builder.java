package ch.hearc.patterns.creation;

/**
 * Builder Pattern - Constructs complex objects step by step
 * 
 * Motivation:
 * - Build complex objects with many parameters
 * - Allow construction of immutable objects
 * - Improve readability of construction code
 * 
 * Usage:
 * - SQL query construction
 * - Complex object configuration
 * - Document creation
 */

// Product to build
class Computer {
    private String cpu;
    private String ram;
    private String storage;
    private String gpu;
    private String motherboard;
    
    public Computer() {}
    
    public void setCpu(String cpu) { this.cpu = cpu; }
    public void setRam(String ram) { this.ram = ram; }
    public void setStorage(String storage) { this.storage = storage; }
    public void setGpu(String gpu) { this.gpu = gpu; }
    public void setMotherboard(String motherboard) { this.motherboard = motherboard; }
    
    @Override
    public String toString() {
        return "Computer{" +
                "cpu='" + cpu + '\'' +
                ", ram='" + ram + '\'' +
                ", storage='" + storage + '\'' +
                ", gpu='" + gpu + '\'' +
                ", motherboard='" + motherboard + '\'' +
                '}';
    }
}

// Builder interface
interface ComputerBuilder {
    ComputerBuilder cpu(String cpu);
    ComputerBuilder ram(String ram);
    ComputerBuilder storage(String storage);
    ComputerBuilder gpu(String gpu);
    ComputerBuilder motherboard(String motherboard);
    Computer build();
}

// Concrete builder
class GamingComputerBuilder implements ComputerBuilder {
    private Computer computer = new Computer();
    
    @Override
    public ComputerBuilder cpu(String cpu) {
        computer.setCpu(cpu);
        return this;
    }
    
    @Override
    public ComputerBuilder ram(String ram) {
        computer.setRam(ram);
        return this;
    }
    
    @Override
    public ComputerBuilder storage(String storage) {
        computer.setStorage(storage);
        return this;
    }
    
    @Override
    public ComputerBuilder gpu(String gpu) {
        computer.setGpu(gpu);
        return this;
    }
    
    @Override
    public ComputerBuilder motherboard(String motherboard) {
        computer.setMotherboard(motherboard);
        return this;
    }
    
    @Override
    public Computer build() {
        return computer;
    }
}

// Builder for desktop computer
class OfficeComputerBuilder implements ComputerBuilder {
    private Computer computer = new Computer();
    
    @Override
    public ComputerBuilder cpu(String cpu) {
        computer.setCpu(cpu);
        return this;
    }
    
    @Override
    public ComputerBuilder ram(String ram) {
        computer.setRam(ram);
        return this;
    }
    
    @Override
    public ComputerBuilder storage(String storage) {
        computer.setStorage(storage);
        return this;
    }
    
    @Override
    public ComputerBuilder gpu(String gpu) {
        computer.setGpu(gpu);
        return this;
    }
    
    @Override
    public ComputerBuilder motherboard(String motherboard) {
        computer.setMotherboard(motherboard);
        return this;
    }
    
    @Override
    public Computer build() {
        return computer;
    }
}

// Director (optional) - guides the construction
class ComputerDirector {
    public Computer constructGamingComputer(ComputerBuilder builder) {
        return builder
                .cpu("Intel i9-12900K")
                .ram("32GB DDR5")
                .storage("2TB NVMe SSD")
                .gpu("RTX 4090")
                .motherboard("ASUS ROG Maximus")
                .build();
    }
    
    public Computer constructOfficeComputer(ComputerBuilder builder) {
        return builder
                .cpu("Intel i5-12400")
                .ram("16GB DDR4")
                .storage("512GB SSD")
                .gpu("Intel UHD Graphics")
                .motherboard("MSI B660")
                .build();
    }
}

/**
 * Main class demonstrating Builder pattern usage
 */
public class Builder {
    
    public static void main(String[] args) {
        // Direct builder usage
        System.out.println("=== Direct Construction ===");
        ComputerBuilder gamingBuilder = new GamingComputerBuilder();
        Computer gamingPC = gamingBuilder
                .cpu("AMD Ryzen 9 7950X")
                .ram("64GB DDR5")
                .storage("4TB NVMe SSD")
                .gpu("RTX 4090 Ti")
                .motherboard("ASUS ROG Crosshair")
                .build();
        
        System.out.println("Gaming PC: " + gamingPC);
        
        // Usage with Director
        System.out.println("\n=== Construction with Director ===");
        ComputerDirector director = new ComputerDirector();
        ComputerBuilder officeBuilder = new OfficeComputerBuilder();
        
        Computer officePC = director.constructOfficeComputer(officeBuilder);
        Computer gamingPC2 = director.constructGamingComputer(new GamingComputerBuilder());
        
        System.out.println("Office PC: " + officePC);
        System.out.println("Gaming PC 2: " + gamingPC2);
        
        // Fluent construction (method chaining)
        System.out.println("\n=== Fluent Construction ===");
        Computer customPC = new GamingComputerBuilder()
                .cpu("Intel i7-13700K")
                .ram("24GB DDR5")
                .storage("1TB SSD")
                .gpu("RTX 4070")
                .motherboard("Gigabyte Z790")
                .build();
        
        System.out.println("Custom PC: " + customPC);
    }
}
