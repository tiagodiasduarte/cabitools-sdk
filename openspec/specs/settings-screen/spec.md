# settings-screen Specification

## Purpose

Lets a host app open the SDK's tools screen with a single call. The screen presents the SDK's tools as an ordered list of titled sections.

## Requirements

### Requirement: Host app opens the settings screen with a single call
The SDK SHALL expose one public entry point that, given an Android `Context`, opens the settings screen as a full-screen UI owned by the SDK. The host app SHALL NOT need to declare any Activity, theme or dependency-injection setup to use it.

#### Scenario: Open from an Activity context
- **WHEN** the host app calls the entry point with an Activity context
- **THEN** the settings screen is shown on top of the host app's current screen

#### Scenario: Open from a non-Activity context
- **WHEN** the host app calls the entry point with the Application context
- **THEN** the settings screen is shown without crashing

#### Scenario: Return to the host app
- **WHEN** the settings screen is showing and the user presses back
- **THEN** the screen closes and the host app's previous screen is shown again

### Requirement: Settings screen is not reachable from other apps
Other apps SHALL NOT be able to launch the settings screen. Only the host app's own process can open it, through the public entry point.

#### Scenario: External launch attempt
- **WHEN** another app sends an explicit intent targeting the SDK's settings screen component
- **THEN** the system refuses to start it

### Requirement: Screen shows sections in a fixed order
The settings screen SHALL display a vertically scrollable list of sections, each with a visible title above its content. In this version the sections are, in order: Application, Device, then Logs.

#### Scenario: Initial content
- **WHEN** the settings screen opens
- **THEN** the Application section is shown first, the Device section second and the Logs section third, each with its title

#### Scenario: Content taller than the screen
- **WHEN** the sections do not fit on the screen
- **THEN** the user can scroll to reach all of them

### Requirement: Information rows show a label and a value
Each information item in a section SHALL be shown as a row with a human-readable label and its value.

#### Scenario: Row rendering
- **WHEN** a section contains an item such as the application id
- **THEN** a row shows the label (for example "App id") together with the value

### Requirement: Screen survives configuration changes
The settings screen SHALL keep showing the same content after configuration changes such as rotation or dark mode toggles, without crashing.

#### Scenario: Rotate device
- **WHEN** the settings screen is showing and the device is rotated
- **THEN** the screen shows the same sections and values

### Requirement: Sections can contain a row that opens another screen
A section SHALL be able to contain a navigation row: a row with a label and no value that opens another SDK screen when selected. Pressing back on that screen SHALL return to the settings screen.

#### Scenario: Open Logs
- **GIVEN** the settings screen is showing
- **WHEN** the user selects the "Open Logs" row in the Logs section
- **THEN** the logs list screen opens

#### Scenario: Back from the logs list
- **GIVEN** the logs list screen was opened from the settings screen
- **WHEN** the user presses back
- **THEN** the settings screen is shown again

### Requirement: Entry point compiles in production builds
The entry point SHALL also exist in the production no-op library with the same signature, so host app code that opens the settings screen compiles in every build. In a production build the call SHALL do nothing.

#### Scenario: Open in a production build
- **GIVEN** a host app production build that depends on the no-op library
- **WHEN** the app calls the entry point
- **THEN** nothing is shown and the app keeps running normally
