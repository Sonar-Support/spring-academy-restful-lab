package spring.academy.restful.config.authz;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import spring.academy.restful.accounts.AccountManager;
import spring.academy.restful.rewards.internal.account.Account;

@Component("authz")
public class AccountAuthorization {

    @Autowired
    private AccountManager accountManager;

    public AccountAuthorization(AccountManager accountManager) {
        this.accountManager = accountManager;
    }

    /**
     * Returns true only if the authenticated user is the owner of the account. An unknown account is not owned by
     * anyone, so access is denied.
     */
    public boolean isOwnerOfTheAccount(Long accountId) {
        Account account = accountManager.getAccount(accountId);
        if (account == null) {
            return false;
        }
        String userName = SecurityContextHolder.getContext().getAuthentication().getName();
        return userName.equals(account.getName());
    }

}
