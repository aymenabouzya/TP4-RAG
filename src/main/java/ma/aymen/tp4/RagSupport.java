package ma.aymen.tp4;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.google.genai.GoogleGenAiEmbeddingModel;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import java.util.logging.ConsoleHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.nio.file.Path;
import java.net.URISyntaxException;
import java.util.concurrent.ConcurrentHashMap;

public final class RagSupport {
    private RagSupport() {}
    private static boolean loggerConfigured;
    public static EmbeddingModel embeddings() {
        configureLogger();
        String key=System.getenv("GEMINI_KEY");
        if(key==null||key.isBlank())throw new IllegalStateException("Configurez GEMINI_KEY.");
        return GoogleGenAiEmbeddingModel.builder().apiKey(key).modelName("gemini-embedding-001").build();
    }
    public static void configureLogger() {
        if(loggerConfigured)return;
        Logger logger=Logger.getLogger("dev.langchain4j");
        logger.setLevel(Level.FINE);
        ConsoleHandler handler=new ConsoleHandler(); handler.setLevel(Level.FINE);
        logger.addHandler(handler);
        loggerConfigured=true;
    }
    public static InMemoryEmbeddingStore<TextSegment> ingest(String path, EmbeddingModel model) {
        Document doc=FileSystemDocumentLoader.loadDocument(path);
        var store=new InMemoryEmbeddingStore<TextSegment>();
        EmbeddingStoreIngestor.builder().embeddingModel(model).embeddingStore(store)
                .documentSplitter(dev.langchain4j.data.document.splitter.DocumentSplitters.recursive(300,30))
                .build().ingest(doc);
        return store;
    }
    public static InMemoryEmbeddingStore<TextSegment> ingestResource(String name,EmbeddingModel model) {
        try {
            var url=Thread.currentThread().getContextClassLoader().getResource(name);
            if(url==null)throw new IllegalArgumentException("Document introuvable dans les ressources: "+name);
            Document doc=FileSystemDocumentLoader.loadDocument(Path.of(url.toURI()).toString());
            var store=new InMemoryEmbeddingStore<TextSegment>();
            EmbeddingStoreIngestor.builder().embeddingModel(model).embeddingStore(store)
                    .documentSplitter(dev.langchain4j.data.document.splitter.DocumentSplitters.recursive(300,30))
                    .build().ingest(doc);
            return store;
        } catch(URISyntaxException e) { throw new IllegalStateException("Chemin de ressource invalide: "+name,e); }
    }
    public static ContentRetriever retriever(InMemoryEmbeddingStore<TextSegment> store,EmbeddingModel model) {
        return EmbeddingStoreContentRetriever.from(store,model);
    }

    /** Retains one bounded chat history per user/session identifier. */
    public static ChatMemoryProvider memoryProvider(int maxMessages) {
        var memories = new ConcurrentHashMap<String, ChatMemory>();
        return id -> memories.computeIfAbsent(id, ignored -> MessageWindowChatMemory.withMaxMessages(maxMessages));
    }
}
