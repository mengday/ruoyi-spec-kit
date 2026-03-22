# article-management Specification

## Purpose
TBD - created by archiving change add-article-management. Update Purpose after archive.
## Requirements
### Requirement: Article list filtering and pagination
The system SHALL provide an article list that supports filtering by title (fuzzy match), category, publish status, and creation time range, and SHALL return paginated results with total count.

#### Scenario: Query by combined conditions
- **WHEN** an operator enters title keyword, selects category and status, sets a creation time range, and submits query
- **THEN** the system returns only articles matching all specified conditions

#### Scenario: Reset filters
- **WHEN** an operator clicks reset in the query area
- **THEN** the system clears all filters and reloads the default first page list

### Requirement: Article list presentation and batch selection
The system SHALL display article list columns including title, category, author, status, sort value, and update time, and SHALL support row multi-selection for batch operations.

#### Scenario: Display status label
- **WHEN** the list is rendered
- **THEN** each article status is shown as a visually distinct label representing draft, pending, published, or offline

#### Scenario: Multi-select rows for batch delete
- **WHEN** an operator selects multiple rows
- **THEN** the selected article IDs are available for batch delete execution

### Requirement: Create article with validation
The system SHALL allow creating a new article with required fields (title, category, content, status) and SHALL validate title length, non-empty content, and non-negative sort value.

#### Scenario: Successful article creation
- **WHEN** an operator submits a valid create form
- **THEN** the system persists the article, returns success feedback, and refreshes the list

#### Scenario: Validation failure on create
- **WHEN** an operator submits missing required fields or an invalid sort value
- **THEN** the system rejects the request, returns field-level validation errors, and preserves form input

### Requirement: Edit article and keep audit attributes
The system SHALL allow editing existing articles with data prefill, SHALL update audit fields on save, and SHALL support controlled behavior for editing published articles.

#### Scenario: Edit form prefill
- **WHEN** an operator opens an existing article for editing
- **THEN** the form is prefilled with current persisted values

#### Scenario: Save published article as draft
- **WHEN** an operator edits an already published article and selects save-as-draft behavior
- **THEN** the system stores updated content as draft or pending state without directly replacing online content

### Requirement: Publish and offline state transitions
The system SHALL support state transitions from draft/pending to published and from published to offline, and SHALL enforce confirmation before transition.

#### Scenario: Publish article
- **WHEN** an operator clicks publish on a draft or pending article and confirms
- **THEN** the system changes article status to published and makes it available to downstream consumer systems

#### Scenario: Offline article
- **WHEN** an operator clicks offline on a published article and confirms
- **THEN** the system changes article status to offline and marks it unavailable to downstream consumer systems

### Requirement: Logical delete for single and batch operations
The system SHALL support single and batch delete actions and SHALL implement logical deletion to preserve auditability.

#### Scenario: Single delete confirmation
- **WHEN** an operator clicks delete on one article and confirms
- **THEN** the system marks the article as logically deleted and removes it from default list results

#### Scenario: Batch delete confirmation
- **WHEN** an operator performs batch delete on selected articles and confirms
- **THEN** the system marks all selected articles as logically deleted in one operation

### Requirement: Permission-based access and operation visibility
The system SHALL enforce permission checks for list, create, edit, publish/offline, delete, and export actions, and SHALL ensure unauthorized users cannot invoke protected operations.

#### Scenario: Button visibility by permission
- **WHEN** a user without `article:publish` permission accesses the list page
- **THEN** publish/offline operation controls are not shown as available actions

#### Scenario: Backend permission enforcement
- **WHEN** a user without required permission calls a protected article API directly
- **THEN** the system denies the request with authorization failure

### Requirement: Operation audit logging for key actions
The system SHALL record operation logs for create, edit, publish/offline, and delete actions including operator identity, action type, and operation time.

#### Scenario: Log create action
- **WHEN** an operator successfully creates an article
- **THEN** the system writes an operation log entry containing operator, action type, target identifier, and timestamp

#### Scenario: Log publish transition
- **WHEN** an operator changes article status to published or offline
- **THEN** the system writes a status-transition operation log entry for audit tracing

