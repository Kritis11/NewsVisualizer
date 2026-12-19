package com.newsvisualizer;

import com.newsvisualizer.model.NewsArticle;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class NewsArticleTest {
    @Test
    void parsesRssRfc1123PublicationDate() {
        NewsArticle article = new NewsArticle();

        article.setPublishedAt("Wed, 21 Oct 2015 07:28:00 GMT");

        LocalDateTime expected = ZonedDateTime.parse(
            "Wed, 21 Oct 2015 07:28:00 GMT", DateTimeFormatter.RFC_1123_DATE_TIME)
            .withZoneSameInstant(ZoneId.systemDefault())
            .toLocalDateTime();
        assertEquals(expected, article.getPublishedAt());
    }

    @Test
    void leavesUnparseablePublicationDateUnknown() {
        NewsArticle article = new NewsArticle();

        article.setPublishedAt("not a publication date");

        assertNull(article.getPublishedAt());
    }
}
