Feature: U4 As Sarah, I want to edit my user profile so that I can keep my details accurate.

    Scenario: Ac2 - Given I am on the edit profile form, and I enter valid values for my first name, last name, and email
    address, when I click the “Submit” button, then my new details are saved, and I am taken back to my profile page.
      Given I register a user with first name "Inaya", last name "Test", email "inaya@example.com", password "P4$$word!" and username "inaya_is_the_best" and confirm the account
      And I am on the "/login" page
      And I log in with valid email "inaya@example.com" and password "P4$$word!"
      Given I am on the edit profile page "/editProfile"
      When I enter valid value "newLastName" for last name and "newFirstName" for first name and "newemail@example.com" for email
      And I click the submit button
      Then my new names are displayed