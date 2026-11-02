package __ps_5.group_planner.guide.mapper;

import __ps_5.group_planner.guide.dto.GuideDto;
import __ps_5.group_planner.guide.entity.Guide;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface GuideMapper {
    @Mapping(target = "guideUsers",
            expression = "java(guide.getGuideUsers().stream().map(a -> a.getUsername()).toList())")
    GuideDto toDto(Guide guide);
}