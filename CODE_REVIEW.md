# Code Review

**Review date:** 2026-12-19  
**Scope:** Static review of the current application source, focusing on news retrieval, sign-up, analytics, search-history persistence, and logging. No changes were made to application code.

## Summary

The review found actionable defects, so it does not support a claim that the app works smoothly or that the code review found no issues. This was a source review, not an end-to-end runtime assessment. Maven tests could not be run because Maven was unavailable in the review environment; runtime behavior remains unverified.

## Findings

### Medium — Regional RSS results do not honor the selected category

`src/main/java/com/newsvisualizer/service/NewsApiService.java:97-112` returns Indian or UK RSS results as soon as any articles are found. The corresponding `IndianRssService.getIndianNews` and `UKRssService.getUKNews` methods accept and log a category but fetch general feeds without filtering the articles by it. Users selecting a category can therefore see unrelated headlines.

### Medium — Sign-up treats the display name as a username

`src/main/java/com/newsvisualizer/gui/LoginWindowNew.java:708-729` passes the field labeled “Name” as the username. `src/main/java/com/newsvisualizer/service/AuthenticationService.java:130-132` accepts only usernames of 3–20 letters, digits, or underscores. Names containing spaces or hyphens are rejected.

### Medium — RSS publication dates can be shown as the current time

`src/main/java/com/newsvisualizer/service/NewsApiService.java:1062-1072` passes RSS `pubDate` strings to `NewsArticle.setPublishedAt(String)`. `src/main/java/com/newsvisualizer/model/NewsArticle.java:85-92` parses ISO date-times only and silently substitutes the current time on parse failure. Standard RSS dates can consequently appear as newly published.

### Medium — Sentiment analysis does not account for negation

`src/main/java/com/newsvisualizer/utils/NewsAnalyzer.java:79-97` scores positive and negative words independently, without considering nearby negation. For example, “not good” still contributes a positive score, which can mislead sentiment summaries and charts.

### Medium — Search history does not persist analytics results

`src/main/java/com/newsvisualizer/model/SearchHistory.java:16` includes an `analysisResults` field, but `src/main/java/com/newsvisualizer/gui/MainWindow.java:594-623` saves only search parameters and article count. The analysis flow does not update that saved record, so analytics results are not available as persisted search history.

### Low — Sign-up logs include personal information

`src/main/java/com/newsvisualizer/gui/LoginWindow.java:1714-1715` logs the username, email, first name, and last name. The application’s Logback configuration (`src/main/resources/logback.xml:10-24`) writes application logs to a file, so these details can be retained in plaintext logs.

## Verification limits

- The review inspected source and existing tests; it did not validate the application through a live user session.
- Maven tests were not run because Maven was unavailable.
- No diff from `origin/main` was present during review; findings describe the current code paths, not newly introduced regressions.
