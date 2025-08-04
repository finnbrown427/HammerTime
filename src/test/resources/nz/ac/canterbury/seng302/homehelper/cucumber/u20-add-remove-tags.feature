Feature: U20 - As Inaya, I want to be able to tag my renovation records with common tags so that my renovation records are more easily browsable by others interested in those tags.
  Background:
    Given there is an existing user with email "ilovetags@tags.tags" and password "tagstagstags999!!!" with username "taglover"
    And there is an existing renovation record with name "test renovation record", description "this is a test renovation record description", and list of tags with names "tag1,tag2,tag3,tag4". The renovation record has no rooms or tasks, for user with email "ilovetags@tags.tags"
    And the user is logged successfully into user "ilovetags@tags.tags" with password "tagstagstags999!!!"

  Scenario: AC8 - Given I see the list of tags on the renovation record, when I click on a little “x” next to the tag, then the tag is removed from the renovation record.
    Given I am on the renovation details page for the existing record, I can see a list of tags with names "tag1,tag2,tag3,tag4"
    When I click a little "x" icon next to the first tag
    Then only that tag is removed both from the ui and from that renovation record


  Scenario: AC2 -  Given I want to add a tag, when I input tags made of only special characters or numbers, then I see
    an error message telling me that “tags must contain letters”, and the tag is not added to the renovation
    record.
      Given I am on the renovation details page for the existing record, I can see a list of tags with names "tag1,tag2,tag3,tag4"
      When I add the invalid tag "1234"
      Then an error message saying "Tags must contain letters" is displayed
      And the tag is not added to the renovation record with name "test renovation record"

  Scenario: AC3 - Given I am on the renovation record details page for a public renovation record, then I can see a
  list of tags that the renovation has been marked with by its owner.
    Given there is an existing user with email "ilovetagsmore@tags.tags" and password "tagstagstagsagain999!!!" with username "taglover2"
    And there is an existing renovation record with name "test public renovation record", description "this is a test public renovation record description", and list of tags with names "test tag one,test tag two". The renovation record has no rooms or tasks, for user with email "ilovetagsmore@tags.tags"
    And  renovation record with name "test public renovation record" is marked as public.
    When I am logged in as user with email "ilovetags@tags.tags" and password "tagstagstags999!!!" and view the public record
    Then I can see tags with names "test tag one" and "test tag two"

    Scenario: AC5 - Given I want to add a tag to my renovation record, when there are five tags associated to that
    renovation record, then I cannot add another tag.
      Given I am on the renovation details page for the existing record, I can see a list of tags with names "tag1,tag2,tag3,tag4"
      And I add "tag5" to renovation record "test renovation record"
      When I try to add "tag6" to renovation record "test renovation record"
      Then The tag is not added to renovation record "test renovation record"
      And error message "You can only have 5 tags per renovation record" is displayed


#   Commented out until we have Selenium or similar to interact with the frontend of the website to test features such as user entering input and autocomplete showing results

#  Scenario: AC1 - Given I am on the renovation record details page for a record I own, when I start typing in the tag field, then there is auto completion showing existing tags that match my input.
#    Given I am on the renovation details page for the existing record, I can see a list of tags with names "tag1,tag2,tag3,tag4"
#    And there are also tags with names "tag5" and "tag6" stored in the system
#    When I type "t" into the input field
#    Then "tag5" and "tag6" are shown in the autocomplete fields.

#    Scenario: AC4 - Given I see autocomplete options, when I click on one suggestion, then that tag should be added to
#    my renovation record and the textbox cleared.
#      Given I am on the renovation details page for the existing record, I can see a list of tags with names "tag1,tag2,tag3,tag4"
#      And there are also tags with names "tag5" and "tag6" stored in the system
#      And I type "t" into the input field
#      And "tag5" and "tag6" are shown in the autocomplete fields
#      When I click on "tag5"
#      Then the input is cleared
#      And "tag5" is added to renovation record "test renovation record"
#
#
#    Scenario: AC6.1 - Given I have typed in a partial tag, when there are no existing tags that match, then I am shown the
#    message “No matching tags” in place of the autocompletion options.
#      Given I am on the renovation details page for the existing record, I can see a list of tags with names "tag1,tag2,tag3,tag4"
#      And "ff" is not part of any tags in the tag list saved
#      When I type in the string "ff"
#      Then Error Message "No matching tags" is displayed to the user
#
#      Scenario: AC6.2 - Given I have typed in a partial tag, when there are no existing tags that match, and I am shown the
#      message “No matching tags” in place of the autocompletion options, then I can add this new tag, and this
#      tag is added to the autocompletion list for future usage by other users, and the tag is stored in lower
#      case.
#        Given I am on the renovation details page for the existing record, I can see a list of tags with names "tag1,tag2,tag3,tag4"
#        And "ff" is not part of any tags in the tag list saved
#        And I type in "ff"
#        And Message for error "No matching tags" is displayed
#        When I click the "+" button
#        Then this tag is added to the database in lowercase
#        And The tag appears in the autocomplete list when "f" is typed

#      Scenario: AC7 - Given I see autocomplete options, when I use mix cased words, then the matching tags are case
#      insensitive.
#        Given I am on the renovation details page for the existing record, I can see a list of tags with names "tag1,tag2,tag3,tag4"
#        And there are also tags with names "tag5" and "tag6" stored in the system
#        And I type "T" into the input field
#        Then The suggestions include "tag5" and "tag6"