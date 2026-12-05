package com.hitorro.conversationtracker.rss;

import org.junit.jupiter.api.Test;

import static com.hitorro.conversationtracker.rss.RssTestItems.item;
import static org.junit.jupiter.api.Assertions.*;

class ContainsFilterTest {

    @Test
    void descriptionContainingBannedTextIsRejected() {
        ContainsFilter f = new ContainsFilter("spam");
        assertFalse(f.test(item("this is spam indeed", null)));
        assertFalse(f.test(item("spam", null)));
    }

    @Test
    void descriptionWithoutBannedTextPasses() {
        assertTrue(new ContainsFilter("spam").test(item("a perfectly fine post", null)));
    }

    @Test
    void nullOrEmptyDescriptionIsRejected() {
        ContainsFilter f = new ContainsFilter("spam");
        assertFalse(f.test(item(null, null)));
        assertFalse(f.test(item("", null)));
    }
}
