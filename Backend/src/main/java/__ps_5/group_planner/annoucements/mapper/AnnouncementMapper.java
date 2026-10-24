package __ps_5.group_planner.annoucements.mapper;

import __ps_5.group_planner.annoucements.dto.AnnouncementDto;
import __ps_5.group_planner.annoucements.entity.Announcement;
import __ps_5.group_planner.annoucements.request.CreateAnnouncementRequest;
import __ps_5.group_planner.annoucements.request.UpdateAnnouncementRequest;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface AnnouncementMapper {
    Announcement toEntity(CreateAnnouncementRequest request);
    AnnouncementDto toDto(Announcement announcement);
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(UpdateAnnouncementRequest request, @MappingTarget Announcement announcement);
}
