package smartbiz.chat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    public record ChatRequest(@NotBlank @Size(max = 1000) String message) {}

    private final ChatClient chat;
    private final StaffTools staffTools;
    private final ManagerTools managerTools;

    private final PolicyDocuments documents;

    public ChatController(ChatClient.Builder builder, StaffTools staffTools, ManagerTools managerTools,
                          PolicyDocuments documents) {
        this.documents = documents;
        this.chat = builder.build();
        this.staffTools = staffTools;
        this.managerTools = managerTools;
    }

    @PostMapping
    public Map<String, String> ask(@Valid @RequestBody ChatRequest request, Authentication auth) {
        boolean manager = auth.getAuthorities().stream().anyMatch(a ->
                a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_MANAGER"));

        List<Object> tools = new ArrayList<>();
        tools.add(staffTools);
        if (manager) {
            tools.add(managerTools);
        }

        String answer = chat.prompt()
                .system("You are the Smart-Biz assistant. Today is " + LocalDate.now()
                        + ". Currency is INR. Answer briefly, in plain text, using only tool results "
                        + "and the document passages below. Use tools for live figures. "
                        + "If neither gives the answer, say you cannot help with that.\n\n"
                        + "Document passages:\n" + documents.relevantTo(request.message()))
                .user(request.message())
                .tools(tools.toArray())
                .call()
                .content();

        return Map.of("answer", answer == null ? "No answer. Please try again." : answer);
    }
}