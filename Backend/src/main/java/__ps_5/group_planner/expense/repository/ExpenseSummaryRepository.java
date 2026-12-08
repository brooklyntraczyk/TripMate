package __ps_5.group_planner.expense.repository;

import __ps_5.group_planner.expense.entity.ExpenseSummary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ExpenseSummaryRepository extends JpaRepository<ExpenseSummary, Long> {
    Optional<ExpenseSummary> findByTripGroupId(Long groupId);
}
