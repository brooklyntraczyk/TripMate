package __ps_5.group_planner.admin.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ReportDto {
    private Long id;
    private String title;
    private String message;
    private String authorUsername;
    private LocalDateTime createdAt;
}