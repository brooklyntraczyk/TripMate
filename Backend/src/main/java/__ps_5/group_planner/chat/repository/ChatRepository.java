package __ps_5.group_planner.chat.repository;

import __ps_5.group_planner.chat.entity.Chat;
import __ps_5.group_planner.chat.enums.ChatType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;


public interface ChatRepository extends JpaRepository<Chat, Long> {
    List<Chat> findByParticipantsId(Long accountId);
    boolean existsByIdAndParticipantsId(Long chatId, Long accountId);

    Optional<Chat> findByTripGroupId(Long groupId);

    @Query("select c from Chat c join c.participants a1 join c.participants a2 " +
            "where c.type = :type and a1.id = :firstId and a2.id = :secondId")
    Optional<Chat> findDirectChat(@Param("type") ChatType type,
                                  @Param("firstId") Long firstId,
                                  @Param("secondId") Long secondId);
}