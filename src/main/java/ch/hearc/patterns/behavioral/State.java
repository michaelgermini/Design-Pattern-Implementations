package ch.hearc.patterns.behavioral;

/**
 * State Pattern
 * 
 * Allow an object to alter its behavior when its internal state changes,
 * appearing to change its class.
 * 
 * Use cases:
 * - Vending machines
 * - Game character states
 * - Order processing systems
 * - Workflow engines
 * - Traffic light systems
 */
public class State {
    
    // State interface
    interface VendingMachineState {
        void insertCoin();
        void ejectCoin();
        void selectProduct();
        void dispense();
        String getStateName();
    }
    
    // Context
    static class VendingMachine {
        private VendingMachineState idleState;
        private VendingMachineState hasCoinState;
        private VendingMachineState soldState;
        private VendingMachineState soldOutState;
        private VendingMachineState currentState;
        
        private int count = 0;
        private String selectedProduct = "";
        
        public VendingMachine(int count) {
            this.count = count;
            
            idleState = new IdleState(this);
            hasCoinState = new HasCoinState(this);
            soldState = new SoldState(this);
            soldOutState = new SoldOutState(this);
            
            if (count > 0) {
                currentState = idleState;
            } else {
                currentState = soldOutState;
            }
        }
        
        public void insertCoin() {
            currentState.insertCoin();
        }
        
        public void ejectCoin() {
            currentState.ejectCoin();
        }
        
        public void selectProduct() {
            currentState.selectProduct();
        }
        
        public void dispense() {
            currentState.dispense();
        }
        
        public void setState(VendingMachineState state) {
            this.currentState = state;
        }
        
        public void releaseProduct() {
            System.out.println("Product dispensed: " + selectedProduct);
            count--;
        }
        
        public void setSelectedProduct(String product) {
            this.selectedProduct = product;
        }
        
        public int getCount() {
            return count;
        }
        
        public String getSelectedProduct() {
            return selectedProduct;
        }
        
        // Getters for states
        public VendingMachineState getIdleState() { return idleState; }
        public VendingMachineState getHasCoinState() { return hasCoinState; }
        public VendingMachineState getSoldState() { return soldState; }
        public VendingMachineState getSoldOutState() { return soldOutState; }
        
        public String getCurrentState() {
            return currentState.getStateName();
        }
    }
    
    // Concrete states
    static class IdleState implements VendingMachineState {
        private VendingMachine machine;
        
        public IdleState(VendingMachine machine) {
            this.machine = machine;
        }
        
        @Override
        public void insertCoin() {
            System.out.println("Coin inserted");
            machine.setState(machine.getHasCoinState());
        }
        
        @Override
        public void ejectCoin() {
            System.out.println("No coin to eject");
        }
        
        @Override
        public void selectProduct() {
            System.out.println("Please insert a coin first");
        }
        
        @Override
        public void dispense() {
            System.out.println("Please insert a coin first");
        }
        
        @Override
        public String getStateName() {
            return "IDLE";
        }
    }
    
    static class HasCoinState implements VendingMachineState {
        private VendingMachine machine;
        
        public HasCoinState(VendingMachine machine) {
            this.machine = machine;
        }
        
        @Override
        public void insertCoin() {
            System.out.println("Coin already inserted");
        }
        
        @Override
        public void ejectCoin() {
            System.out.println("Coin ejected");
            machine.setState(machine.getIdleState());
        }
        
        @Override
        public void selectProduct() {
            System.out.println("Product selected: Cola");
            machine.setSelectedProduct("Cola");
            machine.setState(machine.getSoldState());
        }
        
        @Override
        public void dispense() {
            System.out.println("Please select a product first");
        }
        
        @Override
        public String getStateName() {
            return "HAS_COIN";
        }
    }
    
    static class SoldState implements VendingMachineState {
        private VendingMachine machine;
        
        public SoldState(VendingMachine machine) {
            this.machine = machine;
        }
        
        @Override
        public void insertCoin() {
            System.out.println("Please wait, product is being dispensed");
        }
        
        @Override
        public void ejectCoin() {
            System.out.println("Sorry, product is being dispensed");
        }
        
        @Override
        public void selectProduct() {
            System.out.println("Product is being dispensed, please wait");
        }
        
        @Override
        public void dispense() {
            machine.releaseProduct();
            
            if (machine.getCount() > 0) {
                machine.setState(machine.getIdleState());
            } else {
                System.out.println("Out of products");
                machine.setState(machine.getSoldOutState());
            }
        }
        
        @Override
        public String getStateName() {
            return "SOLD";
        }
    }
    
    static class SoldOutState implements VendingMachineState {
        private VendingMachine machine;
        
        public SoldOutState(VendingMachine machine) {
            this.machine = machine;
        }
        
        @Override
        public void insertCoin() {
            System.out.println("Machine is sold out");
        }
        
        @Override
        public void ejectCoin() {
            System.out.println("No coin to eject");
        }
        
        @Override
        public void selectProduct() {
            System.out.println("Machine is sold out");
        }
        
        @Override
        public void dispense() {
            System.out.println("Machine is sold out");
        }
        
        @Override
        public String getStateName() {
            return "SOLD_OUT";
        }
    }
    
    // Demonstration
    static class VendingMachineDemo {
        public static void demonstrateState() {
            System.out.println("🛒 VENDING MACHINE - STATE PATTERN");
            System.out.println("==================================");
            
            // Create vending machine with 2 products
            VendingMachine machine = new VendingMachine(2);
            
            System.out.println("Initial state: " + machine.getCurrentState());
            
            // First transaction
            System.out.println("\n--- First Transaction ---");
            machine.insertCoin();
            System.out.println("State after coin: " + machine.getCurrentState());
            machine.selectProduct();
            System.out.println("State after selection: " + machine.getCurrentState());
            machine.dispense();
            System.out.println("State after dispensing: " + machine.getCurrentState());
            
            // Second transaction
            System.out.println("\n--- Second Transaction ---");
            machine.insertCoin();
            machine.selectProduct();
            machine.dispense();
            System.out.println("Final state: " + machine.getCurrentState());
            
            // Try to use empty machine
            System.out.println("\n--- Empty Machine ---");
            machine.insertCoin();
            machine.selectProduct();
            machine.dispense();
        }
    }
    
    public static void main(String[] args) {
        VendingMachineDemo.demonstrateState();
    }
}
