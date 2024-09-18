Feature: Database
  Scenario: The user is searching for wines in the table view screen
    Given The user is on the app with a database
    When The user searches with some text in the search bar
    Then A list of relevant wines is returned and displayed in the table, or empty if no results

  Scenario: The user is opening table view
    Given The user is on the app with a database
    When The user opens the table view screen
    Then A batch of wines is shown

  Scenario: The user attempts to add new wine, database is updated and individual wine page launched
    Given The user is on the app with a database
    When The user clicks the submit button
    Then The new wine is added to the database

  Scenario: The user filters the wine table while having at least one filter option already
    Given The user is on the app with a database
    When The user chooses another filter
    Then A batch of wines with multiple filters is shown

  Scenario: The user filters the wine table without any previous filtering
    Given The user is on the app with a database
    When The user chooses one filter
    Then A batch of wines with one filter is shown

  Scenario: The user sorts the wine table after not having it already sorted
    Given The user is on the app with a database
    When The user sorts by from no previous sorting
    Then The batch is sorted

  Scenario: The user sorts the wine table after it already was sorted by different attribute
    Given The user is on the app with a database
    When The user sorts by after having already sorted
    Then The batch is resorted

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

  Scenario: The user attempts to view a tasting note from the Tasting Notes page
    Given The user is on the app with a database
    When The user clicks once on a wine in the tasting notes page
    Then The tasting note is displayed for that wine

  Scenario: The user attempts to delete a tasting note from the Tasting Notes page
    Given The user is on the app with a database
    When The user attempts to delete a tasting note from a wine
    Then The tasting note is removed from the database


