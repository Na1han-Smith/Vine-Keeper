Feature: DataSorting

  Scenario: AT_5 The user sorts the wine table after not having it already sorted
    Given The user is on the table view page
    When The user sorts by Vintage Low to High from no previous sorting
    Then The list is sorted

  Scenario: AT_6 The user sorts the wine table after it already was sorted by different attribute
    Given The user is on the table view page
    When The user sorts by Vintage High to Low after having already been sorted
    Then The list is resorted