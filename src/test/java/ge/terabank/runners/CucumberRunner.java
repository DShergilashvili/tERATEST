package ge.terabank.runners;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

/**
 * Cucumber JUnit Platform Suite runner.
 *
 * Configuration is loaded from src/test/resources/junit-platform.properties:
 *   - cucumber.glue   → step definitions + hooks packages
 *   - cucumber.plugin → reporting plugins (pretty, HTML, JSON, Allure)
 *   - cucumber.filter.tags → optional tag filter, e.g. "@smoke"
 *
 * Run all tests:   mvn test
 * Run only smoke:  mvn test -Dcucumber.filter.tags="@smoke"
 */
@Suite
@SuiteDisplayName("Terabank LoginByPassword – Cucumber Suite")
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
public class CucumberRunner {
    // Configuration lives in junit-platform.properties – no code needed here.
}
