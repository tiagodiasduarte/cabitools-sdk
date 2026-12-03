# Spec Delta

## ADDED Requirements

### Requirement: Logs list reports when the logs can't be loaded
If the stored logs can't be read, the logs screen SHALL show a message that the logs couldn't be loaded, instead of the list or the "no HTTP calls recorded yet" message. The screen SHALL NOT crash.

#### Scenario: Logs storage unreadable
- **GIVEN** the stored logs can't be read
- **WHEN** the user opens the logs screen
- **THEN** the screen shows a message that the logs couldn't be loaded
- **AND** it doesn't show the "no HTTP calls recorded yet" message

### Requirement: Failed clear is reported and keeps the logs
If clearing the logs fails, the logs screen SHALL show a short message that the logs couldn't be cleared, and the list SHALL keep showing the logs that are still stored.

#### Scenario: Clear fails
- **GIVEN** stored logs, and deleting them fails
- **WHEN** the user clears the logs
- **THEN** a short message says the logs couldn't be cleared
- **AND** the list still shows the stored logs

### Requirement: Log detail reports when the log can't be loaded
If a log can't be read, its detail screen SHALL show a message that the log couldn't be loaded. This message SHALL be different from the one shown when the log no longer exists.

#### Scenario: Log unreadable
- **GIVEN** a log whose stored data can't be read
- **WHEN** the user opens its detail screen
- **THEN** the screen shows a message that the log couldn't be loaded

#### Scenario: Log deleted
- **GIVEN** a log that was cleared or expired
- **WHEN** the user opens its detail screen
- **THEN** the screen shows that the log is no longer available, as before
