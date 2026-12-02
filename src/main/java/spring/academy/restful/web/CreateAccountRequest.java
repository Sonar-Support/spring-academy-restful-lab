package spring.academy.restful.web;

import spring.academy.restful.common.money.Percentage;
import spring.academy.restful.rewards.internal.account.Account;

import java.util.List;

/**
 * Request body for creating an account. A plain DTO, so that clients bind to
 * this type rather than directly to the persistent {@link Account} entity.
 */
public record CreateAccountRequest(String number, String name, List<BeneficiaryRequest> beneficiaries) {

    /**
     * A beneficiary to add to the new account, with its allocation percentage.
     */
    public record BeneficiaryRequest(String name, Percentage allocationPercentage) {
    }

    /**
     * Builds the account described by this request, including its beneficiaries.
     */
    public Account toAccount() {
        Account account = new Account(number, name);
        if (beneficiaries != null) {
            for (BeneficiaryRequest beneficiary : beneficiaries) {
                account.addBeneficiary(beneficiary.name(), beneficiary.allocationPercentage());
            }
        }
        return account;
    }
}
