Feature: Favourites

  Scenario: AT_22 The user attempts to add a wine to favourites that is not already in it
    Given The user is on viewing a wine to favourite
    When The user clicks the empty heart to add a wine to favourites
    Then The wine is added to the favourites

  Scenario: AT_23 The user attempts to add a wine to favourites that is not already in it
    Given The user is on viewing a wine to favourite
    When The user clicks the heart to remove a wine from favourites
    Then The wine is removed from the favourites
