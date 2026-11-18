package ma.aymen.tp4;
import dev.langchain4j.model.google.genai.GoogleGenAiChatModel;
import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.WebSearchContentRetriever;
import dev.langchain4j.rag.query.Query;
import dev.langchain4j.rag.query.router.QueryRouter;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.web.search.tavily.TavilyWebSearchEngine;
import dev.langchain4j.model.input.PromptTemplate;
import java.util.List;
import java.util.Map;
public class TestRagWeb {
    public static void main(String[] args) {
        String tavilyKey=System.getenv("TAVILY_API_KEY");
        if(tavilyKey==null||tavilyKey.isBlank())throw new IllegalStateException("Configurez TAVILY_API_KEY pour l'exercice de recherche Web.");
        var model=GoogleGenAiChatModel.builder().apiKey(System.getenv("GEMINI_KEY")).modelName("gemini-2.5-flash").build();
        var em=RagSupport.embeddings();
        ContentRetriever pdf=RagSupport.retriever(RagSupport.ingest("src/main/resources/documents/rag-course.pdf",em),em);
        var engine=TavilyWebSearchEngine.builder().apiKey(tavilyKey).build();
        ContentRetriever web=WebSearchContentRetriever.builder().webSearchEngine(engine).build();
        // Version initiale de l'exercice : les deux retrievers etaient toujours consultes.
        // var augmentor=DefaultRetrievalAugmentor.builder().queryRouter(new DefaultQueryRouter(pdf,web)).build();
        // Bonus : pour une actualite ou une question Web generale, ne pas injecter le PDF du cours.
        QueryRouter router=(Query q)-> {
            var prompt=PromptTemplate.from("La question porte-t-elle sur les notions du cours de RAG/IA ? Reponds oui ou non. Question : {{question}}")
                    .apply(Map.of("question",q.text()));
            String decision=model.chat(prompt.text()).trim().toLowerCase();
            System.out.println("Routage du PDF: "+decision);
            return decision.startsWith("o")?List.of(pdf,web):List.of(web);
        };
        var augmentor=DefaultRetrievalAugmentor.builder().queryRouter(router).build();
        var assistant=AiServices.builder(Assistant.class).chatModel(model).chatMemoryProvider(id->MessageWindowChatMemory.withMaxMessages(10)).retrievalAugmentor(augmentor).build();
        System.out.println(assistant.chat("s","Quelles sont les actualités récentes au Maroc ?"));
    }
}
