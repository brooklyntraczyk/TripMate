package __ps_5.group_planner.expense.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateExpenseRequest {
    @NotBlank(message = "sender is required")
    @Size(max = 100, message = "sender must be 100 characters or less")
    private String sender;

    @NotBlank(message = "receiver is required")
    @Size(max = 100, message = "receiver must be 100 characters or less")
    private String receiver;

    @jakarta.validation.constraints.NotNull(message = "amount is required")
    @DecimalMin(value = "0.01", message = "amount must be at least 0.01")
    private Double amount;
}
