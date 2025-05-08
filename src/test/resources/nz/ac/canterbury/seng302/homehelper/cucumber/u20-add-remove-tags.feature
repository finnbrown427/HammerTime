Feature: U20 - As Inaya, I want to be able to tag my renovation records with common tags so that my renovation records are more easily browsable by others interested in those tags.
  Background:
    Given there is an existing user with email "ilovetags@tags.tags" and password "tagstagstags999!!!"
    And there is an existing renovation record with name "test renovation record", description "this is a test renovation record description", and list of tags with names "tag1,tag2,tag3,tag4". The renovation record has no rooms or tasks, for user with email "ilovetags@tags.tags"
    And the user is logged successfully into user "ilovetags@tags.tags" with password "tagstagstags999!!!"

  Scenario: AC8 - Given I see the list of tags on the renovation record, when I click on a little “x” next to the tag, then the tag is removed from the renovation record.
    Given I am on the renovation details page for the existing record, I can see a list of tags with names "tag1,tag2,tag3,tag4"
    When I click a little "x" icon next to the first tag
    Then only that tag is removed both from the ui and from that renovation record