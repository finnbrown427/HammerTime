Feature: U16 - As Kaia, I want to add icon to my tasks so that I can identify them quickly in my renovation record

  Background:
    Given I create a user with first name "Inaya", last name "Test", email "inaya@example.com" and password "P4$$WORD!" and confirm the account
    And I have an owned renovation record titled "Bathroom Reno" with a task
    And I am on the edit renovation task page

  Scenario: AC2 - Given I have selected an icon for a task, when I confirm my choice, then the selected icon is displayed
  together with the task and saved to the database
    When I select a new icon and click confirm
    Then The selected icon updated for the task

  Scenario: AC3.2 - Given I have selected an icon for a task, when I click the remove button, then the selected icon is removed
    and the default icon (wrench) is displayed
    And I select a new icon and click confirm
    When I click the remove button
    Then The selected icon is removed and the default icon (wrench) is displayed