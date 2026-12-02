package com.openlycatholic.app.churches;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ParishSearchMatcherTest {

    @Test
    public void matchesSaintWithEitherSpellingAndOptionalPeriod() {
        assertTrue(ParishSearchMatcher.matches("Saint Mary's", "St. Mary's Church"));
        assertTrue(ParishSearchMatcher.matches("St Mary's", "Saint Mary's Church"));
        assertTrue(ParishSearchMatcher.matches("St. Mary's", "Saint Mary's Church"));
    }

    @Test
    public void keepsMatchingOtherParishDetails() {
        assertTrue(ParishSearchMatcher.matches("st joseph", "St. Joseph Parish"));
        assertTrue(ParishSearchMatcher.matches("Springfield", null, "Springfield"));
        assertFalse(ParishSearchMatcher.matches("St. Mary's", "St. Joseph Parish"));
    }

    @Test
    public void emptyQueryMatchesAllParishes() {
        assertTrue(ParishSearchMatcher.matches("", "St. Mary's Church"));
    }
}
