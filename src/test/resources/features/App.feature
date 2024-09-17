Feature: Database
  Scenario: The user attempts to add new wine, database is updated and individual wine page launched
    Given The user is on the app with a database
    When The user clicks the submit button
    Then The new wine is added to the database

  Scenario: The user attempts to update an existing wine, the database is updated and individual wine page is launched
    Given The user is on the app with a database
    When The user clicks the submit button
    Then The wine is updated in the database

  Scenario: The user attempts to delete an existing wine, the wine is deleted from the database
    Given The user is on the app with a database
    When The user clicks the confirm delete button
    Then The wine is deleted from the database

  Scenario: The user attempts to add a wine to wishlist that is not already in it
    Given The user is on the app with a database
    When The user clicks the empty star to add a wine to wishlist
    Then The wine is added to the wishlist

  Scenario: The user attempts to add a wine to favourites that is not already in it
    Given The user is on the app with a database
    When The user clicks the empty heart to add a wine to favourites
    Then The wine is added to the favourites

  Scenario: The user attempts to remove a wine from wishlist
    Given The user is on the app with a database
    When The user clicks the star to remove a wine from wishlist
    Then The wine is removed from the wishlist

  Scenario: The user attempts to add a wine to favourites that is not already in it
    Given The user is on the app with a database
    When The user clicks the heart to remove a wine from favourites
    Then The wine is removed from the favourites

