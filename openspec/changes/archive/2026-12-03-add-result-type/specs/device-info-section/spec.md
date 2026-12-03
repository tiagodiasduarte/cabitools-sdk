# Spec Delta

## ADDED Requirements

### Requirement: Device section reports when the information can't be read
If the device information can't be read, the Device section SHALL still be shown in its usual place, with its title and a single row saying the information couldn't be read, instead of its values. The screen SHALL NOT crash, and the other sections SHALL be shown as usual.

#### Scenario: Device information unavailable
- **GIVEN** reading the device information fails
- **WHEN** the user opens the settings screen
- **THEN** the Device section is shown second, with its title and a row saying the information couldn't be read
- **AND** the Application and Logs sections are shown as usual
