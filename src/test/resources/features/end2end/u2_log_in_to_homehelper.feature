Feature: U2 - Logging into HomeHelper

  Scenario: AC1 - There is a button called "Sign in" on the home page
    Given I connect to the system's main URL "/"
    When I see the homepage
    Then It includes a button labelled "Sign in"
