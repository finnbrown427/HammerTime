Feature: U0 - As Sarah, I want to log out of the system so I can maintain security of my account and allow others to log in on my device.

  Scenario: AC1.1 - Given I am logged in after registering a new account and anywhere on the system, I can see a button called "log out"
    Given I create a new user with first name "Bob", last name "Bobson", email "bob@bobson.com" and password "B0b32!!!" and confirm the account
    When I successfully log into user "bob@bobson.com" with password "B0b32!!!"
    Then I can see a button called 'Log Out' on the "/main" page

  Scenario: AC1.2 - Given I am logged in to an existing account and anywhere on the system, I can see a button called "log out"
    Given there is an existing user with email "dave1@dave.com" and password "davedavedave"
    When I successfully log into user "dave1@dave.com" with password "davedavedave"
    Then I can see a button called 'Log Out' on the "/main" page

  Scenario: AC2 - Given I press the "log out" button, when my account is logged out then I am unable to access my renovation records or account details, including viewing and editing, without logging back in.
    Given I create a new user with first name "Bob", last name "Bobson", email "bob1@bobson.com" and password "B0b32!!!" and confirm the account
    And I successfully log into user "bob1@bobson.com" with password "B0b32!!!"
    When I click the 'Log Out' button
    Then I am logged out
    And I am unable to access my renovation records or account details

  Scenario: AC3.1 - Given I am logged out, then I cannot see any other users private renovation records or any other details that have been made private.
    Given I am currently logged out
    And there is an existing user with email "dave3@dave.com" and password "davedavedave"
    And there is an existing renovation record with name "test", no description, rooms or tasks for user with email "dave3@dave.com"
    When I attempt to access the private renovation record while logged out
    Then I am redirected to the login page

  Scenario: AC3.2 - Given I am logged in, then I cannot see any other users private renovation records or any other details that have been made private.
    Given there is an existing user with email "dave4@dave.com" and password "davedavedave"
    And there is an existing user with email "dave5@dave.com" and password "davedavedave"
    And there is an existing renovation record with name "test", no description, rooms or tasks for user with email "dave4@dave.com"
    And I successfully log into user "dave5@dave.com" with password "davedavedave"
    When I attempt to access the private renovation record while logged in
    Then I am shown an error page

  Scenario: AC4.1 - Given that I am logged out, then any user can log on or register to Home Helper on my device, when they have a created account.
    Given I am currently logged out
    And there is an existing user with email "dave@dave.com" and password "davedavedave"
    When I successfully log into user "dave@dave.com" with password "davedavedave"
    Then I receive a success message

  Scenario: AC4.2 - Given that I am logged out, then any user can log on or register to Home Helper on my device, when they correctly register an account.
    Given I am currently logged out
    And I create a new user with first name "Bob", last name "Bobson", email "bob2@bobson.com" and password "B0b32!!!" and confirm the account
    When I successfully log into user "bob2@bobson.com" with password "B0b32!!!"
    Then I receive a success message

  Scenario: AC5 - Given I am logged in, when I click the "log out" button, I'm redirected to the Home Helper landing page.
    Given I create a new user with first name "Bob", last name "Bobson", email "bob3@bobson.com" and password "B0b32!!!" and confirm the account
    And I successfully log into user "bob3@bobson.com" with password "B0b32!!!"
    When I click the 'Log Out' button
    Then I am redirected to the Home Helper landing page


