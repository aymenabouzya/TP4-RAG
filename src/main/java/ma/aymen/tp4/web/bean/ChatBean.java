package ma.aymen.tp4.web.bean;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import ma.aymen.tp4.web.llm.RagService;
import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
@Named("chatBean") @ViewScoped
public class ChatBean implements Serializable {
    @Serial private static final long serialVersionUID=1L;
    @Inject private RagService rag;
    private final String id=UUID.randomUUID().toString();
    private String question;
    private final List<Message> messages=new ArrayList<>();
    public void send(){if(question==null||question.isBlank())return;String q=question.trim();messages.add(new Message("Vous",q));try{messages.add(new Message("Assistant",rag.chat(id,q)));}catch(RuntimeException e){messages.add(new Message("Erreur",e.getMessage()));}question="";}
    public String getQuestion(){return question;} public void setQuestion(String v){question=v;}
    public List<Message> getMessages(){return messages;}
    public record Message(String author,String text) implements Serializable{}
}
