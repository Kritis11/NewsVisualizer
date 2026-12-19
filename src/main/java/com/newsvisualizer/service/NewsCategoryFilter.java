package com.newsvisualizer.service;

import com.newsvisualizer.model.NewsArticle;
import com.newsvisualizer.model.NewsResponse;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

final class NewsCategoryFilter {
    private static final Map<String, Set<String>> CATEGORY_TERMS = Map.of(
        "business", Set.of("business", "finance", "financial", "market", "markets", "economy",
            "economic", "company", "companies", "trade", "stock", "stocks", "bank", "banking",
            "investment", "investor", "profit", "revenue"),
        "entertainment", Set.of("entertainment", "film", "movie", "music", "actor", "actress",
            "celebrity", "television", "tv", "show", "album", "concert", "award"),
        "health", Set.of("health", "medical", "medicine", "hospital", "disease", "doctor",
            "vaccine", "treatment", "healthcare", "patient", "clinical"),
        "science", Set.of("science", "scientist", "research", "study", "space", "experiment",
            "discovery", "climate", "nasa"),
        "sports", Set.of("sport", "sports", "cricket", "football", "soccer", "tennis", "olympic",
            "tournament", "league", "championship"),
        "technology", Set.of("technology", "tech", "artificial", "intelligence", "software",
            "hardware", "digital", "smartphone", "cybersecurity", "internet", "computer", "robot",
            "startup")
    );

    private NewsCategoryFilter() {
    }

    static NewsResponse filterResponseByCategory(NewsResponse response, String category) {
        if (response == null || response.getArticles() == null || category == null ||
                category.isBlank() || "general".equalsIgnoreCase(category.trim())) {
            return response;
        }

        List<NewsArticle> filteredArticles = filterArticles(response.getArticles(), category);
        response.setArticles(filteredArticles);
        response.setTotalResults(filteredArticles.size());
        return response;
    }

    static List<NewsArticle> filterArticles(List<NewsArticle> articles, String category) {
        if (articles == null || category == null || category.isBlank() ||
                "general".equalsIgnoreCase(category.trim())) {
            return articles;
        }

        Set<String> terms = CATEGORY_TERMS.get(category.trim().toLowerCase(Locale.ROOT));
        if (terms == null) {
            return articles;
        }

        return articles.stream()
            .filter(article -> matchesCategory(article, category, terms))
            .toList();
    }

    private static boolean matchesCategory(NewsArticle article, String category, Set<String> terms) {
        if (article == null) {
            return false;
        }
        if (category.equalsIgnoreCase(article.getCategory())) {
            return true;
        }

        String text = String.join(" ",
            article.getTitle() == null ? "" : article.getTitle(),
            article.getDescription() == null ? "" : article.getDescription(),
            article.getContent() == null ? "" : article.getContent()
        ).toLowerCase(Locale.ROOT);
        return Arrays.stream(text.split("\\W+")).anyMatch(terms::contains);
    }
}
