Feature: U19 - As Inaya, I want to be able to make my renovation record public so that I can share my
  progress with others

  Scenario: AC1.2 - Given I am logged in to an existing account and on the renovation record details page, I can see a
  button labelled "Make mt renovation record public", then my renovation record will be visible in the browse renovations
  page
    Given I am logged in as "inaya@example.com" with password "P4$$WORD!"
    And I have a renovation record titled "Kitchen Reno" that I own
    And I am on the renovation record details page for "Kitchen Reno"
    When I check the checkbox labelled "Make my renovation record public"
    Then the renovation record titled "Kitchen Reno" is visible in the browse renovations page

