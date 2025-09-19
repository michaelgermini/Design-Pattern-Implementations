package ch.hearc.patterns.creation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for Builder Pattern
 */
@DisplayName("Builder Pattern Tests")
public class BuilderTest {

    @Test
    @DisplayName("Builder should construct object step by step")
    public void testBuilderStepByStep() {
        ComputerBuilder builder = new GamingComputerBuilder();

        Computer computer = builder
                .setCPU("Intel i9")
                .setRAM("32GB")
                .setStorage("1TB SSD")
                .setGPU("RTX 3080")
                .build();

        assertNotNull(computer, "Computer should not be null");
        assertEquals("Intel i9", computer.getCpu(), "CPU should be set correctly");
        assertEquals("32GB", computer.getRam(), "RAM should be set correctly");
        assertEquals("1TB SSD", computer.getStorage(), "Storage should be set correctly");
        assertEquals("RTX 3080", computer.getGpu(), "GPU should be set correctly");
    }

    @Test
    @DisplayName("Builder should handle optional parameters")
    public void testBuilderOptionalParameters() {
        ComputerBuilder builder = new OfficeComputerBuilder();

        // Build with minimal parameters
        Computer minimalComputer = builder
                .setCPU("Intel i5")
                .setRAM("8GB")
                .build();

        assertNotNull(minimalComputer);
        assertEquals("Intel i5", minimalComputer.getCpu());
        assertEquals("8GB", minimalComputer.getRam());
        // Optional parameters should have defaults
        assertNotNull(minimalComputer.getStorage());
        assertNotNull(minimalComputer.getGpu());
    }

    @Test
    @DisplayName("Director should coordinate builder usage")
    public void testDirectorCoordinatesBuilder() {
        ComputerBuilder builder = new GamingComputerBuilder();
        ComputerDirector director = new ComputerDirector(builder);

        Computer gamingComputer = director.buildGamingComputer();

        assertNotNull(gamingComputer);
        assertNotNull(gamingComputer.getCpu());
        assertNotNull(gamingComputer.getRam());
        assertNotNull(gamingComputer.getStorage());
        assertNotNull(gamingComputer.getGpu());
    }

    @Test
    @DisplayName("Different builders should create different configurations")
    public void testDifferentBuilders() {
        ComputerBuilder gamingBuilder = new GamingComputerBuilder();
        ComputerBuilder officeBuilder = new OfficeComputerBuilder();

        Computer gamingComputer = gamingBuilder
                .setCPU("High-end CPU")
                .setRAM("32GB")
                .build();

        Computer officeComputer = officeBuilder
                .setCPU("Standard CPU")
                .setRAM("16GB")
                .build();

        assertNotEquals(gamingComputer.getCpu(), officeComputer.getCpu(),
                       "Different builders should create different configurations");
    }

    @Test
    @DisplayName("Builder should validate input parameters")
    public void testBuilderValidation() {
        ComputerBuilder builder = new GamingComputerBuilder();

        // Test with invalid parameters
        assertThrows(IllegalArgumentException.class, () -> {
            builder.setCPU(""); // Empty CPU name
        }, "Builder should validate input parameters");

        assertThrows(IllegalArgumentException.class, () -> {
            builder.setRAM("0GB"); // Invalid RAM size
        }, "Builder should validate RAM size");
    }

    @Test
    @DisplayName("Builder should support method chaining")
    public void testMethodChaining() {
        ComputerBuilder builder = new GamingComputerBuilder();

        // Method chaining should return builder instance
        assertSame(builder, builder.setCPU("Test CPU"));
        assertSame(builder, builder.setRAM("16GB"));
        assertSame(builder, builder.setStorage("512GB"));
        assertSame(builder, builder.setGPU("Test GPU"));
    }

    @Test
    @DisplayName("Builder should handle complex object construction")
    public void testComplexConstruction() {
        // Test building a complex object with many interdependent parts
        ComputerBuilder builder = new GamingComputerBuilder();

        Computer complexComputer = builder
                .setCPU("Intel i9-12900K")
                .setRAM("64GB DDR5")
                .setStorage("2TB NVMe SSD + 4TB HDD")
                .setGPU("RTX 4090")
                .build();

        assertNotNull(complexComputer);
        // Verify that all complex components work together
        assertTrue(complexComputer.isValidConfiguration(),
                  "Complex configuration should be valid");
    }

    @Test
    @DisplayName("Builder should be reusable")
    public void testBuilderReusability() {
        ComputerBuilder builder = new GamingComputerBuilder();

        // Build first computer
        Computer computer1 = builder
                .setCPU("Intel i7")
                .setRAM("16GB")
                .build();

        // Reset and build second computer with different config
        Computer computer2 = builder
                .setCPU("AMD Ryzen 7")
                .setRAM("32GB")
                .build();

        assertNotNull(computer1);
        assertNotNull(computer2);
        assertNotEquals(computer1.getCpu(), computer2.getCpu(),
                       "Builder should be reusable for different configurations");
    }

    // Helper classes for testing
    private static class TestComputerBuilder implements ComputerBuilder {
        private String cpu = "Default CPU";
        private String ram = "8GB";
        private String storage = "256GB";
        private String gpu = "Integrated";

        @Override
        public ComputerBuilder setCPU(String cpu) {
            if (cpu == null || cpu.trim().isEmpty()) {
                throw new IllegalArgumentException("CPU cannot be null or empty");
            }
            this.cpu = cpu;
            return this;
        }

        @Override
        public ComputerBuilder setRAM(String ram) {
            if (ram == null || ram.trim().isEmpty()) {
                throw new IllegalArgumentException("RAM cannot be null or empty");
            }
            this.ram = ram;
            return this;
        }

        @Override
        public ComputerBuilder setStorage(String storage) {
            this.storage = storage != null ? storage : "256GB";
            return this;
        }

        @Override
        public ComputerBuilder setGPU(String gpu) {
            this.gpu = gpu != null ? gpu : "Integrated";
            return this;
        }

        @Override
        public Computer build() {
            return new Computer(cpu, ram, storage, gpu);
        }
    }
}
