package ma.aymen.tp4;
import dev.langchain4j.model.google.genai.GoogleGenAiChatModel;
import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.router.LanguageModelQueryRouter;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import java.util.Map;
public class TestRoutage {
    public static void main(String[] args) {
        var model=GoogleGenAiChatModel.builder().apiKey(System.getenv("GEMINI_KEY")).modelName("gemini-2.5-flash").build();
        var em=RagSupport.embeddings();
        ContentRetriever rag=RagSupport.retriever(RagSupport.ingest("src/main/resources/documents/rag-course.pdf",em),em);
        ContentRetriever tourism=RagSupport.retriever(RagSupport.ingest("src/main/resources/documents/tourism-guide.pdf",em),em);
        var descriptions=Map.of(rag,"Le support de cours sur RAG, embeddings et recherche augmentee.",tourism,"Un guide pratique sur les destinations et le tourisme au Maroc.");
        var router=new LanguageModelQueryRouter(model,descriptions);
        var augmentor=DefaultRetrievalAugmentor.builder().queryRouter(router).build();
        var assistant=AiServices.builder(Assistant.class).chatModel(model).chatMemoryProvider(id->MessageWindowChatMemory.withMaxMessages(10)).retrievalAugmentor(augmentor).build();
        System.out.println(assistant.chat("session","Bonjour"));
        System.out.println(assistant.chat("session","Explique les embeddings dans le RAG."));
        System.out.println(assistant.chat("session","Quels lieux visiter a Fes ?"));
    }
}
