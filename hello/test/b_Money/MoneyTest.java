package b_Money;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

public class MoneyTest {
	Currency SEK, DKK, NOK, EUR;
	Money SEK100, EUR10, SEK200, EUR20, SEK0, EUR0, SEKn100;
	
	@Before
	public void setUp() throws Exception {
		SEK = new Currency("SEK", 0.15);
		DKK = new Currency("DKK", 0.20);
		EUR = new Currency("EUR", 1.5);
		SEK100 = new Money(10000, SEK);
		EUR10 = new Money(1000, EUR);
		SEK200 = new Money(20000, SEK);
		EUR20 = new Money(2000, EUR);
		SEK0 = new Money(0, SEK);
		EUR0 = new Money(0, EUR);
		SEKn100 = new Money(-10000, SEK);
	}

	@Test
	public void testGetAmount() {
		assertEquals(Integer.valueOf(10000), SEK100.getAmount());
		assertEquals(Integer.valueOf(1000), EUR10.getAmount());
		assertEquals(Integer.valueOf(-10000), SEKn100.getAmount());
	}

	@Test
	public void testGetCurrency() {
		assertEquals(SEK, SEK100.getCurrency());
		assertEquals(EUR, EUR10.getCurrency());
	}

	@Test
	public void testToString() {
		assertEquals("100.00 SEK", SEK100.toString());
		assertEquals("-100.00 SEK", SEKn100.toString());
		assertEquals("10.00 EUR", EUR10.toString());
	}

	@Test
	public void testGlobalValue() {
		// SEK: 0.15, EUR: 1.5
		assertEquals((int)(10000 * 0.15), (int)SEK100.universalValue());
		assertEquals((int)(1000 * 1.5), (int)EUR10.universalValue());
	}

	@Test
	public void testEqualsMoney() {
		// 100 SEK = 10 EUR (since 100*0.15 = 10*1.5)
		assertTrue(SEK100.equals(EUR10));
		assertFalse(SEK100.equals(SEK200));
		assertTrue(SEK0.equals(EUR0));
	}

	@Test
	public void testAdd() {
		// 100 SEK + 10 EUR = 200 SEK (equal in value)
		Money sum = SEK100.add(EUR10);
		assertEquals(20000, (int)sum.getAmount()); // 200 SEK
		assertEquals(SEK, sum.getCurrency());
	}

	@Test
	public void testSub() {
		// 200 SEK - 10 EUR = 100 SEK
		Money result = SEK200.sub(EUR10);
		assertEquals(10000, (int)result.getAmount());
		assertEquals(SEK, result.getCurrency());
	}

	@Test
	public void testIsZero() {
		assertTrue(SEK0.isZero());
		assertTrue(EUR0.isZero());
		assertFalse(SEK100.isZero());
		assertFalse(SEKn100.isZero());
	}

	@Test
	public void testNegate() {
	    assertEquals(SEKn100.getAmount(), SEK100.negate().getAmount());
	    assertEquals(SEK100.negate().getAmount(), SEKn100.getAmount());
		
	}

	@Test
	public void testCompareTo() {
		// 100 SEK == 10 EUR
		assertEquals(0, SEK100.compareTo(EUR10));

		// 200 SEK > 10 EUR
		assertTrue(SEK200.compareTo(EUR10) > 0);

		// -100 SEK < 10 EUR
		assertTrue(SEKn100.compareTo(EUR10) < 0);

	}
}
