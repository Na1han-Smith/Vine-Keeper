Feature: Wishlist

  Scenario: AT_26 The user attempts to add a wine to wishlist that is not already in it
    Given The user is viewing a wine
    When The user clicks the empty star to add a wine to wishlist
    Then The wine is added to the wishlist

  Scenario: AT_27 The user attempts to remove a wine from wishlist
    Given The user is viewing a wine
    When The user clicks the star to remove a wine from wishlist
    Then The wine is removed from the wishlist
