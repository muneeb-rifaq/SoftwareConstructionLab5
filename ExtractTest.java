/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.*;

import org.junit.Test;

public class ExtractTest {

    /*
     * Testing strategy for getTimespan:
     *
     *  - number of tweets: 1, >1
     *  - order of timestamps: increasing, decreasing, same timestamp
     *  - ensure returned Timespan covers exactly earliest to latest time
     *
     * Testing strategy for getMentionedUsers:
     *
     *  - tweet count: 0, 1, >1
     *  - mentions: none, single mention, multiple mentions
     *  - case sensitivity: uppercase vs lowercase usernames
     *  - punctuation around @username
     *  - duplicates across tweets
     */

    private static final Instant t1 = Instant.parse("2024-02-10T10:00:00Z");
    private static final Instant t2 = Instant.parse("2024-02-10T12:00:00Z");
    private static final Instant t3 = Instant.parse("2024-02-10T14:00:00Z");

    private static final Tweet tweetA = new Tweet(1, "userA", "No mentions here", t1);
    private static final Tweet tweetB = new Tweet(2, "userB", "Hey @Alice let's meet", t2);
    private static final Tweet tweetC = new Tweet(3, "userC", "Ping @Bob and also @alice!", t3);
    private static final Tweet tweetD = new Tweet(4, "userD", "Multiple mentions: @Tom, @Jerry, and @Spike!", t2);
    private static final Tweet tweetE = new Tweet(5, "userE", "End punctuation test... @John!", t3);

    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // ensure -ea flag enabled
    }

    // --- getTimespan() Tests ---

    @Test
    public void testGetTimespanSingleTweet() {
        Timespan ts = Extract.getTimespan(Arrays.asList(tweetA));
        assertEquals("start and end should match for single tweet", t1, ts.getStart());
        assertEquals("start and end should match for single tweet", t1, ts.getEnd());
    }

    @Test
    public void testGetTimespanMultipleTweetsOutOfOrder() {
        Timespan ts = Extract.getTimespan(Arrays.asList(tweetC, tweetA, tweetB));
        assertEquals("expected earliest time", t1, ts.getStart());
        assertEquals("expected latest time", t3, ts.getEnd());
    }

    @Test
    public void testGetTimespanSameTimestamp() {
        Tweet tw1 = new Tweet(10, "user", "same time", t2);
        Tweet tw2 = new Tweet(11, "user", "also same time", t2);
        Timespan ts = Extract.getTimespan(Arrays.asList(tw1, tw2));
        assertEquals("expected same start", t2, ts.getStart());
        assertEquals("expected same end", t2, ts.getEnd());
    }

    // --- getMentionedUsers() Tests ---

    @Test
    public void testGetMentionedUsersEmptyList() {
        Set<String> result = Extract.getMentionedUsers(Collections.emptyList());
        assertTrue("expected empty set for no tweets", result.isEmpty());
    }

    @Test
    public void testGetMentionedUsersNoMentions() {
        Set<String> result = Extract.getMentionedUsers(Arrays.asList(tweetA));
        assertTrue("expected no mentions", result.isEmpty());
    }

    @Test
    public void testGetMentionedUsersSingleMention() {
        Set<String> result = Extract.getMentionedUsers(Arrays.asList(tweetB));
        assertTrue("should contain 'alice'", result.contains("alice"));
        assertEquals("only one mention expected", 1, result.size());
    }

    @Test
    public void testGetMentionedUsersMultipleMentionsAndCaseInsensitive() {
        Set<String> result = Extract.getMentionedUsers(Arrays.asList(tweetB, tweetC));
        assertTrue("expected 'alice'", result.contains("alice"));
        assertTrue("expected 'bob'", result.contains("bob"));
        assertEquals("expected 2 unique mentions", 2, result.size());
    }

    @Test
    public void testGetMentionedUsersDuplicateMentions() {
        Tweet dup = new Tweet(6, "userX", "@Alice again @alice @ALICE", t3);
        Set<String> result = Extract.getMentionedUsers(Arrays.asList(dup));
        assertEquals("duplicates should be merged", 1, result.size());
        assertTrue("expected lowercase 'alice'", result.contains("alice"));
    }

    @Test
    public void testGetMentionedUsersWithPunctuation() {
        Set<String> result = Extract.getMentionedUsers(Arrays.asList(tweetE));
        assertTrue("mention with punctuation should count", result.contains("john"));
    }

    @Test
    public void testGetMentionedUsersMultipleNamesSameTweet() {
        Set<String> result = Extract.getMentionedUsers(Arrays.asList(tweetD));
        assertTrue("expected 'tom'", result.contains("tom"));
        assertTrue("expected 'jerry'", result.contains("jerry"));
        assertTrue("expected 'spike'", result.contains("spike"));
        assertEquals("3 unique mentions expected", 3, result.size());
    }
}
