# Code Review

**Review date:** 2026-12-19  
**Scope:** Static review of news retrieval, sign-up, analytics, search-history persistence, and logging, followed by implementation of the listed fixes.

## Summary

The initial review found actionable defects. This branch addresses the listed issues. Targeted regression tests now pass, but this does not certify every application workflow; no live RSS/API end-to-end test was run.

## Findings

### Medium — Regional RSS results do not honor the selected category — Addressed

Indian and UK RSS services now filter articles by category keywords before sorting and limiting results, so all callers receive filtered results. If a regional feed has no matching articles, `NewsApiService` continues to other news sources instead of returning unrelated headlines.

### Medium — Sign-up treats the display name as a username — Addressed

The active sign-up field is now labeled “Username” and explains the accepted 3–20 letter, digit, or underscore format.

### Medium — RSS publication dates can be shown as the current time — Addressed

`NewsArticle.setPublishedAt(String)` now accepts RFC 1123 RSS dates as well as ISO date-times. Unparseable or missing dates remain unknown; Indian and UK RSS parsers also leave missing publication dates unset.

### Medium — Sentiment analysis does not account for negation — Addressed

The sentiment scorer now inverts lexicon matches within a short negation window; regression tests cover “not good” and “not bad”.

### Medium — Search history does not persist analytics results — Addressed

After analysis, `MainWindow` now serializes sentiment distribution, source distribution, and top keywords into the saved history row. The update is scoped to the owning user.

### Low — Sign-up logs include personal information — Addressed

Sign-up and authentication logs no longer include usernames, email addresses, or names.

### Medium — Analysis could be saved against a different search — Addressed

The analysis task now snapshots its article list and search-history row, and disables search while analysis runs, preventing concurrent fetches from pairing analytics with the wrong history entry.

## Verification limits

- `mvn -Dtest=NewsAnalyzerTest,NewsArticleTest,NewsCategoryFilterTest,DatabaseServiceTest test`: 10 tests passed, including analytics persistence and user-ownership coverage.
- No live RSS/API end-to-end test was run.
- The initial review found no diff from `origin/main`; findings described existing code paths rather than newly introduced regressions.
