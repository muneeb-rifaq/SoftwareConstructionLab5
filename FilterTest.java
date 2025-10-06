/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.*;

import org.junit.Test;

public class FilterTest {

    /*
     * Testing strategy for writtenBy:
     *  - tweets list size: 0, 1, >1
     *  - username: matches (same case), matches (different case), no match
     *
     * Testing strategy for inTimespan:
     *  - number of tweets: 0, 1, >1
     *  - tweet time: before, within, after range
     *  - boundaries: exactly at start/end should be included
     *
     * Testing strategy for containing:
     *  - number of tweets: 0, 1, >1
     *  - words list: 0, 1, >1
     *  - matches: exact word, case-insensitive, none
     *  - word boundaries: word appears at start/middle/end
     *  - punctuation around word
     */

    private static final Instant t1 = Instant.parse("2024-02-10T09:00:00Z");
    private static final Instant t2 = Instant.parse("2024-02-10T10:00:00Z");
    private static final Instant t3 = Instant.parse("2024-02-10T11:00:00Z");

    private static final Tweet tw1 = new Tweet(1, "alice", "First tweet with no keyword", t1);
    private static final Tweet tw2 = new Tweet(2, "bob", "Keyword appears once here", t2);
    private static final Tweet tw3 = new Tweet(3, "ALICE", "Another keyword mention!", t3);
    private static final Tweet tw4 = new Tweet(4, "carol", "talk about projects and meetings", t3);

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // ensure assertions are enabled
    }

    // --- writtenBy() Tests ---

    @Test
    public void testWrittenByNoTweets() {
        List<Tweet> result = Filter.writtenBy(Collections.emptyList(), "alice");
        assertTrue("expected empty list for no tweets", result.isEmpty());
    }

    @Test
    public void testWrittenByCaseInsensitiveMatch() {
        List<Tweet> result = Filter.writtenBy(Arrays.asList(tw1, tw2, tw3), "alice");
        assertEquals("expected 2 tweets from alice", 2, result.size());
        assertTrue("should contain both alice tweets", result.containsAll(Arrays.asList(tw1, tw3)));
    }

    @Test
    public void testWrittenByNoMatch() {
        List<Tweet> result = Filter.writtenBy(Arrays.asList(tw1, tw2), "charlie");
        assertTrue("expected no tweets from unknown user", result.isEmpty());
    }

    // --- inTimespan() Tests ---

    @Test
    public void testInTimespanAllTweetsInside() {
        Timespan range = new Timespan(Instant.parse("2024-02-10T08:00:00Z"),
                                      Instant.parse("2024-02-10T12:00:00Z"));
        List<Tweet> result = Filter.inTimespan(Arrays.asList(tw1, tw2, tw3), range);
        assertEquals("all tweets should be included", 3, result.size());
    }

    @Test
    public void testInTimespanTweetsAtBoundaries() {
        Timespan range = new Timespan(t1, t3);
        List<Tweet> result = Filter.inTimespan(Arrays.asList(tw1, tw2, tw3), range);
        assertTrue("tweets exactly on boundaries should be included", result.containsAll(Arrays.asList(tw1, tw3)));
    }

    @Test
    public void testInTimespanNoTweetsInRange() {
        Timespan range = new Timespan(Instant.parse("2024-02-09T00:00:00Z"),
                                      Instant.parse("2024-02-09T23:00:00Z"));
        List<Tweet> result = Filter.inTimespan(Arrays.asList(tw1, tw2, tw3), range);
        assertTrue("expected empty list when no tweet in range", result.isEmpty());
    }

    // --- containing() Tests ---

    @Test
    public void testContainingEmptyWordList() {
        List<Tweet> result = Filter.containing(Arrays.asList(tw1, tw2), Collections.emptyList());
        assertTrue("expected empty list when no search words", result.isEmpty());
    }

    @Test
    public void testContainingSingleWordMatch() {
        List<Tweet> result = Filter.containing(Arrays.asList(tw1, tw2, tw3), Arrays.asList("keyword"));
        assertTrue("expected matches for tweets containing 'keyword'", result.containsAll(Arrays.asList(tw2, tw3)));
        assertEquals("expected 2 matches", 2, result.size());
    }

    @Test
    public void testContainingWordAtSentenceEnd() {
        Tweet t = new Tweet(10, "user", "We should talk.", t1);
        List<Tweet> result = Filter.containing(Arrays.asList(t), Arrays.asList("talk"));
        assertEquals("should match word at end with punctuation", 1, result.size());
    }

    @Test
    public void testContainingCaseInsensitive() {
        Tweet t = new Tweet(11, "user", "Talking about TALK sessions", t2);
        List<Tweet> result = Filter.containing(Arrays.asList(t), Arrays.asList("talk"));
        assertEquals("case-insensitive match expected", 1, result.size());
    }

    @Test
    public void testContainingNoMatch() {
        List<Tweet> result = Filter.containing(Arrays.asList(tw1, tw4), Arrays.asList("banana"));
        assertTrue("no tweets contain the word", result.isEmpty());
    }

    @Test
    public void testContainingMultipleWords() {
        List<Tweet> result = Filter.containing(Arrays.asList(tw1, tw2, tw4),
                Arrays.asList("projects", "keyword"));
        assertTrue("should match tweets with either word", result.containsAll(Arrays.asList(tw2, tw4)));
        assertEquals("expected 2 tweets matching", 2, result.size());
    }
}
