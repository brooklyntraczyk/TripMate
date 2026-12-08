package __ps_5.group_planner.expense.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CreateSummaryRequest {
    @NotBlank(message = "groupBudget is required")
    @Pattern(regexp = "^\\d{1,9}(\\.\\d{1,2})?$", message = "groupBudget must be a positive number like 500 or 500.00")
    private String groupBudget;

    // optional; when it is left out the existing total (or 0) is kept
    @Pattern(regexp = "^\\d{1,9}(\\.\\d{1,2})?$", message = "totalSpent must be a positive number like 125 or 125.50")
    private String totalSpent;
}
