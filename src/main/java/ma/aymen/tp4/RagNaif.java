package ma.aymen.tp4;
import dev.langchain4j.model.google.genai.GoogleGenAiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.router.DefaultQueryRouter;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.ClassPathDocumentLoader;
import dev.langchain4j.data.document.parser.apache.tika.ApacheTikaDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
public class RagNaif {
    public static void main(String[] args) {
        var model=GoogleGenAiChatModel.builder().apiKey(System.getenv("GEMINI_KEY")).modelName("gemini-2.5-flash").build();
        RagSupport.configureLogger();

        // Phase 1: charger le PDF, le découper, calculer les embeddings et les stocker.
        Document document=ClassPathDocumentLoader.loadDocument("documents/rag-course.pdf",new ApacheTikaDocumentParser());
        var splitter=DocumentSplitters.recursive(300,30);
        var segments=splitter.split(document);
        EmbeddingModel embeddingModel=RagSupport.embeddings();
        var embeddings=embeddingModel.embedAll(segments).content();
        InMemoryEmbeddingStore<TextSegment> store=new InMemoryEmbeddingStore<>();
        store.addAll(embeddings,segments);

        // Phase 2: rechercher les passages pertinents et les ajouter au dialogue.
        ContentRetriever retriever=EmbeddingStoreContentRetriever.builder().embeddingStore(store).embeddingModel(embeddingModel)
                .maxResults(2).minScore(0.5).build();
        var augmentor=dev.langchain4j.rag.DefaultRetrievalAugmentor.builder()
                .queryRouter(new DefaultQueryRouter(retriever)).build();
        var assistant=AiServices.builder(Assistant.class).chatModel(model)
                .chatMemoryProvider(RagSupport.memoryProvider(10)).retrievalAugmentor(augmentor).build();
        System.out.println("Posez vos questions sur le cours (q pour quitter) :");
        try (var input=new java.util.Scanner(System.in)) {
            while(input.hasNextLine()) {
                String question=input.nextLine();
                if(question.equalsIgnoreCase("q")) break;
                System.out.println(assistant.chat("session",question));
            }
        }
    }
}
