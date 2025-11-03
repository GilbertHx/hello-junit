package b_Money;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

public class BankTest {
	Currency SEK, DKK;
	Bank SweBank, Nordea, DanskeBank;
	
	@Before
	public void setUp() throws Exception {
		DKK = new Currency("DKK", 0.20);
		SEK = new Currency("SEK", 0.15);
		SweBank = new Bank("SweBank", SEK);
		Nordea = new Bank("Nordea", SEK);
		DanskeBank = new Bank("DanskeBank", DKK);
		SweBank.openAccount("Ulrika");
		SweBank.openAccount("Bob");
		Nordea.openAccount("Bob");
		DanskeBank.openAccount("Gertrud");
	}
	
	/** Test bank name getter */
	@Test
	public void testGetName() {
		assertEquals("SweBank", SweBank.getName());
		assertEquals("Nordea", Nordea.getName());
		assertEquals("DanskeBank", DanskeBank.getName());
	}

	/** Test currency getter */
	@Test
	public void testGetCurrency() {
		assertEquals(SEK, SweBank.getCurrency());
		assertEquals(DKK, DanskeBank.getCurrency());
	}

	/** Test opening a new account and duplicate account error */
	@Test
	public void testOpenAccount() throws AccountExistsException, AccountDoesNotExistException {
		// Should open a new account successfully
		SweBank.openAccount("Anna");
		assertEquals(0, (int) SweBank.getBalance("Anna"));

		// Should throw when opening duplicate account
		try {
			SweBank.openAccount("Anna");
			fail("Expected AccountExistsException");
		} catch (AccountExistsException e) {
			// expected
		}
	}

	/** Test deposit functionality */
	@Test
	public void testDeposit() throws AccountDoesNotExistException {
		SweBank.deposit("Bob", new Money(10000, SEK)); // 100.00 SEK
		assertEquals(10000, (int) SweBank.getBalance("Bob"));
	}

	/** Test withdrawal functionality */
	@Test
	public void testWithdraw() throws AccountDoesNotExistException {
		SweBank.deposit("Ulrika", new Money(50000, SEK)); 
		SweBank.withdraw("Ulrika", new Money(20000, SEK)); 
		assertEquals(30000, (int) SweBank.getBalance("Ulrika"));
	}
	
	/** Test getBalance returns correct balance */
	@Test
	public void testGetBalance() throws AccountDoesNotExistException {
		SweBank.deposit("Bob", new Money(15000, SEK)); // 150.00 SEK
		assertEquals(15000, (int) SweBank.getBalance("Bob"));
	}

	/** Test transferring money between banks */
	@Test
	public void testTransfer() throws AccountDoesNotExistException {
		// Deposit initial balance
		SweBank.deposit("Bob", new Money(100000, SEK)); // 1000.00 SEK
		Nordea.deposit("Bob", new Money(50000, SEK));   // 500.00 SEK

		// Transfer 20.00 SEK (2000 units) from SweBank Bob to Nordea Bob
		SweBank.transfer("Bob", Nordea, "Bob", new Money(2000, SEK));

		assertEquals("SweBank Bob should have 98000 left", 98000, (int) SweBank.getBalance("Bob"));
		assertEquals("Nordea Bob should have 52000 now", 52000, (int) Nordea.getBalance("Bob"));
	}

	/** Test timed payments */
	@Test
	public void testTimedPayment() throws AccountDoesNotExistException {
		SweBank.deposit("Bob", new Money(100000, SEK));   // Bob: 1000.00 SEK

	    SweBank.deposit("Ulrika", new Money(50000, SEK)); // Ulrika: 500.00 SEK

	    SweBank.addTimedPayment("Bob", "TP1", 2, 0, new Money(1000, SEK), SweBank, "Ulrika");


	    int bobStart = SweBank.getBalance("Bob");
	    int ulrikaStart = SweBank.getBalance("Ulrika");

	    SweBank.tick();

	    assertEquals(bobStart - 1000, (int) SweBank.getBalance("Bob"));
	    assertEquals(ulrikaStart + 1000, (int) SweBank.getBalance("Ulrika"));

	    
	    SweBank.removeTimedPayment("Bob", "TP1");
	    SweBank.tick();
	    SweBank.tick();

	    assertEquals(bobStart - 1000, (int) SweBank.getBalance("Bob"));
	    assertEquals(ulrikaStart + 1000, (int) SweBank.getBalance("Ulrika"));
	}
}
