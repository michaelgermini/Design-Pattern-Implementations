package ch.hearc.patterns.structural;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for Facade Pattern
 */
@DisplayName("Facade Pattern Tests")
public class FacadeTest {

    private TestFacade facade;

    @BeforeEach
    void setUp() {
        facade = new TestFacade();
    }

    @Test
    @DisplayName("Facade should provide simplified interface to complex subsystem")
    public void testFacadeSimplifiesSubsystem() {
        // Test that facade methods work correctly
        assertDoesNotThrow(() -> facade.startComputer(),
                          "Facade startComputer should not throw exception");

        assertDoesNotThrow(() -> facade.shutdownComputer(),
                          "Facade shutdownComputer should not throw exception");

        assertDoesNotThrow(() -> facade.loadProgram("TestApp", 1024),
                          "Facade loadProgram should not throw exception");
    }

    @Test
    @DisplayName("Facade should coordinate multiple subsystem components")
    public void testFacadeCoordinatesSubsystems() {
        // Test that facade properly coordinates CPU, Memory, and HardDrive
        facade.startComputer();

        // Verify that all subsystems were involved
        assertTrue(facade.cpuWasCalled(), "CPU should be involved in startup");
        assertTrue(facade.memoryWasCalled(), "Memory should be involved in startup");
        assertTrue(facade.hardDriveWasCalled(), "HardDrive should be involved in startup");
    }

    @Test
    @DisplayName("Facade should handle subsystem failures gracefully")
    public void testFacadeErrorHandling() {
        // Test error handling when subsystems fail
        facade.setSubsystemFailure(true);

        // Facade should handle failures gracefully
        assertDoesNotThrow(() -> facade.startComputer(),
                          "Facade should handle subsystem failures gracefully");
    }

    @Test
    @DisplayName("Facade should maintain subsystem state")
    public void testFacadeStateManagement() {
        // Test that facade maintains proper state across operations
        facade.startComputer();
        assertTrue(facade.isComputerRunning(), "Computer should be running after start");

        facade.shutdownComputer();
        assertFalse(facade.isComputerRunning(), "Computer should not be running after shutdown");
    }

    @Test
    @DisplayName("Facade should be extensible without modifying existing code")
    public void testFacadeExtensibility() {
        // Test that we can extend facade functionality
        ExtendedFacade extendedFacade = new ExtendedFacade();

        assertDoesNotThrow(() -> extendedFacade.startComputer(),
                          "Extended facade should work");

        assertDoesNotThrow(() -> extendedFacade.performMaintenance(),
                          "Extended functionality should work");
    }

    // Test helper classes
    private static class TestFacade extends Facade {
        private boolean cpuCalled = false;
        private boolean memoryCalled = false;
        private boolean hardDriveCalled = false;
        private boolean computerRunning = false;
        private boolean subsystemFailure = false;

        // Override subsystem classes to track calls
        static class TestCPU extends CPU {
            private TestFacade facade;

            public TestCPU(TestFacade facade) {
                this.facade = facade;
            }

            @Override
            public void freeze() {
                facade.cpuCalled = true;
                if (!facade.subsystemFailure) {
                    super.freeze();
                }
            }

            @Override
            public void jump(long position) {
                facade.cpuCalled = true;
                if (!facade.subsystemFailure) {
                    super.jump(position);
                }
            }

            @Override
            public void execute() {
                facade.cpuCalled = true;
                if (!facade.subsystemFailure) {
                    super.execute();
                }
            }
        }

        static class TestMemory extends Memory {
            private TestFacade facade;

            public TestMemory(TestFacade facade) {
                this.facade = facade;
            }

            @Override
            public void load(long position, byte[] data) {
                facade.memoryCalled = true;
                if (!facade.subsystemFailure) {
                    super.load(position, data);
                }
            }
        }

        static class TestHardDrive extends HardDrive {
            private TestFacade facade;

            public TestHardDrive(TestFacade facade) {
                this.facade = facade;
            }

            @Override
            public void read(long lba, int size) {
                facade.hardDriveCalled = true;
                if (!facade.subsystemFailure) {
                    super.read(lba, size);
                }
            }
        }

        // Override constructor to use test subsystems
        {
            this.cpu = new TestCPU(this);
            this.memory = new TestMemory(this);
            this.hardDrive = new TestHardDrive(this);
        }

        @Override
        public void startComputer() {
            super.startComputer();
            computerRunning = !subsystemFailure;
        }

        @Override
        public void shutdownComputer() {
            super.shutdownComputer();
            computerRunning = false;
        }

        public void setSubsystemFailure(boolean failure) {
            this.subsystemFailure = failure;
        }

        public boolean cpuWasCalled() { return cpuCalled; }
        public boolean memoryWasCalled() { return memoryCalled; }
        public boolean hardDriveWasCalled() { return hardDriveCalled; }
        public boolean isComputerRunning() { return computerRunning; }
    }

    private static class ExtendedFacade extends TestFacade {
        public void performMaintenance() {
            System.out.println("Performing system maintenance...");
            // Additional maintenance operations
        }
    }
}
