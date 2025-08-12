Feature: U7004 - As Jack, I want to create and edit a valid, unique username, so that my
  identity on the platform is consistent, appropriate, and easy for others to recognise.

Scenario: AC1 - Given I am not logged in, when I go to the account registration page, then I see a field prompting me
to enter a username
    Given I on the website and am currently logged out
    When I navigate to the account registration page
    Then I can see a field prompting me to enter a username

Scenario Outline: AC2 - Given I am on the registration form, when I input a blank or empty username and click the
"Sign Up" button, then I see an error message saying "Username cannot be empty"
and no account is created.
    Given I navigate to the account registration page
    When I try to make new user with first name "Jack", last name "Cenat", email "jackc@gmail.com", password "P4$$word" but invalid username <username> and click the "Sign Up" button
    Then I see an error message saying "Username cannot be empty"
    And no account is created
  Examples:
    | username                |
    | ""                      |
    | "     "                 |
    | "                     " |

  Scenario Outline: AC3 - Given I am not logged in, when I go to the account registration page, then I see a field
  prompting me to enter a username
    Given I navigate to the account registration page
    When I try to make new user with first name "Jack", last name "Cenat", email "jackc@gmail.com", password "P4$$word" but invalid username <username> and click the "Sign Up" button
    Then I see an error message saying "Username must only include letters, numbers, hyphens or underscores."
    And no account is created
    Examples:
      | username                |
      | "!@@@!@@@!@!@@@!@@!@"   |
      | "########"              |
      | "'''''''''''''''''''''" |
      | "....................." |
      | "///////"               |
      | "user😀"                |
      | "user!"                 |
      | "user$"                 |
      | "user%"                 |
      | "user^"                 |
      | "user&"                 |
      | "user("                 |
      | "user)"                 |
      | "user="                 |
      | "user+"                 |
      | "user~"                 |
      | "user name"             |
      | "user\tname"            |
      | "👨‍💻coder"             |
      | "\"user\" "             |
      | "'user'"                |

  Scenario Outline: AC4 - Given I am on the edit profile form, when I input a blank or empty username and click the "Submit" button,
  then I see an error message saying "Username cannot be empty" and the account is not updated.
    Given there is an existing user with email "bondjames@gmail.com" and password "P4$$word" with username "unique-user007"
    And I log in with email "bondjames@gmail.com" and password "P4$$word"
    And I navigate to the edit profile page
    When I try to edit my details with first name "James", last "Bond", email "bondjames@gmail.com", and invalid username <username>
    Then I see an error message saying "Username cannot be empty"
    And My details are not updated
    Examples:
      | username                |
      | ""                      |
      | "     "                 |
      | "                     " |


  Scenario Outline: AC5 - Given I am on the edit profile form, when I input a username with characters that are not
  letters, numbers, hyphens, or underscores and click the "Submit" button, then I see an error message saying
  "Username must only include letters, numbers, hyphens or underscores" and the account is not updated.
    Given there is an existing user with email "bondjames@gmail.com" and password "P4$$word" with username "unique-user007"
    And I log in with email "bondjames@gmail.com" and password "P4$$word"
    And I navigate to the edit profile page
    When I try to edit my details with first name "James", last "Bond", email "bondjames@gmail.com", and invalid username <username>
    Then I see an error message saying "Username must only include letters, numbers, hyphens or underscores."
    And My details are not updated
    Examples:
      | username                |
      | "!@@@!@@@!@!@@@!@@!@"   |
      | "########"              |
      | "'''''''''''''''''''''" |
      | "....................." |
      | "///////"               |
      | "user😀"                |
      | "user!"                 |
      | "user$"                 |
      | "user%"                 |
      | "user^"                 |
      | "user&"                 |
      | "user("                 |
      | "user)"                 |
      | "user="                 |
      | "user+"                 |
      | "user~"                 |
      | "user name"             |
      | "user\tname"            |
      | "👨‍💻coder"             |
      | "\"user\" "             |
      | "'user'"                |

  Scenario: AC6 - Given I am logged in, when I go to the profile page, then I see my username displayed with an “@” in front of it.
    Given there is an existing user with email "jackc@gmail.com" and password "P4$$word" with username "flappy_bird69"
    And I log in with email "jackc@gmail.com" and password "P4$$word"
    When I navigate to my profile page
    Then I see my username "flappy_bird69" displayed with an @ symbol in front of it


    Scenario: AC7  Given I click the edit profile button, when I am redirected to the edit profile page, then I am taken to
    the edit profile page and I see a field to edit my username with my current username pre-filled.
      Given there is an existing user with email "jackc@gmail.com" and password "P4$$word" with username "unique-user001"
      And I log in with email "jackc@gmail.com" and password "P4$$word"
      When I navigate to the edit profile page
      Then I see my username "unique-user001" displayed in a text field


  Scenario: AC8 - Given I am on the registration form, when I enter a username that matches an existing username
  (ignoring case) and click the "Sign Up" button, then I am shown an error message “Usernames must be unique” and the
  account is not created.
    Given I navigate to the account registration page
    And there is an existing user with first name "John", last name "Random", email "random@gmail.com", password "P4$$word" and username "unique-User667"
    When I try to make new user with first name "Jack", last name "Cenat", email "jackc@gmail.com", password "P4$$word" but invalid username "unique-User667" and click the "Sign Up" button
    Then I see an error message saying "Usernames must be unique"
    And no account is created


  Scenario: AC9 - Given I am on the edit profile form, when I enter a username that matches an existing username
  (ignoring case) and click the "Submit" button, then I am shown an error message “Usernames must be unique” and the account is not updated.
    Given there is an existing user with email "bondjames@gmail.com" and password "P4$$word" with username "unique-user007"
    And I log in with email "bondjames@gmail.com" and password "P4$$word"
    And I navigate to the edit profile page
    And there is an existing user with first name "John", last name "Random", email "random@gmail.com", password "P4$$word" and username "unique-User667"
    When I try to edit my details with first name "James", last "Bond", email "bondjames@gmail.com", and invalid username "unique-User667"
    Then I see an error message saying "Usernames must be unique"
    And My details are not updated


  Scenario Outline: AC10 - Given I am on the registration form, when I enter a username that is not between 3 and 32 characters
  and click the "Sign Up" button, then I see an error message saying "Please enter a name between 3 and 32 characters" and no account is created.
    Given I navigate to the account registration page
    When I try to make new user with first name "Jack", last name "Cenat", email "jackc@gmail.com", password "P4$$word" but invalid username <username> and click the "Sign Up" button
    Then I see an error message saying "Please enter a username between 3 and 32 characters"
    And no account is created
    Examples:
      | username                                |
      | "a"                                     |
      | "ab"                                    |
      | "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"     |
      | "averyveryveryverylongusernamethatiswaytoolong4454" |
      | "averyveryve3223323224354676776898764534345445544545454545453323322321322323232323232333545454454ryverylongusernamethatiswaaaaaaaaaytoolong" |


  Scenario Outline: AC11 - Given I am on the edit profile form, when I enter a username that is not between 3 and 32 characters
  and click the "Submit" button, then I see an error message saying "Please enter a username between 3 and 32 characters" and the account is not updated.
    Given there is an existing user with email "bondjames@gmail.com" and password "P4$$word" with username "unique-user007"
    And I log in with email "bondjames@gmail.com" and password "P4$$word"
    And I navigate to the edit profile page
    When I try to edit my details with first name "James", last "Bond", email "bondjames@gmail.com", and invalid username <username>
    Then I see an error message saying "Please enter a username between 3 and 32 characters"
    And My details are not updated
    Examples:
      | username                                |
      | "a"                                     |
      | "ab"                                    |
      | "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"     |
      | "averyveryveryverylongusernamethatiswaytoolong4454" |
      | "averyveryve3223323224354676776898764534345445544545454545453323322321322323232323232333545454454ryverylongusernamethatiswaaaaaaaaaytoolong" |

  Scenario Outline: AC12 - Given I am on the registration form, when I enter a username with capital letters in it and click the "Sign Up"
  button, the account is created and the username is converted to all lowercase.
    Given I navigate to the account registration page
    When I make new user with first name "Jack", last name "Cenat", email "jackc@gmail.com", password "P4$$word" and valid username <username>
    Then The account is created
    And the username is converted to all lowercase
  Examples:
    | username                                                  |
    | "ABBABABABABBBABSBSa"                                     |
    | "userNAMeewdedwqeewe"                                     |
    | "username"                                                |
    | "2212133233243454545"                                     |
    | "Bingo-Bongo"                                             |
    | "daTHINKer"                                               |
    | "SPINIKA6677"                                             |
    | "ZZZ"                                                     |

  Scenario Outline: AC13 - Given I am on the edit profile form, when I enter a username with capital letters in it and click
  the "Submit" button, the account is updated and the username is converted to all lowercase.
    Given there is an existing user with email "bondjames@gmail.com" and password "P4$$word" with username "unique-user007"
    And I log in with email "bondjames@gmail.com" and password "P4$$word"
    And I navigate to the edit profile page
    When I try to edit my details with first name "James", last "Bond", email "bondjames@gmail.com", and username <username>
    Then My details are updated
    And the username is converted to all lowercase
    Examples:
      | username                                                  |
      | "ABBABABABABBBABSBSa"                                     |
      | "userNAMeewdedwqeewe"                                     |
      | "username"                                                |
      | "2212133233243454545"                                     |
      | "Bingo-Bongo"                                             |
      | "daTHINKer"                                               |
      | "SPINIKA6677"                                             |
      | "ZZZ"                                                     |

