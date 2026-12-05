package com.hitorro.conversationtracker.rss;

import com.hitorro.basedms.xml.RssItemInterface;

import java.lang.reflect.Proxy;
import java.util.Date;

/** Minimal RssItemInterface stub: only description and post date are answered. */
final class RssTestItems {
    private RssTestItems() {
    }

    static RssItemInterface item(String description, Date postDate) {
        return (RssItemInterface) Proxy.newProxyInstance(
                RssItemInterface.class.getClassLoader(),
                new Class<?>[]{RssItemInterface.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getDescription":
                            return description;
                        case "getPostDate":
                            return postDate;
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });
    }
}
