Feature: DataSorting

  Scenario: AT_5 The user sorts the wine table after not having it already sorted
    Given The user is on the table view page
    When The user sorts by from no previous sorting
    Then The batch is sorted

  Scenario: AT_6 The user sorts the wine table after it already was sorted by different attribute
    Given The user is on the table view page
    When The user sorts by after having already sorted
    Then The batch is resorted