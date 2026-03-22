# article-title-fuzzy-search Specification

## Purpose
TBD - created by archiving change support-fuzzy-title-search. Update Purpose after archive.
## Requirements
### Requirement: Title filter supports fuzzy matching
The system SHALL support fuzzy matching for article title filter in list query, using contains semantics so that records whose title contains the keyword are returned.

#### Scenario: Query with partial keyword
- **WHEN** an operator enters a title keyword that is a substring of existing article titles and executes query
- **THEN** the system returns all articles whose titles contain that keyword

#### Scenario: Query with exact title text
- **WHEN** an operator enters a full title text and executes query
- **THEN** the system returns the matching article and any other article whose title contains the same text

### Requirement: Fuzzy title filter composes with other filters
The system SHALL apply title fuzzy filter together with category, status, and time range filters using logical AND semantics.

#### Scenario: Combine title and status filters
- **WHEN** an operator provides title keyword and publish status simultaneously
- **THEN** the result set only contains records that satisfy both title fuzzy match and status condition

### Requirement: Blank title input is ignored
The system MUST treat null, empty, or whitespace-only title input as no title filter.

#### Scenario: Query with blank title
- **WHEN** an operator submits query with title as empty string or spaces only
- **THEN** the system executes query without title filtering and returns results based on remaining conditions

### Requirement: Minimum keyword length validation
The system MUST validate title keyword length before executing query. If the keyword is non-empty and shorter than 2 characters, the system MUST block query execution and show error message "文章标题不能少于2个字".

#### Scenario: Query with one-character keyword
- **WHEN** an operator enters a non-empty title keyword with length less than 2 and clicks query
- **THEN** the system does not send the query request and displays error message "文章标题不能少于2个字"

### Requirement: Query interface remains backward compatible
The system SHALL keep existing title query parameter contract and only change matching behavior from exact/equivalent match to fuzzy contains match.

#### Scenario: Existing client sends title field
- **WHEN** an existing client submits list query using the same title parameter
- **THEN** the request is accepted without API contract changes and returns fuzzy matched results

