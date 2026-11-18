package ma.aymen.tp4.web;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.UserMessage;
public interface ChatAssistant { String chat(@MemoryId String id,@UserMessage String question); }
