package __ps_5.group_planner.admin.mapper;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.admin.dto.AdminUserDto;
import __ps_5.group_planner.admin.dto.ReportDto;
import __ps_5.group_planner.admin.entity.Report;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AdminMapper {
    AdminUserDto toDto(Account account);
    ReportDto toDto(Report report);
}
