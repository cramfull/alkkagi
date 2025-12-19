package ssafy.project.alkkagi.ai.repository;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import ssafy.project.alkkagi.ai.dto.ChatDto;

@Mapper
public interface ChatMapper {

    void insertChatLogs(@Param("chatLogs") List<ChatDto> chatLogs);
}
