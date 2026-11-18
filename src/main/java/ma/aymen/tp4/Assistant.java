package ma.aymen.tp4;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.UserMessage;
public interface Assistant { String chat(@MemoryId String id, @UserMessage String question); }
