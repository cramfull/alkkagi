package ssafy.project.alkkagi.ai.config;

import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.client.RestClient;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.elasticsearch.ElasticsearchVectorStore;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ResourceLoader;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import ssafy.project.alkkagi.ai.service.EmbeddingService;

@Slf4j
@Configuration
public class AIConfig {

    @Bean
    public ChatMemoryRepository chatMemoryRepository(JdbcTemplate jdbcTemplate, PlatformTransactionManager transactionManager) {
        return JdbcChatMemoryRepository.builder()
            .jdbcTemplate(jdbcTemplate)
            .transactionManager(transactionManager)
            .build();
    }

    @Bean
    public CommandLineRunner loadRagRagData(EmbeddingService embeddingService) {
            return args -> {
                log.info("=== [FAQ RAG Data Initialization] ===");
                try {
                    embeddingService.loadFaqToVectorStore();
                } catch (Exception e) {
                    log.error("FAQ 데이터 적재 중 오류 발생", e);
                }
                log.info("=== [FAQ Data Initialization End] ===");
            };
    }
}