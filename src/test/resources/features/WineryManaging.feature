Feature: WineryManaging

  Scenario: AT_19 The user attempts to delete a winery
    Given The user is on mapping page
    And a winery is selected
    When The user clicks delete
    Then The winery is deleted

  Scenario: AT_20 The user attempts to add a winery
    Given The user is on mapping page
    When The user clicks on the map
    And clicks submit
    Then The winery is added to the map