package __ps_5.group_planner.chat.repository;

import __ps_5.group_planner.chat.entity.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ChatRepository extends JpaRepository<Chat, Long> {
    List<Chat> findByParticipantsId(Long accountId);
    boolean existsByIdAndParticipantsId(Long chatId, Long accountId);
}