package com.newsvisualizer.service;

import com.newsvisualizer.model.SearchHistory;
import com.newsvisualizer.model.User;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseServiceTest {
    @Test
    void updatesAnalysisResultsOnlyForOwningUser() throws Exception {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:history-" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");

        try {
            DatabaseService databaseService = new DatabaseService(dataSource);
            User user = databaseService.createUser(
                new User("review_user", "review@example.com", "hash", "Review", "User"));
            SearchHistory history = databaseService.saveSearchHistory(
                new SearchHistory(user.getId(), "headlines", null, "gb", "business", 1));
            String analysisResults = "{\"sentimentDistribution\":{\"positive\":1}}";

            assertTrue(databaseService.updateSearchHistoryAnalysisResults(
                history.getId(), user.getId(), analysisResults));
            assertEquals(analysisResults,
                databaseService.getUserSearchHistory(user.getId(), 1).get(0).getAnalysisResults());
            assertFalse(databaseService.updateSearchHistoryAnalysisResults(
                history.getId(), user.getId() + 1, analysisResults));
        } finally {
            try (Connection connection = dataSource.getConnection();
                 Statement statement = connection.createStatement()) {
                statement.execute("SHUTDOWN");
            }
        }
    }
}
