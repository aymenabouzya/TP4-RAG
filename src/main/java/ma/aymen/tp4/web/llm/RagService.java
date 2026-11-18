package ma.aymen.tp4.web.llm;

import dev.langchain4j.model.google.genai.GoogleGenAiChatModel;
import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.router.LanguageModelQueryRouter;
import dev.langchain4j.rag.query.transformer.CompressingQueryTransformer;
import dev.langchain4j.service.AiServices;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import ma.aymen.tp4.RagSupport;
import ma.aymen.tp4.web.ChatAssistant;
import java.util.Map;

@ApplicationScoped
public class RagService {
    private ChatAssistant assistant;
    @PostConstruct void init() {
        String key=System.getenv("GEMINI_KEY"); if(key==null||key.isBlank())throw new IllegalStateException("Configurez GEMINI_KEY dans Payara.");
        var model=GoogleGenAiChatModel.builder().apiKey(key).modelName("gemini-2.5-flash").temperature(0.5).build();
        var embeddings=RagSupport.embeddings();
        ContentRetriever rag=RagSupport.retriever(RagSupport.ingestResource("documents/rag-course.pdf",embeddings),embeddings);
        ContentRetriever tourism=RagSupport.retriever(RagSupport.ingestResource("documents/tourism-guide.pdf",embeddings),embeddings);
        var router=new LanguageModelQueryRouter(model,Map.of(rag,"Cours sur l'IA, le RAG et les embeddings.",tourism,"Guide de tourisme et destinations du Maroc."));
        var augmentor=DefaultRetrievalAugmentor.builder().queryTransformer(CompressingQueryTransformer.builder().chatModel(model).build()).queryRouter(router).build();
        assistant=AiServices.builder(ChatAssistant.class).chatModel(model).chatMemoryProvider(id->dev.langchain4j.memory.chat.MessageWindowChatMemory.withMaxMessages(12)).retrievalAugmentor(augmentor).build();
    }
    public String chat(String id,String prompt){return assistant.chat(id,prompt);}
}
