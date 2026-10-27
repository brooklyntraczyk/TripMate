package __ps_5.group_planner.admin.mapper;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.admin.dto.AdminUserDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AdminMapper {
    AdminUserDto toDto(Account account);
}