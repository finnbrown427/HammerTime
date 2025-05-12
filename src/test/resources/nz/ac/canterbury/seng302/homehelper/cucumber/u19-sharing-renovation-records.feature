Feature: U19 - As Inaya, I want to be able to make my renovation record public so that I can share my
  progress with others

  Scenario: AC1.2 - Given I am logged in to an existing account and on the renovation record details page, I can see and click a
  button labelled "Make my renovation record public", then my renovation record will be visible in the browse renovations
  page
    Given I create a new user with first name "Inaya", last name "Test", email "inaya@example.com" and password "P4$$WORD!" and confirm the account
    And I am logged in as "inaya@example.com" with password "P4$$WORD!"
    And I have a renovation record titled "Kitchen Reno" that I own
    When I am on the renovation details page, I can see a checkbox labelled "Make my renovation record public"
    And I check the checkbox
    Then The renovation record titled "Kitchen Reno" is visible in the browse renovations page

