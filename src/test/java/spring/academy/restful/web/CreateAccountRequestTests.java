package spring.academy.restful.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

import com.fasterxml.jackson.databind.ObjectMapper;

import spring.academy.restful.common.money.Percentage;
import spring.academy.restful.rewards.internal.account.Account;
import spring.academy.restful.rewards.internal.account.Beneficiary;
import spring.academy.restful.web.CreateAccountRequest.BeneficiaryRequest;

class CreateAccountRequestTests {

	@Test
	void toAccountCopiesNumberNameAndBeneficiaries() {
		CreateAccountRequest request = new CreateAccountRequest("1234512345", "Mary Jones",
				List.of(new BeneficiaryRequest("Jane Doe", Percentage.oneHundred())));

		Account account = request.toAccount();

		assertEquals("1234512345", account.getNumber());
		assertEquals("Mary Jones", account.getName());
		assertEquals(1, account.getBeneficiaries().size());
		Beneficiary beneficiary = account.getBeneficiary("Jane Doe");
		assertEquals(Percentage.oneHundred(), beneficiary.getAllocationPercentage());
	}

	@Test
	void toAccountWithoutBeneficiariesHasNone() {
		CreateAccountRequest request = new CreateAccountRequest("1234512345", "Mary Jones", null);

		assertTrue(request.toAccount().getBeneficiaries().isEmpty());
	}

	@Test
	void bindsAccountShapedJsonIncludingBeneficiaries() throws Exception {
		// Shape produced by serializing an Account, which is what clients send today.
		String json = """
				{
				  "entityId": null,
				  "number": "1234512345",
				  "name": "Mary Jones",
				  "valid": true,
				  "beneficiaries": [
				    {"entityId": null, "name": "Jane Doe", "allocationPercentage": 1.00, "savings": 0.00}
				  ]
				}
				""";
		ObjectMapper mapper = Jackson2ObjectMapperBuilder.json().build();

		CreateAccountRequest request = mapper.readValue(json, CreateAccountRequest.class);
		Account account = request.toAccount();

		assertEquals("1234512345", account.getNumber());
		assertEquals("Mary Jones", account.getName());
		assertEquals(Percentage.oneHundred(), account.getBeneficiary("Jane Doe").getAllocationPercentage());
	}
}
