Feature: U22 - As Sarah, I want to be able to search for public renovation records by tags so that I can find renovations that are matching my interest.
  Background:
    Given I create a new user with first name "Inaya", last name "Test", email "inaya@example.com" and password "P4$$WORD!" and confirm the account

  Scenario: AC7  Given I am viewing the “Subscribed Users” tab in my profile then I see a list of users that I have
  subscribed to and their profile image and username
    Given I am logged in as "inaya@example.com" with password "P4$$WORD!"
    And I subscribe to multiple users
    When I am on the "Subscribed Users" tab in my profile
    Then I should see a list of users (with usernames and profile pictures) that I have subscribed to

