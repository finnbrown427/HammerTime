Feature: U0 - As Sarah, I want to log out of the system so I can maintain security of my account and allow others to log in on my device.

  Scenario Outline: AC1.1 - Given I am logged in after registering a new account and anywhere on the system, I can see a button called "log out"
    Given I create a new user with first name <First Name>, last name <Last Name>, email <Email> and password <Password> and confirm the account
    When I successfully log into user <Email> with password <Password>
    Then I can see a button called 'Log Out' on the <Page> page
    Examples:
    | First Name   | Last Name     | Email                                  | Password           | Page                      |
    | "Jim"        | "Halpert"     | "jim.halpert@dundermail.com"           | "TheOffice1!"      | "/discoverLivestream"                   |
    | "Pamela"     | "Beesly"      | "pam.beesly@dundermail.com"            | "TheOffice2!"      | "/profile"                |
    | "Michael"    | "Scarn"       | "threat.level.midnight@dundermail.com" | "TheOffice3!"      | "/myRenovations"          |
    | "Creed"      | "Creepy"      | "creed@creepy.com"                     | "Greg00101923!"    | "/createRenovationRecord" |
    | "Dwight"     | "Dwight"      | "beet@root.com"                        | "Greg00101923!"    | "/editProfile"            |
    | "Chicken"    | "Joe"         | "surfing@waves.com"                    | "Greg00101923!"    | "/editPassword"           |

  Scenario Outline: AC1.2 - Given I am logged in to an existing account and anywhere on the system, I can see a button called "log out"
    Given there is an existing user with email <Email> and password <Password> with username "user88"
    When I successfully log into user <Email> with password <Password>
    Then I can see a button called "Log Out" on the <Page> page
    Examples:
      | Email                  | Password                               | Page                      |
      | "bobs@email.com"       | "BobBob!321!!"                         | "/discoverLivestream"                   |
      | "bobs@otheremail.com"  | "BobBob!321!!"                         | "/profile"                |
      | "greg@gregson.com"     | "Greg00101923!"                        | "/myRenovations"          |
      | "jack@gregson.com"     | "Greg00101923!"                        | "/createRenovationRecord" |
      | "paul@gregson.com"     | "Greg00101923!"                        | "/editProfile"            |
      | "gordon@gregson.com"   | "Greg00101923!"                        | "/editPassword"           |

  Scenario: AC2 - Given I press the "log out" button, when my account is logged out then I am unable to access my renovation records or account details, including viewing and editing, without logging back in.
    Given I create a new user with first name "Fabian", last name "Computeer", email "scrum@uni.com" and password "password123!" and confirm the account
    And I successfully log into user "scrum@uni.com" with password "password123!"
    When I click the 'Log Out' button
    Then I am logged out
    And I am unable to access my renovation records or account details

  Scenario: AC3.1 - Given I am logged out, then I cannot see any other users private renovation records or any other details that have been made private.
    Given I am currently logged out
    And there is an existing user with email "1@1.com" and password "verySecurePassword1!" with username "testUser1"
    And there is an existing renovation record with name "test", no description, rooms or tasks for user with email "dave3@dave.com"
    When I attempt to access the private renovation record while logged out
    Then I am redirected to the login page

  Scenario: AC3.2 - Given I am logged in, then I cannot see any other users private renovation records or any other details that have been made private.
    Given there is an existing user with email "2@2.com" and password "verySecurePassword1!" with username "testUser2"
    And there is an existing user with email "3@3.com" and password "verySecurePassword1!" with username "testUser3"
    And there is an existing renovation record with name "test", no description, rooms or tasks for user with email "2@2.com"
    And I successfully log into user "3@3.com" with password "verySecurePassword1!"
    When I attempt to access the private renovation record while logged in
    Then I am shown an error page

  Scenario: AC4.1 - Given that I am logged out, then any user can log on to Home Helper on my device.
    Given I am currently logged out
    And there is an existing user with email "4@4.com" and password "verySecurePassword1!" with username "testUser404"
    When I successfully log into user "4@4.com" with password "verySecurePassword1!"
    Then I receive a success message

  Scenario: AC4.2 - Given that I am logged out, then any user can register to Home Helper on my device.
    Given I am currently logged out
    And I create a new user with first name "Bob", last name "Bobson", email "5@5.com" and password "verySecurePassword1!" and confirm the account
    When I successfully log into user "5@5.com" with password "verySecurePassword1!"
    Then I receive a success message

  Scenario: AC5 - Given I am logged in, when I click the "log out" button, I'm redirected to the Home Helper landing page.
    Given I create a new user with first name "Bob", last name "Bobson", email "6@6.com" and password "verySecurePassword1!" and confirm the account
    And I successfully log into user "6@6.com" with password "verySecurePassword1!"
    When I click the 'Log Out' button
    Then I am redirected to the Home Helper landing page


