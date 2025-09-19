import os
import subprocess
import sys

def test_compilation(filepath):
    """Test if a Java file compiles successfully"""
    try:
        result = subprocess.run(['javac', '-cp', 'src/main/java', filepath], 
                              capture_output=True, text=True, timeout=30)
        if result.returncode == 0:
            print(f"✅ {filepath} - Compiles successfully")
            return True
        else:
            print(f"❌ {filepath} - Compilation failed")
            print(f"   Error: {result.stderr}")
            return False
    except Exception as e:
        print(f"❌ {filepath} - Error: {e}")
        return False

def test_execution(class_name):
    """Test if a Java class can be executed"""
    try:
        result = subprocess.run(['java', '-cp', 'src/main/java', class_name], 
                              capture_output=True, text=True, timeout=30)
        if result.returncode == 0:
            print(f"✅ {class_name} - Executes successfully")
            return True
        else:
            print(f"❌ {class_name} - Execution failed")
            print(f"   Error: {result.stderr}")
            return False
    except Exception as e:
        print(f"❌ {class_name} - Error: {e}")
        return False

def main():
    print("Testing Design Patterns Compilation and Execution")
    print("=" * 50)
    
    # Test core patterns
    patterns_to_test = [
        ("src/main/java/ch/hearc/patterns/creation/Singleton.java", "ch.hearc.patterns.creation.Singleton"),
        ("src/main/java/ch/hearc/patterns/creation/FactoryMethod.java", "ch.hearc.patterns.creation.FactoryMethod"),
        ("src/main/java/ch/hearc/patterns/creation/Builder.java", "ch.hearc.patterns.creation.Builder"),
        ("src/main/java/ch/hearc/patterns/behavioral/Strategy.java", "ch.hearc.patterns.behavioral.Strategy"),
        ("src/main/java/ch/hearc/patterns/behavioral/Observer.java", "ch.hearc.patterns.behavioral.Observer"),
        ("src/main/java/ch/hearc/patterns/structural/Decorator.java", "ch.hearc.patterns.structural.Decorator"),
        ("src/main/java/ch/hearc/patterns/structural/Adapter.java", "ch.hearc.patterns.structural.Adapter"),
    ]
    
    compilation_success = 0
    execution_success = 0
    
    for filepath, class_name in patterns_to_test:
        if test_compilation(filepath):
            compilation_success += 1
            if test_execution(class_name):
                execution_success += 1
        print()
    
    print("=" * 50)
    print(f"Compilation Results: {compilation_success}/{len(patterns_to_test)} successful")
    print(f"Execution Results: {execution_success}/{len(patterns_to_test)} successful")
    
    if compilation_success == len(patterns_to_test):
        print("🎉 All core patterns compile successfully!")
    else:
        print("⚠️  Some patterns have compilation issues")
    
    if execution_success == len(patterns_to_test):
        print("🎉 All core patterns execute successfully!")
    else:
        print("⚠️  Some patterns have execution issues")

if __name__ == "__main__":
    main()
