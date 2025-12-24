package ssafy.project.alkkagi.ai.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import ssafy.project.alkkagi.ai.util.TextLoaderUtil;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmbeddingService {

    private final TextLoaderUtil textLoaderUtil;
    private final VectorStore vectorStore;

    private static final String FAQ_DATA_PATH = "classpath:rag-data/rag-faq.txt";

    public void loadFaqToVectorStore() {
        String rawFaqText = textLoaderUtil.loadTextFile(FAQ_DATA_PATH);
        log.info(rawFaqText);
        if (rawFaqText.isEmpty()) {
            log.warn("FAQ text is empty. Skipping embedding.");
            return;
        }

        String[] faqSegments = rawFaqText.split("\\n\\s*\\n");

        List<Document> documents = new ArrayList<>();

        for (String segment : faqSegments) {
            if (segment.trim().isEmpty()) continue;
            String id = String.valueOf(segment.trim().hashCode());
            // 3. Document 생성
            Document doc = new Document(
                id,
                segment.trim(),
                Map.of("source", "rag-faq.txt", "type", "faq")
            );
            documents.add(doc);
        }

        // 4. 벡터 스토어 저장
        vectorStore.add(documents);
        log.info("Successfully loaded {} FAQ items into VectorStore.", documents.size());
    }
}
