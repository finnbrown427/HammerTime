Feature: U2 - Logging into HomeHelper

  Background:
    Given I register a user with first name "Inaya", last name "Test", email "inaya@example.com", password "P4$$word!" and username "inaya_is_the_best" and confirm the account

  Scenario: AC1 - There is a button called "Sign in" on the home page
    Given I connect to the system's main URL "/"
    When I see the homepage
    Then It includes a button labelled "Sign in"

  Scenario: AC2 - I can log in with valid details and I'm redirected to the discoverLivestream page
    Given I am on the "/login" page
    When I log in with valid email "inaya@example.com" and password "P4$$word!"
    Then I am taken to the "/discoverLivestream" page

