Feature: U70011 - As Inaya, I want to subscribe to other users, so that I can be notified when they create new content.
  Background:
    Given I create a new user with first name "Inaya", last name "Test", email "inaya@example.com" and password "P4$$WORD!" and confirm the account

  Scenario: AC4 - Given I am viewing one of my Subscriber’s or Subscribee’s public profile pages, when I click the “Back to Profile” button, then I am taken back to my own profile page.
    Given I am logged in as "inaya@example.com" with password "P4$$WORD!"
    And I subscribe to multiple users
    When I am on the "Subscribed Users" tab in my profile
    And I click on one of the users in the list
    And I should see a button labelled "Back to Profile"
    When I click the "Back to Profile" button
    Then I should be on my own profile page

  Scenario: AC5 - Given I click a user's name in the “Subscribers” or “Subscribed Users” lists , when I see their profile page, then I see a button labelled “Back to Profile”.
    Given I am logged in as "inaya@example.com" with password "P4$$WORD!"
    And I subscribe to multiple users
    When I am on the "Subscribed Users" tab in my profile
    And I click on one of the users in the list
    Then I should see a button labelled "Back to Profile"

  Scenario: AC7  Given I am viewing the “Subscribed Users” tab in my profile then I see a list of users that I have
  subscribed to and their profile image and username
    Given I am logged in as "inaya@example.com" with password "P4$$WORD!"
    And I subscribe to multiple users
    When I am on the "Subscribed Users" tab in my profile
    Then I should see a list of users (with usernames and profile pictures) that I have subscribed to

