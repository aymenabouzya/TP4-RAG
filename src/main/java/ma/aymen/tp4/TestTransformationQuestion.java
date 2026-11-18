package ma.aymen.tp4;
import dev.langchain4j.model.google.genai.GoogleGenAiChatModel;
import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.query.router.DefaultQueryRouter;
import dev.langchain4j.rag.query.transformer.CompressingQueryTransformer;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
public class TestTransformationQuestion {
    public static void main(String[] args) {
        var model=GoogleGenAiChatModel.builder().apiKey(System.getenv("GEMINI_KEY")).modelName("gemini-2.5-flash").build();
        var em=RagSupport.embeddings(); var store=RagSupport.ingest("src/main/resources/documents/rag-course.pdf",em);
        var retriever=RagSupport.retriever(store,em);
        var transformer=CompressingQueryTransformer.builder().chatModel(model).build();
        var augmentor=DefaultRetrievalAugmentor.builder().queryTransformer(transformer).queryRouter(new DefaultQueryRouter(retriever)).build();
        var assistant=AiServices.builder(Assistant.class).chatModel(model).chatMemoryProvider(id->MessageWindowChatMemory.withMaxMessages(10)).retrievalAugmentor(augmentor).build();
        System.out.println(assistant.chat("s","Qu'est-ce que le fine-tuning ?"));
        System.out.println(assistant.chat("s","Dans le support fourni, a quoi est-ce compare ?"));
    }
}
