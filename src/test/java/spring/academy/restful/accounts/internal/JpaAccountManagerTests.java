package spring.academy.restful.accounts.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import spring.academy.restful.common.money.Percentage;
import spring.academy.restful.rewards.internal.account.Account;
import spring.academy.restful.rewards.internal.account.Beneficiary;

@ExtendWith(MockitoExtension.class)
class JpaAccountManagerTests {

	private static final Long UNKNOWN_ID = 99L;
	private static final Long ACCOUNT_ID = 1L;

	@Mock
	private EntityManager entityManager;

	@Mock
	private Query query;

	private JpaAccountManager accountManager;

	@BeforeEach
	void setUp() {
		accountManager = new JpaAccountManager();
		accountManager.setEntityManager(entityManager);
	}

	private Account accountWithBeneficiary(String name) {
		Account account = new Account("123456789", "johndoe");
		account.addBeneficiary(name, Percentage.zero());
		return account;
	}

	@Test
	void getAllAccountsRemovesDuplicatesFromTheJoinFetchResult() {
		Account alice = accountWithBeneficiary("Alice");
		Account bob = new Account("987654321", "janedoe");
		when(entityManager.createQuery(anyString())).thenReturn(query);
		when(query.getResultList()).thenReturn(List.of(alice, alice, bob));

		assertThat(accountManager.getAllAccounts()).containsExactly(alice, bob);
	}

	@Test
	void getAccountReturnsNullWhenAccountDoesNotExist() {
		when(entityManager.find(Account.class, UNKNOWN_ID)).thenReturn(null);

		assertThat(accountManager.getAccount(UNKNOWN_ID)).isNull();
	}

	@Test
	void getAccountReturnsTheAccount() {
		Account account = accountWithBeneficiary("Alice");
		when(entityManager.find(Account.class, ACCOUNT_ID)).thenReturn(account);

		assertThat(accountManager.getAccount(ACCOUNT_ID)).isSameAs(account);
	}

	@Test
	void updateReturnsTheMergedAccount() {
		Account account = accountWithBeneficiary("Alice");
		Account merged = new Account("123456789", "johndoe");
		when(entityManager.merge(account)).thenReturn(merged);

		assertThat(accountManager.update(account)).isSameAs(merged);
	}

	@Test
	void removeAccountRemovesTheAccount() {
		Account account = accountWithBeneficiary("Alice");
		when(entityManager.find(Account.class, ACCOUNT_ID)).thenReturn(account);

		accountManager.removeAccount(ACCOUNT_ID);

		verify(entityManager).remove(account);
	}

	@Test
	void removeAccountFailsForUnknownAccount() {
		when(entityManager.find(Account.class, UNKNOWN_ID)).thenReturn(null);

		assertThatThrownBy(() -> accountManager.removeAccount(UNKNOWN_ID))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("No such account with id " + UNKNOWN_ID);
		verify(entityManager, never()).remove(any());
	}

	@Test
	void addBeneficiaryAddsToTheAccount() {
		Account account = new Account("123456789", "johndoe");
		when(entityManager.find(Account.class, ACCOUNT_ID)).thenReturn(account);

		accountManager.addBeneficiary(ACCOUNT_ID, "Bob");

		assertThat(account.getBeneficiaries()).extracting(Beneficiary::getName).containsExactly("Bob");
	}

	@Test
	void addBeneficiaryFailsForUnknownAccount() {
		when(entityManager.find(Account.class, UNKNOWN_ID)).thenReturn(null);

		assertThatThrownBy(() -> accountManager.addBeneficiary(UNKNOWN_ID, "Bob"))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("No such account with id " + UNKNOWN_ID);
	}

	@Test
	void updateAllocationPercentagesSetsThePercentages() {
		Account account = accountWithBeneficiary("Alice");
		when(entityManager.find(Account.class, ACCOUNT_ID)).thenReturn(account);

		accountManager.updateBeneficiaryAllocationPercentages(ACCOUNT_ID, Map.of("Alice", Percentage.oneHundred()));

		assertThat(account.getBeneficiary("Alice").getAllocationPercentage()).isEqualTo(Percentage.oneHundred());
	}

	@Test
	void updateAllocationPercentagesFailsForUnknownAccount() {
		when(entityManager.find(Account.class, UNKNOWN_ID)).thenReturn(null);

		Map<String, Percentage> percentages = Map.of("Alice", Percentage.oneHundred());

		assertThatThrownBy(() -> accountManager.updateBeneficiaryAllocationPercentages(UNKNOWN_ID, percentages))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("No such account with id " + UNKNOWN_ID);
	}

	@Test
	void removeBeneficiaryWithoutPercentagesOnlyRemovesTheBeneficiary() {
		Account account = accountWithBeneficiary("Alice");
		when(entityManager.find(Account.class, ACCOUNT_ID)).thenReturn(account);

		accountManager.removeBeneficiary(ACCOUNT_ID, "Alice", null);

		assertThat(account.getBeneficiaries()).isEmpty();
	}

	@Test
	void removeBeneficiaryWithPercentagesUpdatesTheRemainingBeneficiaries() {
		Account account = accountWithBeneficiary("Alice");
		account.addBeneficiary("Bob", Percentage.zero());
		when(entityManager.find(Account.class, ACCOUNT_ID)).thenReturn(account);

		accountManager.removeBeneficiary(ACCOUNT_ID, "Alice", Map.of("Bob", Percentage.oneHundred()));

		assertThat(account.getBeneficiaries()).extracting(Beneficiary::getName).containsExactly("Bob");
		assertThat(account.getBeneficiary("Bob").getAllocationPercentage()).isEqualTo(Percentage.oneHundred());
	}

	@Test
	void removeBeneficiaryFailsForUnknownAccount() {
		when(entityManager.find(Account.class, UNKNOWN_ID)).thenReturn(null);

		assertThatThrownBy(() -> accountManager.removeBeneficiary(UNKNOWN_ID, "Alice", null))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("No such account with id " + UNKNOWN_ID);
	}
}
