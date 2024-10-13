Feature: RecordRemoval

  Scenario: AT_15 The user attempts to delete an existing wine, the wine is deleted from the database
    Given The user is on an existing wine
    When The user clicks the confirm delete button
    Then The wine is deleted from the database