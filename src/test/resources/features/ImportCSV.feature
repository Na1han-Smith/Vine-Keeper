Feature: ImportCSV

  Scenario: AT_7
    Given The user is on the table view page
    When The user presses the "Upload Source" button
    Then A file window opens for the user to select a CSV file


  Scenario: AT_7
    Given The user has selected a CSV file
    When The user selects the columns form the CSV file they want to import into the corresponding database attributes and press "Confirm"
    Then The valid rows are imported into the specified columns and the user is notified of the import's success
