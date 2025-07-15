Feature: U4 As Sarah, I want to edit my user profile so that I can keep my details accurate.

  Background:
    Given I create a user with first name "Inaya", last name "Test", email "inaya@example.com" and password "P4$$WORD!" and confirm the account
    And I am logged in as "inaya@example.com" with password "P4$$WORD!"


    Scenario: Ac2 - Given I am on the edit profile form, and I enter valid values for my first name, last name, and email
    address, when I click the “Submit” button, then my new details are saved, and I am taken back to my profile page.
      Given I am on the edit profile page
      When I enter valid value "newLastName" for last name and "newFirstName" for first name and "newemail@example.com" for email
      And I click the submit button
      Then My account is updated with "newLastName" as last name and "newFirstName" for first name and "newemail@example.com" for email
      And I am redirected to the profile page
      And my new names are displayed