package spring.academy.restful.rewards.internal.restaurant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import spring.academy.restful.rewards.internal.account.Account;

class RestaurantTest {

	@Test
	void persistingRestaurantWithoutPolicyFailsWithClearMessage() {
		Restaurant restaurant = new Restaurant("1234567890", "No Policy Grill");

		IllegalStateException e = assertThrows(IllegalStateException.class,
				restaurant::getDbBenefitAvailabilityPolicy);
		assertEquals("No benefit availability policy set for restaurant '1234567890'",
				e.getMessage());
	}

	@Test
	void calculatingBenefitWithoutPolicyFailsWithClearMessage() {
		Restaurant restaurant = new Restaurant("1234567890", "No Policy Grill");

		IllegalStateException e = assertThrows(IllegalStateException.class,
				() -> restaurant.calculateBenefitFor((Account) null, null));
		assertEquals("No benefit availability policy set for restaurant '1234567890'",
				e.getMessage());
	}
}
