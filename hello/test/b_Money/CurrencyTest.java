package b_Money;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

public class CurrencyTest {
	Currency SEK, DKK, NOK, EUR;
	
	@Before
	public void setUp() throws Exception {
		/* Setup currencies with exchange rates */
		SEK = new Currency("SEK", 0.15);
		DKK = new Currency("DKK", 0.20);
		EUR = new Currency("EUR", 1.5);
	}

	@Test
	public void testGetName() {
		assertEquals("SEK", SEK.getName());
		assertEquals("DKK", DKK.getName());
		assertEquals("EUR", EUR.getName());
	}
	
	@Test
	public void testGetRate() {
		assertEquals(0.15, SEK.getRate(), 0.00001);
		assertEquals(0.20, DKK.getRate(), 0.00001);
		assertEquals(1.5, EUR.getRate(), 0.00001);
	}
	
	@Test
	public void testSetRate() {
		SEK.setRate(0.10);
		assertEquals(0.10, SEK.getRate(), 0.00001);
		
		DKK.setRate(0.25);
		assertEquals(0.25, DKK.getRate(), 0.00001);
	}
	
	@Test
	public void testGlobalValue() {
		// universalValue = amount * rate
		assertEquals(Integer.valueOf((int)(10000 * 0.15)), SEK.universalValue(10000));
		assertEquals(Integer.valueOf((int)(10000 * 0.20)), DKK.universalValue(10000));
		assertEquals(Integer.valueOf((int)(10000 * 1.5)), EUR.universalValue(10000));
	}
	
	@Test
	public void testValueInThisCurrency() {
		
		// Convert 100 EUR → SEK
		// Step 1: EUR universal = 100 * 1.5 = 150
		// Step 2: SEK = 150 / 0.15 = 1000
		int amountInEUR = 10000; // 100 EUR
		int expectedSEK = (int)((amountInEUR * EUR.getRate()) / SEK.getRate());
		assertEquals(Integer.valueOf(expectedSEK), SEK.valueInThisCurrency(amountInEUR, EUR));

		// Convert 100 SEK → DKK
		int amountInSEK = 10000; // 100 SEK
		int expectedDKK = (int)((amountInSEK * SEK.getRate()) / DKK.getRate());
		assertEquals(Integer.valueOf(expectedDKK), DKK.valueInThisCurrency(amountInSEK, SEK));

		// Convert 0 SEK → EUR
		assertEquals(Integer.valueOf(0), EUR.valueInThisCurrency(0, SEK));
	}

}
