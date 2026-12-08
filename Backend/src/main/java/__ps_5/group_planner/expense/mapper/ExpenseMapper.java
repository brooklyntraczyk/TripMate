package __ps_5.group_planner.expense.mapper;

import __ps_5.group_planner.expense.dto.ExpenseDto;
import __ps_5.group_planner.expense.entity.Expense;
import __ps_5.group_planner.expense.request.CreateExpenseRequest;
import __ps_5.group_planner.expense.request.UpdateExpenseRequest;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface ExpenseMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tripGroup", ignore = true)
    Expense toEntity(CreateExpenseRequest request);

    @Mapping(source = "tripGroup.id", target = "groupId")
    ExpenseDto toDto(Expense expense);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE) // skip nulls
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tripGroup", ignore = true)
    void updateEntityFromRequest(UpdateExpenseRequest request, @MappingTarget Expense expense);
}
