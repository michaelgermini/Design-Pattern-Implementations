package ch.hearc.patterns;

import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

/**
 * Test Suite for all Design Pattern implementations
 *
 * This suite runs all pattern tests in the project
 */
@Suite
@SuiteDisplayName("Design Patterns Test Suite")
@SelectPackages({
    "ch.hearc.patterns.creation",
    "ch.hearc.patterns.structural",
    "ch.hearc.patterns.behavioral"
})
public class AllPatternsTestSuite {
    // This class remains empty, it serves only as a holder for the Suite annotation
}
