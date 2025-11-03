package b_Money;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class AccountTest {
	Currency SEK, DKK;
	Bank Nordea;
	Bank DanskeBank;
	Bank SweBank;
	Account testAccount;
	
	@Before
	public void setUp() throws Exception {
		SEK = new Currency("SEK", 0.15);
		SweBank = new Bank("SweBank", SEK);
		SweBank.openAccount("Alice");
		testAccount = new Account("Hans", SEK);
		testAccount.deposit(new Money(10000000, SEK));

		SweBank.deposit("Alice", new Money(1000000, SEK));
	}
	
	/** Test add and remove of timed payments */
	@Test
	public void testAddRemoveTimedPayment() {
		assertFalse(testAccount.timedPaymentExists("pay1"));

		testAccount.addTimedPayment("pay1", 10, 5, new Money(10000, SEK), SweBank, "Alice");
		assertTrue(testAccount.timedPaymentExists("pay1"));

		testAccount.removeTimedPayment("pay1");
		assertFalse(testAccount.timedPaymentExists("pay1"));
	}
	
	/** Test that timed payments trigger properly on tick() */
	@Test
	public void testTimedPayment() throws AccountDoesNotExistException {
		// Add a timed payment (interval = 2, next = 1)
		testAccount.addTimedPayment("p1", 2, 1, new Money(500000, SEK), SweBank, "Alice");
		int initialHans = testAccount.getBalance().getAmount();
		int initialAlice = SweBank.getBalance("Alice");

		// First tick: next decreases to 0 (no transfer yet)
		testAccount.tick();
		assertEquals((int)initialHans,(int) testAccount.getBalance().getAmount());
		assertEquals((int) initialAlice,(int) SweBank.getBalance("Alice"));

		// Second tick: next == 0 → triggers transfer
		testAccount.tick();
		assertEquals((int) initialHans - 500000, (int) testAccount.getBalance().getAmount());
		assertEquals((int) initialAlice + 500000, (int) SweBank.getBalance("Alice"));
	}

	/** Test deposit() and withdraw() logic */
	@Test
	public void testAddWithdraw() {
		int initialBalance = testAccount.getBalance().getAmount();
		
		testAccount.deposit(new Money(50000, SEK)); // +500 SEK
		assertEquals(initialBalance + 50000, testAccount.getBalance().getAmount().intValue());

		testAccount.withdraw(new Money(10000, SEK)); // -100 SEK
		assertEquals(initialBalance + 40000, testAccount.getBalance().getAmount().intValue());
	}
	
	/** Test getBalance() returns correct value */
	@Test
	public void testGetBalance() {
		assertEquals(Integer.valueOf(10000000), testAccount.getBalance().getAmount());
		assertEquals("SEK", testAccount.getBalance().getCurrency().getName());
	}
}
