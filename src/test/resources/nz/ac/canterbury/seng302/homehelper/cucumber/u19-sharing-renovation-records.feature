Feature: U19 - As Inaya, I want to be able to make my renovation record public so that I can share my
  progress with others

  Background:
    Given I create a new user with first name "Inaya", last name "Test", email "inaya@example.com" and password "P4$$WORD!" and confirm the account

  #TODO WHEN FEATURE IMPLEMENTED:
#  Scenario: AC1.1 - Given I am logged in to an existing account and on the renovation record details page, I can see and click a
#  button labelled "Make my renovation record public", then my renovation record will be visible in the search renovations results
#  page
#    And I am logged in as "inaya@example.com" with password "P4$$WORD!"
#    And I have a renovation record titled "Kitchen Reno" that I own
#    When I am on the renovation details page, I can see a checkbox labelled "Make my renovation record public"
#    And I check the checkbox
#    Then The renovation record titled "Kitchen Reno" is visible in the search renovations results page

  Scenario: AC1.2 - Given I am logged in to an existing account and on the renovation record details page, I can see and click a
  button labelled "Make my renovation record public", then my renovation record will be visible in the browse renovations
  page
    Given I am logged in as "inaya@example.com" with password "P4$$WORD!"
    And I have a renovation record titled "Kitchen Reno" that I own
    When I am on the renovation details page, I can see a checkbox labelled "Make my renovation record public"
    And I check the checkbox
    Then The renovation record titled "Kitchen Reno" is visible in the browse renovations page

      #TODO WHEN FEATURE IMPLEMENTED:
#  Scenario: AC2.1 - Given I am on the renovation record details page for a record I own and have already marked as
#  public, when I uncheck the checkbox labelled “Make my renovation record public”, then my renovation record will no
#  longer be visible in search results from other users, but it will remain visible in my search results.
#    And I am logged in as "inaya@example.com" with password "P4$$WORD!"
#    And I have a renovation record titled "Kitchen Reno" that I own
#    When I am on the renovation details page, I can see a checkbox labelled "Make my renovation record public"
#    And I uncheck the checkbox
#    Then The renovation record titled "Kitchen Reno" is not visible in the search renovations results page

  Scenario: AC2.2 - Given I am on the renovation record details page for a record I own and have already marked as
  public, when I uncheck the checkbox labelled “Make my renovation record public”, then my renovation record will no
  longer be visible in search results from other users, but it will remain visible in my search results.
    Given I am logged in as "inaya@example.com" with password "P4$$WORD!"
    And I have a renovation record titled "Kitchen Reno" that I own
    When I am on the renovation details page, I can see a checkbox labelled "Make my renovation record public"
    And I uncheck the checkbox
    Then The renovation record titled "Kitchen Reno" is not visible in the browse renovations page

  Scenario Outline: AC3.1 - Given I am anywhere on the system when I click a “Browse renovations” button, I am taken to the
    browse renovations page
    When I successfully log into user "inaya@example.com" with password "P4$$WORD!"
    Then I can see a button called "Browse Renovations" on the <Page> page
    Examples:
      | Page                      |
      | "/main"                   |
      | "/profile"                |
      | "/myRenovations"          |
      | "/browseRenovationsPage"  |
      | "/createRenovationRecord" |

  Scenario: AC3.2 - Given I am anywhere on the system
    When I am logged in as "inaya@example.com" with password "P4$$WORD!"
    And I create records at different times
    Then I can see a button called "Browse Renovations" on the <Page> page and records are sorted by more recently created ones in descending order

  Scenario: AC9.1 - Given I see the list of public renovation records, when I click on a renovation record that I own,
  then I see the details of that renovation record and buttons to edit the details of the record.
    Given I am logged in as "inaya@example.com" with password "P4$$WORD!"
    And I have a renovation record titled "Kitchen Reno" that I own
    And I am on the renovation details page, I can see a checkbox labelled "Make my renovation record public"
    And I check the checkbox
    When I am on the browse renovations page, I click on the renovation record titled "Kitchen Reno"
    Then I am taken to the renovation details page for Kitchen Reno and I can see edit buttons for the renovation record named "Kitchen Reno"

  Scenario: AC9.2 - Given I see the list of public renovation records, when I click on a renovation record that I do not own,
  then I see the details of that renovation record but no buttons to edit the details of the record.
    Given I am logged in as "inaya@example.com" with password "P4$$WORD!"
    And There exists a public renovation record titled "Kitchen Reno" that I do not own
    When I am on the browse renovations page, I click on the renovation record titled "Kitchen Reno"
    Then I am taken to the renovation details page for Kitchen Reno and I cannot see edit buttons for the renovation record named "Kitchen Reno"

    Scenario: AC10 - Given I see a renovation record I found from a search, when I click a “Back to search results”
    button, then I see the list of renovation records at the exact same page I was before clicking on that renovation record to see its details.
      Given I am logged in as "inaya@example.com" with password "P4$$WORD!"
      And I have a renovation record titled "Kitchen Reno" that I own
      And I am on page 3 of the search results page
      And The current search query is "Room"
      When I click on a renovation record then click the Back To Search Results button
      Then I am taken back to the search results page and I am still on page 3 of the search results page with the same search query "Room"