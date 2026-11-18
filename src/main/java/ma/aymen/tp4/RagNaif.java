package ma.aymen.tp4;
import dev.langchain4j.model.google.genai.GoogleGenAiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
public class RagNaif {
    public static void main(String[] args) {
        var model=GoogleGenAiChatModel.builder().apiKey(System.getenv("GEMINI_KEY")).modelName("gemini-2.5-flash").build();
        var embeddingModel=RagSupport.embeddings();
        var store=RagSupport.ingest("src/main/resources/documents/rag-course.pdf",embeddingModel);
        var assistant=AiServices.builder(Assistant.class).chatModel(model).chatMemoryProvider(id->MessageWindowChatMemory.withMaxMessages(10))
                .contentRetriever(EmbeddingStoreContentRetriever.from(store,embeddingModel)).build();
        System.out.println(assistant.chat("session","Quelle est la signification de RAG ?"));
    }
}
