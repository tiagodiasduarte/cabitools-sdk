# Spec Delta

## ADDED Requirements

### Requirement: Application section reports when the information can't be read
If the host app's information can't be read, the Application section SHALL still be shown in its usual place, with its title and a single row saying the information couldn't be read, instead of its values. The screen SHALL NOT crash, and the other sections SHALL be shown as usual.

#### Scenario: Package information unavailable
- **GIVEN** the system fails to return the host app's package information
- **WHEN** the user opens the settings screen
- **THEN** the Application section is shown first, with its title and a row saying the information couldn't be read
- **AND** the Device and Logs sections are shown below it as usual
