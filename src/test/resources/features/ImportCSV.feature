Feature: ImportCSV

  Scenario: AT_7 Import selected columns valid input
    Given The user selects a CSV file named "Decanter23NZ.csv"
    When User selects "Wine Name" into "Name" dropdown
    And User selects "Producer" into "Winery" dropdown
    And User selects "Colour" into "Variety" dropdown
    And User selects "Vintage" into "Vintage" dropdown
    And User selects "Country" into "Country" dropdown
    And User selects "Region" into "Region" dropdown
    And User selects "Score" into "Score" dropdown
    And User confirms the selection
    Then The valid rows are imported into the specified columns and the user is notified of the import's success
