package ch.hearc.patterns.structural;

/**
 * Facade Pattern - Provides a unified interface to a set of interfaces in a subsystem
 */
public class Facade {

    // Subsystem classes
    static class CPU {
        public void freeze() {
            System.out.println("CPU: Freezing...");
        }

        public void jump(long position) {
            System.out.println("CPU: Jumping to position " + position);
        }

        public void execute() {
            System.out.println("CPU: Executing...");
        }
    }

    static class Memory {
        public void load(long position, byte[] data) {
            System.out.println("Memory: Loading data at position " + position);
        }
    }

    static class HardDrive {
        public void read(long lba, int size) {
            System.out.println("HardDrive: Reading sector " + lba + " (" + size + " bytes)");
        }
    }

    // Subsystem components
    private CPU cpu;
    private Memory memory;
    private HardDrive hardDrive;

    public Facade() {
        this.cpu = new CPU();
        this.memory = new Memory();
        this.hardDrive = new HardDrive();
    }

    // Facade methods - simplified interface
    public void startComputer() {
        System.out.println("=== Starting Computer ===");
        cpu.freeze();
        memory.load(0, new byte[1024]);
        hardDrive.read(0, 512);
        cpu.jump(0);
        cpu.execute();
        System.out.println("Computer started successfully!");
    }

    public void shutdownComputer() {
        System.out.println("=== Shutting Down Computer ===");
        cpu.freeze();
        System.out.println("Computer shut down successfully!");
    }

    public void loadProgram(String programName, long memoryAddress) {
        System.out.println("=== Loading Program: " + programName + " ===");
        hardDrive.read(1000, 2048);
        memory.load(memoryAddress, new byte[2048]);
        cpu.jump(memoryAddress);
        System.out.println("Program loaded and ready to execute!");
    }

    // Main method for demonstration
    public static void main(String[] args) {
        Facade computer = new Facade();

        System.out.println("FACADE PATTERN DEMONSTRATION");
        System.out.println("============================");

        computer.startComputer();
        System.out.println();

        computer.loadProgram("Calculator", 1024);
        System.out.println();

        computer.shutdownComputer();
    }
}