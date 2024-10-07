Feature: TastingNotesManipulation

  Scenario: AT_28 The user attempts to delete a tasting note from the Tasting Notes page
    Given The user is on a tasting note
    When The user attempts to delete a tasting note from a wine
    Then The tasting note is removed from the database