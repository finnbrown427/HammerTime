Feature: U0 - As Sarah, I want to log out of the system so I can maintain security of my account and allow others to log in on my device.

  Scenario: AC1 - Given I am logged in and anywhere on the system, I can see a button called "log out"
    Given I create a new user with first name "Bob", last name "Bobson", email "bob@bobson.com" and password "B0b32!!!"
    And I confirm the account by inputting the confirmation code sent to "bob@bobson.com"
    When I successfully log into user "bob@bobson.com" with password "B0b32!!!"
    Then I can see a button called 'Log Out'

#  Scenario: AC2 - Given I press the "log out" button, when my account is logged out then I am unable to access my renovation records or account details, including viewing and editing, without logging back in.
#  Scenario: AC3 - Given I am logged out, then I cannot see any other users private renovation records or any other details that have been made private.
#  Scenario: AC4 - Given that I am logged out, then any user can log on or register to Home Helper on my device, when they have a created account, or correctly register an account.
#  Scenario: AC5 - AC5 Given I am logged in, when I click the "log out" button, I'm redirected to the Home Helper landing page.


