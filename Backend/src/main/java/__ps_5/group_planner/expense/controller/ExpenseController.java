package __ps_5.group_planner.expense.controller;

import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.expense.dto.ExpenseDto;
import __ps_5.group_planner.expense.dto.ExpenseSummaryDto;
import __ps_5.group_planner.expense.request.CreateExpenseRequest;
import __ps_5.group_planner.expense.request.CreateSummaryRequest;
import __ps_5.group_planner.expense.request.UpdateExpenseRequest;
import __ps_5.group_planner.expense.request.UpdateSummaryRequest;
import __ps_5.group_planner.expense.service.ExpenseService;
import __ps_5.group_planner.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/group/{groupId}/expenses")
@Tag(name = "Expense Controller", description = "Expense manager of a group: who owes whom, plus the group's budget and total spent. Only members of the group can use these endpoints")
public class ExpenseController {
    private final ExpenseService expenseService;


    @GetMapping
    @Operation(summary = "Get a group's expenses", description = "Returns every expense (sender, receiver, amount) of the group")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Expenses found",
                    content = @Content(schema = @Schema(implementation = ExpenseDto.class, type = "array"))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a member of the group"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Group not found")
    })
    public ResponseEntity<ApiResponse> getExpenses(
            @PathVariable Long groupId,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            List<ExpenseDto> result = expenseService.getExpenses(groupId, currentUser.getId());
            return ResponseEntity.ok(new ApiResponse("Expenses found", result));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @GetMapping("/summary")
    @Operation(summary = "Get the budget and total spent", description = "Returns the group's groupBudget and totalSpent as strings. A summary of 0.00 / 0.00 is created the first time")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Summary found",
                    content = @Content(schema = @Schema(implementation = ExpenseSummaryDto.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a member of the group"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Group not found")
    })
    public ResponseEntity<ApiResponse> getSummary(
            @PathVariable Long groupId,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            ExpenseSummaryDto result = expenseService.getSummary(groupId, currentUser.getId());
            return ResponseEntity.ok(new ApiResponse("Summary found", result));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PostMapping("/summary")
    @Operation(summary = "Set the budget (and optionally total spent)", description = "Creates the group's summary or overwrites it. groupBudget is required, totalSpent is optional. Money is a string like 500 or 500.00")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Summary saved",
                    content = @Content(schema = @Schema(implementation = ExpenseSummaryDto.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request body"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a member of the group"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Group not found")
    })
    public ResponseEntity<ApiResponse> createSummary(
            @PathVariable Long groupId,
            @Valid @RequestBody CreateSummaryRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            ExpenseSummaryDto result = expenseService.createSummary(groupId, currentUser.getId(), request);
            return ResponseEntity.ok(new ApiResponse("Summary saved", result));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PutMapping("/summary")
    @Operation(summary = "Edit the budget and/or total spent", description = "Changes only the fields that are sent (groupBudget, totalSpent or both). Use it to correct the total by hand")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Summary updated",
                    content = @Content(schema = @Schema(implementation = ExpenseSummaryDto.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request body"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a member of the group"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Group not found")
    })
    public ResponseEntity<ApiResponse> updateSummary(
            @PathVariable Long groupId,
            @Valid @RequestBody UpdateSummaryRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            ExpenseSummaryDto result = expenseService.updateSummary(groupId, currentUser.getId(), request);
            return ResponseEntity.ok(new ApiResponse("Summary updated", result));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @GetMapping("/{expenseId}")
    @Operation(summary = "Get one expense", description = "Returns a single expense of the group by its ID")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Expense found",
                    content = @Content(schema = @Schema(implementation = ExpenseDto.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a member of the group"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Group or expense not found")
    })
    public ResponseEntity<ApiResponse> getExpense(
            @PathVariable Long groupId,
            @PathVariable Long expenseId,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            ExpenseDto result = expenseService.getExpense(groupId, expenseId, currentUser.getId());
            return ResponseEntity.ok(new ApiResponse("Expense found", result));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PostMapping
    @Operation(summary = "Add an expense", description = "Adds a sender-owes-receiver expense. Sender and receiver must be different usernames of members of the group. The amount is added to totalSpent")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Expense added",
                    content = @Content(schema = @Schema(implementation = ExpenseDto.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request body"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a member of the group"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Group not found")
    })
    public ResponseEntity<ApiResponse> createExpense(
            @PathVariable Long groupId,
            @Valid @RequestBody CreateExpenseRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            ExpenseDto result = expenseService.createExpense(groupId, currentUser.getId(), request);
            return ResponseEntity.ok(new ApiResponse("Expense added", result));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PutMapping("/{expenseId}")
    @Operation(summary = "Edit an expense", description = "Updates only the fields that are sent. A new amount adjusts totalSpent by the difference")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Expense updated",
                    content = @Content(schema = @Schema(implementation = ExpenseDto.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request body"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a member of the group"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Group or expense not found")
    })
    public ResponseEntity<ApiResponse> updateExpense(
            @PathVariable Long groupId,
            @PathVariable Long expenseId,
            @Valid @RequestBody UpdateExpenseRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            ExpenseDto result = expenseService.updateExpense(groupId, expenseId, currentUser.getId(), request);
            return ResponseEntity.ok(new ApiResponse("Expense updated", result));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @DeleteMapping("/{expenseId}")
    @Operation(summary = "Delete an expense", description = "Removes the expense and subtracts its amount from totalSpent")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Expense deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a member of the group"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Group or expense not found")
    })
    public ResponseEntity<ApiResponse> deleteExpense(
            @PathVariable Long groupId,
            @PathVariable Long expenseId,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            expenseService.deleteExpense(groupId, expenseId, currentUser.getId());
            return ResponseEntity.ok(new ApiResponse("Expense deleted", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }
}