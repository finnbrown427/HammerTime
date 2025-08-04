Feature: U21 - As Inaya, I want to be able to know when I input an inappropriate tag so that the system remains free from inappropriate language.

  Background:
    Given there is an existing user with email "ilovetags@tags.tags" and password "tagstagstags999!!!" with username "taglover55"
    And there is an existing renovation record with name "test renovation record", description "this is a test renovation record description", and list of tags with names "tag1,tag2,tag3,tag4". The renovation record has no rooms or tasks, for user with email "ilovetags@tags.tags"
    And the user is logged successfully into user "ilovetags@tags.tags" with password "tagstagstags999!!!"

  Scenario Outline: AC1 - Given I type a tag for a renovation record, when I try to input an inappropriate word (e.g., swearing), then my tag is not added to the renovation record, and I receive an error message telling me that my tag is not following the system language standards.
    Given I am on the renovation details page for the existing record, I can see a list of tags with names "tag1,tag2,tag3,tag4"
    When I input a tag with inappropriate name <inappropriate_tag>
    Then the tag with name <inappropriate_tag> is not added to the renovation record, and I receive an error message telling me that my tag is not following the system language standards
    Examples:
      | inappropriate_tag |
      | "fuck"            |
      | "shit"            |
      | "fuckface"        |
      | "fucking"         |
      | "asshole"         |
      | "ass monkey"      |

  Scenario Outline: AC2 - Given I type a tag for a renovation record, when I try to input an inappropriate word, and I try to use slight variations to hide the actual word (e.g., sh*t), then my tag is not added to the renovation record, and I receive an error message telling me that my tag is not following the system language standards.
    Given I am on the renovation details page for the existing record, I can see a list of tags with names "tag1,tag2,tag3,tag4"
    When I input a tag with inappropriate name <inappropriate_tag>
    Then the tag with name <inappropriate_tag> is not added to the renovation record, and I receive an error message telling me that my tag is not following the system language standards
    Examples:
      | inappropriate_tag |
      | "f*ck"            |
      | "sh@t"            |
      | "sh1t"            |
      | "shIt"            |
      | "f*ckface"        |
      | "5hit"            |
      | "Ässhole"         |
      | "!Ässhole"         |
      | "fück"            |
      | "shīt"            |
