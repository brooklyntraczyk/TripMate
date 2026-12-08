package __ps_5.group_planner.expense.service;

import __ps_5.group_planner.expense.dto.ExpenseDto;
import __ps_5.group_planner.expense.dto.ExpenseSummaryDto;
import __ps_5.group_planner.expense.entity.Expense;
import __ps_5.group_planner.expense.entity.ExpenseSummary;
import __ps_5.group_planner.expense.mapper.ExpenseMapper;
import __ps_5.group_planner.expense.repository.ExpenseRepository;
import __ps_5.group_planner.expense.repository.ExpenseSummaryRepository;
import __ps_5.group_planner.expense.request.CreateExpenseRequest;
import __ps_5.group_planner.expense.request.CreateSummaryRequest;
import __ps_5.group_planner.expense.request.UpdateExpenseRequest;
import __ps_5.group_planner.expense.request.UpdateSummaryRequest;
import __ps_5.group_planner.group.entity.TripGroup;
import __ps_5.group_planner.group.repository.TripGroupRepository;
import __ps_5.group_planner.many_to_many_entities.AccountTripGroup;
import __ps_5.group_planner.many_to_many_entities.AccountTripGroupRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Expense manager for a group: who owes whom, plus the group's budget and running total.
 * Every member of the group can read and change everything.
 */
@Service
@RequiredArgsConstructor
public class ExpenseService {
    private final ExpenseRepository expenseRepository;
    private final ExpenseSummaryRepository expenseSummaryRepository;
    private final TripGroupRepository tripGroupRepository;
    private final AccountTripGroupRepository accountTripGroupRepository;
    private final ExpenseMapper expenseMapper;

    // ---------- expenses ----------

    @Transactional
    public List<ExpenseDto> getExpenses(Long groupId, Long accountId) throws EntityNotFoundException, AccessDeniedException {
        TripGroup group = findGroup(groupId);
        verifyGroupMember(group, accountId);

        return expenseRepository.findAllByTripGroupIdOrderByIdAsc(groupId).stream()
                .map(expenseMapper::toDto)
                .toList();
    }

    @Transactional
    public ExpenseDto getExpense(Long groupId, Long expenseId, Long accountId) throws EntityNotFoundException, AccessDeniedException {
        TripGroup group = findGroup(groupId);
        verifyGroupMember(group, accountId);

        return expenseMapper.toDto(findExpense(groupId, expenseId));
    }

    @Transactional
    public ExpenseDto createExpense(Long groupId, Long accountId, CreateExpenseRequest request)
            throws EntityNotFoundException, AccessDeniedException, IllegalArgumentException {
        TripGroup group = findGroup(groupId);
        verifyGroupMember(group, accountId);

        request.setSender(request.getSender().trim());
        request.setReceiver(request.getReceiver().trim());
        validatePeople(group, request.getSender(), request.getReceiver());

        Expense expense = expenseMapper.toEntity(request);
        expense.setTripGroup(group);
        Expense saved = expenseRepository.save(expense);

        ExpenseSummary summary = findOrCreateSummary(group);
        summary.setTotalSpent(add(summary.getTotalSpent(), saved.getAmount()));
        expenseSummaryRepository.save(summary);

        return expenseMapper.toDto(saved);
    }

    @Transactional
    public ExpenseDto updateExpense(Long groupId, Long expenseId, Long accountId, UpdateExpenseRequest request)
            throws EntityNotFoundException, AccessDeniedException, IllegalArgumentException {
        TripGroup group = findGroup(groupId);
        verifyGroupMember(group, accountId);

        if (request.getSender() != null && request.getSender().isBlank()) {
            throw new IllegalArgumentException("sender cannot be blank");
        }
        if (request.getReceiver() != null && request.getReceiver().isBlank()) {
            throw new IllegalArgumentException("receiver cannot be blank");
        }

        Expense expense = findExpense(groupId, expenseId);
        double oldAmount = expense.getAmount();

        String sender = request.getSender() != null ? request.getSender().trim() : expense.getSender();
        String receiver = request.getReceiver() != null ? request.getReceiver().trim() : expense.getReceiver();
        validatePeople(group, sender, receiver);

        expenseMapper.updateEntityFromRequest(request, expense);
        expense.setSender(sender);
        expense.setReceiver(receiver);
        Expense saved = expenseRepository.save(expense);

        if (saved.getAmount() != oldAmount) {
            ExpenseSummary summary = findOrCreateSummary(group);
            summary.setTotalSpent(add(summary.getTotalSpent(), saved.getAmount() - oldAmount));
            expenseSummaryRepository.save(summary);
        }

        return expenseMapper.toDto(saved);
    }

    @Transactional
    public void deleteExpense(Long groupId, Long expenseId, Long accountId) throws EntityNotFoundException, AccessDeniedException {
        TripGroup group = findGroup(groupId);
        verifyGroupMember(group, accountId);

        Expense expense = findExpense(groupId, expenseId);
        ExpenseSummary summary = findOrCreateSummary(group);
        summary.setTotalSpent(add(summary.getTotalSpent(), -expense.getAmount()));
        expenseSummaryRepository.save(summary);

        expenseRepository.delete(expense);
    }

    // ---------- summary (budget + total spent) ----------

    @Transactional
    public ExpenseSummaryDto getSummary(Long groupId, Long accountId) throws EntityNotFoundException, AccessDeniedException {
        TripGroup group = findGroup(groupId);
        verifyGroupMember(group, accountId);

        return toSummaryDto(groupId, findOrCreateSummary(group));
    }

    /** Sets the group's budget (required) and optionally the total spent. Creates the summary if it does not exist yet. */
    @Transactional
    public ExpenseSummaryDto createSummary(Long groupId, Long accountId, CreateSummaryRequest request)
            throws EntityNotFoundException, AccessDeniedException {
        TripGroup group = findGroup(groupId);
        verifyGroupMember(group, accountId);

        ExpenseSummary summary = findOrCreateSummary(group);
        summary.setGroupBudget(parseMoney(request.getGroupBudget()));
        if (request.getTotalSpent() != null) {
            summary.setTotalSpent(parseMoney(request.getTotalSpent()));
        }
        return toSummaryDto(groupId, expenseSummaryRepository.save(summary));
    }

    /** Changes only the fields that are sent. */
    @Transactional
    public ExpenseSummaryDto updateSummary(Long groupId, Long accountId, UpdateSummaryRequest request)
            throws EntityNotFoundException, AccessDeniedException, IllegalArgumentException {
        TripGroup group = findGroup(groupId);
        verifyGroupMember(group, accountId);

        if (request.getGroupBudget() == null && request.getTotalSpent() == null) {
            throw new IllegalArgumentException("send groupBudget, totalSpent or both");
        }

        ExpenseSummary summary = findOrCreateSummary(group);
        if (request.getGroupBudget() != null) {
            summary.setGroupBudget(parseMoney(request.getGroupBudget()));
        }
        if (request.getTotalSpent() != null) {
            summary.setTotalSpent(parseMoney(request.getTotalSpent()));
        }
        return toSummaryDto(groupId, expenseSummaryRepository.save(summary));
    }

    // ---------- helpers ----------

    private TripGroup findGroup(Long groupId) {
        return tripGroupRepository.findById(groupId)
                .orElseThrow(() -> new EntityNotFoundException("Group with id " + groupId + " was not found"));
    }

    private Expense findExpense(Long groupId, Long expenseId) {
        return expenseRepository.findByIdAndTripGroupId(expenseId, groupId)
                .orElseThrow(() -> new EntityNotFoundException("Expense with id " + expenseId + " was not found in this group"));
    }

    private ExpenseSummary findOrCreateSummary(TripGroup group) {
        return expenseSummaryRepository.findByTripGroupId(group.getId()).orElseGet(() -> {
            ExpenseSummary summary = new ExpenseSummary();
            summary.setTripGroup(group);
            summary.setGroupBudget(0);
            summary.setTotalSpent(0);
            return expenseSummaryRepository.save(summary);
        });
    }

    private void verifyGroupMember(TripGroup group, Long accountId) {
        boolean isOwner = group.getOwner() != null && group.getOwner().getId().equals(accountId);
        if (!isOwner && !accountTripGroupRepository.existsByTripGroupIdAndAccountId(group.getId(), accountId)) {
            throw new AccessDeniedException("You are not a member of this group");
        }
    }

    /** Both people must be members of the group and they must be different people. */
    private void validatePeople(TripGroup group, String sender, String receiver) {
        if (sender.equals(receiver)) {
            throw new IllegalArgumentException("sender and receiver must be different people");
        }
        Set<String> members = new HashSet<>();
        if (group.getOwner() != null) {
            members.add(group.getOwner().getUsername());
        }
        for (AccountTripGroup link : group.getAccounts()) {
            members.add(link.getAccount().getUsername());
        }
        if (!members.contains(sender)) {
            throw new IllegalArgumentException("sender '" + sender + "' is not a member of this group");
        }
        if (!members.contains(receiver)) {
            throw new IllegalArgumentException("receiver '" + receiver + "' is not a member of this group");
        }
    }

    private double parseMoney(String value) {
        return new BigDecimal(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    /** Adds (or subtracts, when negative) and rounds to cents. The total never goes below zero. */
    private double add(double total, double change) {
        BigDecimal result = BigDecimal.valueOf(total).add(BigDecimal.valueOf(change)).setScale(2, RoundingMode.HALF_UP);
        return result.signum() < 0 ? 0 : result.doubleValue();
    }

    private ExpenseSummaryDto toSummaryDto(Long groupId, ExpenseSummary summary) {
        ExpenseSummaryDto dto = new ExpenseSummaryDto();
        dto.setGroupId(groupId);
        dto.setGroupBudget(format(summary.getGroupBudget()));
        dto.setTotalSpent(format(summary.getTotalSpent()));
        return dto;
    }

    private String format(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
