package spring.academy.restful.accounts.internal;

import spring.academy.restful.common.money.Percentage;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import spring.academy.restful.rewards.internal.account.Account;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

/**
 * An account manager that uses JPA to find accounts.
 */
@Repository
public class JpaAccountManager extends AbstractAccountManager {

	private EntityManager entityManager;

	/**
	 * Creates a new JPA account manager.
	 * <p>
	 * Its entityManager will be set automatically by
	 * {@link #setEntityManager(EntityManager)}.
	 */
	public JpaAccountManager() {
		// No state to initialize here: the entity manager is injected by the container.
	}

	@PersistenceContext
	public void setEntityManager(EntityManager entityManager) {
		this.entityManager = entityManager;
	}

	@Override
	@Transactional(readOnly = true)
	@SuppressWarnings("unchecked")
	public List<Account> getAllAccounts() {
		List<Account> l = entityManager.createQuery("select a from Account a LEFT JOIN FETCH a.beneficiaries")
				.getResultList();

		// Use of "JOIN FETCH" produces duplicate accounts, and DISTINCT does
		// not address this. So we have to filter it manually.
		List<Account> result = new ArrayList<Account>();

		for (Account a : l) {
			if (!result.contains(a))
				result.add(a);
		}

		return result;
	}

	@Override
	@Transactional(readOnly = true)
	public Account getAccount(Long id) {
		return findAccount(id);
	}

	@Override
	@Transactional
	public Account save(Account account) {
		entityManager.persist(account);
		return account;
	}

	@Override
	@Transactional
	public Account update(Account account) {
		return entityManager.merge(account);
	}

	@Override
	@Transactional
	public void updateBeneficiaryAllocationPercentages(Long accountId, Map<String, Percentage> allocationPercentages) {
		applyAllocationPercentages(requireAccount(accountId), allocationPercentages);
	}

	@Override
	@Transactional
	public void addBeneficiary(Long accountId, String beneficiaryName) {
		requireAccount(accountId).addBeneficiary(beneficiaryName, Percentage.zero());
	}

	@Override
	@Transactional
	public void removeBeneficiary(Long accountId, String beneficiaryName,
			Map<String, Percentage> allocationPercentages) {
		Account account = requireAccount(accountId);
		account.removeBeneficiary(beneficiaryName);

		if (allocationPercentages != null)
			applyAllocationPercentages(account, allocationPercentages);
	}

	@Override
	@Transactional
	public void removeAccount(Long accountId) {
		entityManager.remove(requireAccount(accountId));
	}

	/**
	 * Loads an account with its beneficiaries, or returns null if there is no such account.
	 */
	private Account findAccount(Long id) {
		Account account = entityManager.find(Account.class, id);

		if (account != null) {
			// Force beneficiaries to load too - avoid Hibernate lazy loading error
			Hibernate.initialize(account.getBeneficiaries());
		}

		return account;
	}

	/**
	 * Loads an account with its beneficiaries, throwing an IllegalArgumentException (mapped to 404 by the
	 * controller) if there is no such account.
	 */
	private Account requireAccount(Long id) {
		Account account = findAccount(id);
		if (account == null) {
			throw new IllegalArgumentException("No such account with id " + id);
		}
		return account;
	}

	private void applyAllocationPercentages(Account account, Map<String, Percentage> allocationPercentages) {
		for (Entry<String, Percentage> entry : allocationPercentages.entrySet()) {
			account.getBeneficiary(entry.getKey()).setAllocationPercentage(entry.getValue());
		}
	}

}
