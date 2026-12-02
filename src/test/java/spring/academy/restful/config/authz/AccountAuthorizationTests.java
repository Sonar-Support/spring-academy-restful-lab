package spring.academy.restful.config.authz;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import spring.academy.restful.accounts.AccountManager;
import spring.academy.restful.rewards.internal.account.Account;

@ExtendWith(MockitoExtension.class)
class AccountAuthorizationTests {

	private static final Long ACCOUNT_ID = 1L;

	@Mock
	private AccountManager accountManager;

	private AccountAuthorization authorization;

	@BeforeEach
	void setUp() {
		authorization = new AccountAuthorization(accountManager);
	}

	@AfterEach
	void clearSecurityContext() {
		SecurityContextHolder.clearContext();
	}

	private void authenticateAs(String userName) {
		SecurityContextHolder.getContext()
				.setAuthentication(new TestingAuthenticationToken(userName, null));
	}

	@Test
	void unknownAccountIsNotOwnedByAnyone() {
		when(accountManager.getAccount(ACCOUNT_ID)).thenReturn(null);
		authenticateAs("johndoe");

		assertThat(authorization.isOwnerOfTheAccount(ACCOUNT_ID)).isFalse();
	}

	@Test
	void ownerOfTheAccountIsAuthorized() {
		when(accountManager.getAccount(ACCOUNT_ID)).thenReturn(new Account("123456789", "johndoe"));
		authenticateAs("johndoe");

		assertThat(authorization.isOwnerOfTheAccount(ACCOUNT_ID)).isTrue();
	}

	@Test
	void otherUserIsNotAuthorized() {
		when(accountManager.getAccount(ACCOUNT_ID)).thenReturn(new Account("123456789", "johndoe"));
		authenticateAs("janedoe");

		assertThat(authorization.isOwnerOfTheAccount(ACCOUNT_ID)).isFalse();
	}
}
