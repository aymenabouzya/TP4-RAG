package ma.aymen.tp4;
import dev.langchain4j.model.google.genai.GoogleGenAiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.router.DefaultQueryRouter;
public class RagNaif {
    public static void main(String[] args) {
        var model=GoogleGenAiChatModel.builder().apiKey(System.getenv("GEMINI_KEY")).modelName("gemini-2.5-flash").build();
        var embeddingModel=RagSupport.embeddings();
        var store=RagSupport.ingest("src/main/resources/documents/rag-course.pdf",embeddingModel);
        ContentRetriever retriever=EmbeddingStoreContentRetriever.builder().embeddingStore(store).embeddingModel(embeddingModel)
                .maxResults(2).minScore(0.5).build();
        var augmentor=dev.langchain4j.rag.DefaultRetrievalAugmentor.builder()
                .queryRouter(new DefaultQueryRouter(retriever)).build();
        var assistant=AiServices.builder(Assistant.class).chatModel(model)
                .chatMemoryProvider(RagSupport.memoryProvider(10)).retrievalAugmentor(augmentor).build();
        System.out.println("Posez vos questions (q pour quitter) :");
        try (var input=new java.util.Scanner(System.in)) {
            while(input.hasNextLine()) {
                String question=input.nextLine();
                if(question.equalsIgnoreCase("q")) break;
                System.out.println(assistant.chat("session",question));
            }
        }
    }
}
