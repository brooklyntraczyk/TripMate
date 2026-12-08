package __ps_5.group_planner.expense.dto;

import lombok.Data;

@Data
public class ExpenseSummaryDto {
    private Long groupId;
    // money is sent as a string with two decimals, for example "125.50"
    private String groupBudget;
    private String totalSpent;
}
