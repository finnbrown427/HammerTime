Feature: As Inaya, I want to control the visibility of my profile, so that I cannot start a live stream unintentionally while my profile is set to private.

  Background:
    Given there is an existing user with email "billy@example.com" and password "P@ssword1" with username "Publicity"
    And I successfully log into user "billy@example.com" with password "P@ssword1"

  Scenario: AC1 Set profile visibility to public
    Given the user is viewing the profile page
    When the user sets the profile visibility to "public"
    Then the user should see an open lock icon
    And the profile should be set to "public"

  Scenario: AC2 Set profile visibility to private from public
    Given the user is viewing the profile page
    When the user sets the profile visibility to "public"
    And the user sets the profile visibility to "private"
    Then the user should see an closed lock icon
    And the profile should be set to "private"


