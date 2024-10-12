Feature: RecordInteraction

  Scenario: AT_11 The user attempts to add a wine that already exists in the DB
    Given The user is on the add entry page with the compulsory fields filled
    When The user clicks the add entry button button
    Then The wine is added to the database

  Scenario: AT_12 The user attempts to edit an existing wine entry
    Given The user is interacting with a record
    When The user clicks the update button
    Then The wine is updated in the database

  Scenario: AT_13 The user attempts to add new wine, database is updated and individual wine page launched
    Given The user is interacting with a record
    When The user clicks the submit button
    Then The new wine is added to the database

