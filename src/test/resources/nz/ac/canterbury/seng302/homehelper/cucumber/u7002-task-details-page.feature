Feature: U7002 - As Kaia, I want to see information about my renovation record tasks so that I can refer to the details later.
  Background:
    Given there is an existing user with email "ilovetasks@tasks.tasks" and password "taskstasksTasks1!!!" with username "tasklover69"
    And there is an existing public renovation record with name "test renovation record", description "this is a test renovation record description", and no tags. The renovation record has no rooms or tasks, for user with email "ilovetasks@tasks.tasks"
    And user "ilovetasks@tasks.tasks" adds a task with name "test task" and description "test task description" to their existing renovation record
    And the user is logged successfully into user "ilovetasks@tasks.tasks" with password "taskstasksTasks1!!!"

  Scenario: AC7 - Given I am on the task details page, when I press a button named 'Back to Renovation', then I am taken back to the Renovation Record Details page that is linked to the task and the task pagination remains the same.
    Given I am on the task details page for the task with name "test task" linked
    And I click the back to renovation record button
    Then I am taken back to the Renovation Record Details page for the renovation record with name "test renovation record"

  Scenario: AC7.1 - Given I was previously searching, when I press a button named 'Back to Renovation', then I am taken back to the Renovation Record Details page that is linked to the task and the "Back to search results" button is still there and remembers where I was previously searching
    Given I have previously searched for public renovation records with query "test" on page 3
    When I am on the task details page for the task with name "test task" linked from search
    And I click the back to renovation record button
    Then I am taken back to the Renovation Record Details page for the renovation record with name "test renovation record" and there is a back to search results button
    And the back to search results button remembers my previous query "test" and page number 3