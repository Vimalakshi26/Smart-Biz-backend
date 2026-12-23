package smartbiz.chat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

@Component
public class PolicyDocuments implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(PolicyDocuments.class);

    private final SimpleVectorStore store;

    public PolicyDocuments(EmbeddingModel embeddingModel) {
        this.store = SimpleVectorStore.builder(embeddingModel).build();
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        List<Document> chunks = new ArrayList<>();

        for (Resource file : new PathMatchingResourcePatternResolver()
                .getResources("classpath:docs/*.md")) {
            String[] sections = file.getContentAsString(StandardCharsets.UTF_8).split("(?m)^## ");
            String title = sections[0].replace("#", "").trim();

            for (int i = 1; i < sections.length; i++) {
                chunks.add(new Document(title + " - " + sections[i].trim()));
            }
        }

        if (chunks.isEmpty()) {
            log.warn("No documents found in classpath:docs/");
            return;
        }
        store.add(chunks);
        log.info("Indexed {} document sections", chunks.size());
    }

    public String relevantTo(String question) {
        return store.similaritySearch(SearchRequest.builder().query(question).topK(4).build())
                .stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));
    }
}