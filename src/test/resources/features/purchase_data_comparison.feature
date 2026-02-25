Feature: Purchase Data Comparison
  As a QA engineer
  I want to compare purchase quantities between Purchase and Total_Purchase tables
  So that I can verify data consistency

  Scenario: Verify Purchase quantity matches Total Purchase delivery quantity
    Given I have a database connection
    When I query PUS_Qty from Purchase table with PUS_Typ "High" and PUS_Dte "20260215" and PUS_Num "789332"
    And I query TPS_Dly_Qty from Total_Purchase table with TPS_Dte "20260215" and TPS_Num "789332"
    Then the PUS_Num should match TPS_Num
    And the PUS_Dte should match TPS_Dte
    And the comparison result should be "Success"

  Scenario Outline: Verify Purchase data comparison for multiple records
    Given I have a database connection
    When I query PUS_Qty from Purchase table with PUS_Typ "<purchaseType>" and PUS_Dte "<date>" and PUS_Num "<purchaseNumber>"
    And I query TPS_Dly_Qty from Total_Purchase table with TPS_Dte "<date>" and TPS_Num "<purchaseNumber>"
    Then the PUS_Num should match TPS_Num
    And the PUS_Dte should match TPS_Dte
    And the comparison result should be "<expectedResult>"

    Examples:
      | purchaseType | date     | purchaseNumber | expectedResult |
      | High         | 20260215 | 789332         | Success        |
      | Medium       | 20260214 | 789333         | Success        |
      | Low          | 20260213 | 789334         | Success        |