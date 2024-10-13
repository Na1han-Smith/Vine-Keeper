Feature: TableFilter

  Scenario: AT_2 The user is searching for wines in the table view screen
    Given The user is on the main page
    When The user searches with some text in the search bar
    Then A list of relevant wines is returned and displayed in the table, or empty if no results

  Scenario: AT_3 The user filters the wine table while having at least one filter option already
    Given The user is on the main page
    When The user chooses another filter
    Then A batch of wines with multiple filters is shown

  Scenario: AT_4 The user performs a search then resets the filters
    Given The user is on the main page
    And Search performed with at least one filter and content in the search bar
    When The reset button is clicked
    Then Then the table is in the same state as when the home button is pressed