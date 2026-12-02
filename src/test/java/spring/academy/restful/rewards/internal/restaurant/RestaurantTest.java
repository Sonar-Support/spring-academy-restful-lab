package spring.academy.restful.rewards.internal.restaurant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import spring.academy.restful.common.money.MonetaryAmount;
import spring.academy.restful.common.money.Percentage;
import spring.academy.restful.rewards.Dining;
import spring.academy.restful.rewards.internal.account.Account;

class RestaurantTest {

	private static final String NUMBER = "1234567890";
	private static final String NAME = "Test Grill";

	private static Restaurant restaurantWith(BenefitAvailabilityPolicy policy) {
		Restaurant restaurant = new Restaurant(NUMBER, NAME);
		restaurant.setBenefitPercentage(Percentage.valueOf("0.10"));
		restaurant.setBenefitAvailabilityPolicy(policy);
		return restaurant;
	}

	private static Account account() {
		return new Account("123456789", "Keith");
	}

	private static Dining dining(String amount) {
		return Dining.createDining(amount, "1234123412341234", NUMBER);
	}

	// --- constructor and simple accessors ---

	@Test
	void constructorSetsNumberAndName() {
		Restaurant restaurant = new Restaurant(NUMBER, NAME);

		assertEquals(NUMBER, restaurant.getNumber());
		assertEquals(NAME, restaurant.getName());
		assertNull(restaurant.getBenefitPercentage());
		assertNull(restaurant.getBenefitAvailabilityPolicy());
	}

	@Test
	void jpaNoArgConstructorLeavesFieldsUnset() {
		Restaurant restaurant = new Restaurant();

		assertNull(restaurant.getEntityId());
		assertNull(restaurant.getNumber());
		assertNull(restaurant.getName());
		assertNull(restaurant.getBenefitPercentage());
		assertNull(restaurant.getBenefitAvailabilityPolicy());
	}

	@Test
	void entityIdCanBeSetAndRead() {
		Restaurant restaurant = new Restaurant(NUMBER, NAME);

		restaurant.setEntityId(42L);

		assertEquals(42L, restaurant.getEntityId());
	}

	@Test
	void benefitPercentageCanBeSetAndRead() {
		Restaurant restaurant = new Restaurant(NUMBER, NAME);
		Percentage percentage = Percentage.valueOf("0.25");

		restaurant.setBenefitPercentage(percentage);

		assertSame(percentage, restaurant.getBenefitPercentage());
	}

	@Test
	void benefitAvailabilityPolicyCanBeSetAndRead() {
		Restaurant restaurant = new Restaurant(NUMBER, NAME);

		restaurant.setBenefitAvailabilityPolicy(AlwaysAvailable.INSTANCE);

		assertSame(AlwaysAvailable.INSTANCE, restaurant.getBenefitAvailabilityPolicy());
	}

	// --- benefit calculation ---

	@Test
	void calculatesBenefitWhenPolicyAlwaysAvailable() {
		Restaurant restaurant = restaurantWith(AlwaysAvailable.INSTANCE);

		MonetaryAmount benefit = restaurant.calculateBenefitFor(account(), dining("100.00"));

		assertEquals(MonetaryAmount.valueOf("10.00"), benefit);
	}

	@Test
	void calculatesZeroBenefitWhenPolicyNeverAvailable() {
		Restaurant restaurant = restaurantWith(NeverAvailable.INSTANCE);

		MonetaryAmount benefit = restaurant.calculateBenefitFor(account(), dining("100.00"));

		assertEquals(MonetaryAmount.zero(), benefit);
	}

	@Test
	void calculateBenefitWithoutPolicyFailsWithClearMessage() {
		Restaurant restaurant = new Restaurant(NUMBER, NAME);
		restaurant.setBenefitPercentage(Percentage.valueOf("0.10"));

		IllegalStateException e = assertThrows(IllegalStateException.class,
				() -> restaurant.calculateBenefitFor(account(), dining("100.00")));
		assertEquals("No benefit availability policy set for restaurant '" + NUMBER + "'",
				e.getMessage());
	}

	// --- JPA policy-code mapping ---

	@Test
	void policyCodeForAlwaysAvailableIsA() {
		Restaurant restaurant = restaurantWith(AlwaysAvailable.INSTANCE);

		assertEquals("A", restaurant.getDbBenefitAvailabilityPolicy());
	}

	@Test
	void policyCodeForNeverAvailableIsN() {
		Restaurant restaurant = restaurantWith(NeverAvailable.INSTANCE);

		assertEquals("N", restaurant.getDbBenefitAvailabilityPolicy());
	}

	@Test
	void policyCodeFromUnknownPolicyImplementationFails() {
		BenefitAvailabilityPolicy unknown = new BenefitAvailabilityPolicy() {
			@Override
			public boolean isBenefitAvailableFor(Account account, Dining dining) {
				return false;
			}
		};
		Restaurant restaurant = restaurantWith(unknown);

		IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
				restaurant::getDbBenefitAvailabilityPolicy);
		assertTrue(e.getMessage().startsWith("No policy code for "));
	}

	@Test
	void persistingRestaurantWithoutPolicyFailsWithClearMessage() {
		Restaurant restaurant = new Restaurant(NUMBER, NAME);

		IllegalStateException e = assertThrows(IllegalStateException.class,
				restaurant::getDbBenefitAvailabilityPolicy);
		assertEquals("No benefit availability policy set for restaurant '" + NUMBER + "'",
				e.getMessage());
	}

	@Test
	void setDbPolicyCodeAMapsToAlwaysAvailable() {
		Restaurant restaurant = new Restaurant(NUMBER, NAME);

		restaurant.setDbBenefitAvailabilityPolicy("A");

		assertSame(AlwaysAvailable.INSTANCE, restaurant.getBenefitAvailabilityPolicy());
	}

	@Test
	void setDbPolicyCodeNMapsToNeverAvailable() {
		Restaurant restaurant = new Restaurant(NUMBER, NAME);

		restaurant.setDbBenefitAvailabilityPolicy("N");

		assertSame(NeverAvailable.INSTANCE, restaurant.getBenefitAvailabilityPolicy());
	}

	@Test
	void setDbPolicyCodeUnsupportedFails() {
		Restaurant restaurant = new Restaurant(NUMBER, NAME);

		IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
				() -> restaurant.setDbBenefitAvailabilityPolicy("X"));
		assertEquals("Not a supported policy code X", e.getMessage());
	}

	// --- toString ---

	@Test
	void toStringIncludesNumberNameAndPolicy() {
		Restaurant restaurant = restaurantWith(AlwaysAvailable.INSTANCE);

		String text = restaurant.toString();

		assertTrue(text.contains("Number = '" + NUMBER + "'"));
		assertTrue(text.contains("name = '" + NAME + "'"));
		assertTrue(text.contains("benefitAvailabilityPolicy = " + AlwaysAvailable.INSTANCE));
	}
}
