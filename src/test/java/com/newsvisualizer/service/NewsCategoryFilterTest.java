package com.newsvisualizer.service;

import com.newsvisualizer.model.NewsArticle;
import com.newsvisualizer.model.NewsResponse;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NewsCategoryFilterTest {
    @Test
    void filtersRssArticlesBySelectedCategory() {
        NewsArticle businessArticle = new NewsArticle();
        businessArticle.setTitle("Markets respond to new financial rules");
        NewsArticle sportsArticle = new NewsArticle();
        sportsArticle.setTitle("Football team wins the final");
        NewsResponse response = new NewsResponse("ok", 2, List.of(businessArticle, sportsArticle));

        NewsResponse filtered = NewsCategoryFilter.filterResponseByCategory(response, "business");

        assertEquals(1, filtered.getTotalResults());
        assertEquals(List.of(businessArticle), filtered.getArticles());
    }

    @Test
    void keepsAllRssArticlesForGeneralCategory() {
        NewsArticle first = new NewsArticle();
        NewsArticle second = new NewsArticle();
        NewsResponse response = new NewsResponse("ok", 2, List.of(first, second));

        NewsResponse filtered = NewsCategoryFilter.filterResponseByCategory(response, "general");

        assertEquals(2, filtered.getTotalResults());
        assertEquals(List.of(first, second), filtered.getArticles());
    }
}
