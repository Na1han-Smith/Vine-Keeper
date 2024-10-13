Feature: ViewTastingNotes

  Scenario: AT_31 The user attempts to view a tasting note from the Tasting Notes page
    Given The user is on tasting notes page
    When The user clicks once on a wine in the tasting notes page
    Then The tasting note is displayed for that wine