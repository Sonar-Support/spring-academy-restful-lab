package spring.academy.restful.architecture;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.library.freeze.FreezingArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

/**
 * Architecture rules for the module boundaries shown by SonarQube's architecture map.
 *
 * Rules are frozen: violations that exist today are recorded in {@code src/test/resources/archunit_store} and
 * tolerated, so the build only fails on new violations. When a recorded violation is fixed, delete its entry from the
 * store (or regenerate it) so the rule tightens.
 */
@AnalyzeClasses(packages = "spring.academy.restful", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTests {

	@ArchTest
	static final ArchRule web_must_not_depend_on_rewards_internals = FreezingArchRule.freeze(
			noClasses().that().resideInAPackage("..web..")
					.should().dependOnClassesThat().resideInAPackage("..rewards.internal.."));

	@ArchTest
	static final ArchRule authz_must_not_depend_on_rewards_internals = FreezingArchRule.freeze(
			noClasses().that().resideInAPackage("..config.authz..")
					.should().dependOnClassesThat().resideInAPackage("..rewards.internal.."));

	@ArchTest
	static final ArchRule restaurants_must_not_depend_on_account_internals = FreezingArchRule.freeze(
			noClasses().that().resideInAPackage("..rewards.internal.restaurant..")
					.should().dependOnClassesThat().resideInAPackage("..rewards.internal.account.."));

	@ArchTest
	static final ArchRule rewards_must_not_depend_on_outer_layers = FreezingArchRule.freeze(
			noClasses().that().resideInAPackage("spring.academy.restful.rewards..")
						.should().dependOnClassesThat().resideInAnyPackage(
								"spring.academy.restful.web..", "spring.academy.restful.config..", "spring.academy.restful.accounts.."));

	@ArchTest
	static final ArchRule common_must_not_depend_on_domain_or_web = FreezingArchRule.freeze(
			noClasses().that().resideInAPackage("..common..")
					.should().dependOnClassesThat().resideInAnyPackage("..web..", "..config..", "..accounts..", "..rewards.."));

	@ArchTest
	static final ArchRule top_level_modules_must_be_free_of_cycles = FreezingArchRule.freeze(
			slices().matching("spring.academy.restful.(*)..").should().beFreeOfCycles());
}
