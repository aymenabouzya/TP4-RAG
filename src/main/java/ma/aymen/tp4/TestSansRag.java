package ma.aymen.tp4;
import dev.langchain4j.model.google.genai.GoogleGenAiChatModel;
import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.Query;
import dev.langchain4j.rag.query.router.QueryRouter;
import dev.langchain4j.model.input.PromptTemplate;
import java.util.Map;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import java.util.List;
public class TestSansRag {
    public static void main(String[] args) {
        var model=GoogleGenAiChatModel.builder().apiKey(System.getenv("GEMINI_KEY")).modelName("gemini-2.5-flash").build();
        var em=RagSupport.embeddings(); ContentRetriever pdf=RagSupport.retriever(RagSupport.ingest("src/main/resources/documents/rag-course.pdf",em),em);
        QueryRouter router=(Query q)-> {
            var prompt=PromptTemplate.from("La requete suivante concerne-t-elle l'IA, le RAG ou les embeddings ? Reponds seulement oui, non ou peut-etre. Requete : {{question}}")
                    .apply(Map.of("question",q.text()));
            String decision=model.chat(prompt.text());
            System.out.println("Décision de routage: "+decision);
            return decision.trim().toLowerCase().startsWith("n")?List.of():List.of(pdf);
        };
        var augmentor=DefaultRetrievalAugmentor.builder().queryRouter(router).build();
        var assistant=AiServices.builder(Assistant.class).chatModel(model).chatMemoryProvider(id->MessageWindowChatMemory.withMaxMessages(10)).retrievalAugmentor(augmentor).build();
        System.out.println(assistant.chat("s","Bonjour"));
        System.out.println(assistant.chat("s","A quoi sert le RAG ?"));
    }
}
