package __ps_5.group_planner.expense.repository;

import __ps_5.group_planner.expense.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findAllByTripGroupIdOrderByIdAsc(Long groupId);

    Optional<Expense> findByIdAndTripGroupId(Long id, Long groupId);
}
