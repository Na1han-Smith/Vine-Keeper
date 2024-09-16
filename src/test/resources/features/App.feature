Feature: Database
  Scenario: The user attempts to add new wine, database is updated and individual wine page launched
    Given The user is on the add new wine entry page and have entered the attributes for a wine
    When The user clicks the submit button
    Then The new wine is added to the database

