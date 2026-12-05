package com.hitorro.conversationtracker.rss;

import org.junit.jupiter.api.Test;

import java.util.Date;

import static com.hitorro.conversationtracker.rss.RssTestItems.item;
import static org.junit.jupiter.api.Assertions.*;

class MinDateSizeTest {
    private static final long DAY = 24L * 60 * 60 * 1000;

    private static Date daysAgo(int d) {
        return new Date(System.currentTimeMillis() - d * DAY);
    }

    @Test
    void nullPostDateIsRejected() {
        assertFalse(new MinDateSize(7).test(item("x", null)));
    }

    @Test
    void recentDateAccepted() {
        assertTrue(new MinDateSize(7).test(item("x", daysAgo(1))));
    }

    @Test
    void dateOlderThanWindowRejected() {
        assertFalse(new MinDateSize(7).test(item("x", daysAgo(30))));
    }
}
