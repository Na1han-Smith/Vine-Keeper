Feature: Database

  Scenario: AT_1 The user is opening table view
    Given The user is on the app with a database
    When The user opens the table view screen
    Then A batch of wines is shown

  Scenario: The user filters the wine table without any previous filtering
    Given The user is on the app with a database
    When The user chooses one filter
    Then A batch of wines with one filter is shown









