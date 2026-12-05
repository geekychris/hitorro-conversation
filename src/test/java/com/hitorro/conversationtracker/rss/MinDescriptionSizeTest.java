package com.hitorro.conversationtracker.rss;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static com.hitorro.conversationtracker.rss.RssTestItems.item;
import static org.junit.jupiter.api.Assertions.*;

class MinDescriptionSizeTest {

    private static MinDescriptionSize withMin(int n) throws Exception {
        MinDescriptionSize f = new MinDescriptionSize();
        assertTrue(f.initFromMap(JsonMapper.builder().build().readTree("{\"minlength\": " + n + "}")));
        return f;
    }

    @Test
    void nullAndEmptyAreRejected() throws Exception {
        MinDescriptionSize f = withMin(5);
        assertFalse(f.test(item(null, null)));
        assertFalse(f.test(item("", null)));
    }

    @Test
    void shortRejectedAtOrAboveMinAccepted() throws Exception {
        MinDescriptionSize f = withMin(5);
        assertFalse(f.test(item("abcd", null)));
        assertTrue(f.test(item("abcde", null)));
        assertTrue(f.test(item("abcdefgh", null)));
    }

    @Test
    void defaultMinimumIs200WhenNotInitialised() {
        MinDescriptionSize f = new MinDescriptionSize();
        assertFalse(f.test(item("x".repeat(199), null)));
        assertTrue(f.test(item("x".repeat(200), null)));
    }
}
