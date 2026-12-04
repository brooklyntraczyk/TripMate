package __ps_5.group_planner.ai.repository;

import __ps_5.group_planner.ai.entity.AiChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AiChatMessageRepository extends JpaRepository<AiChatMessage, Long> {
    List<AiChatMessage> findByAccountUsernameOrderByTimestampAsc(String username);
}
