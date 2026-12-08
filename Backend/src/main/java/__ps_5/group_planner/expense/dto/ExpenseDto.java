package __ps_5.group_planner.expense.dto;

import lombok.Data;

@Data
public class ExpenseDto {
    private Long id;
    private Long groupId;
    private String sender;
    private String receiver;
    private double amount;
}
