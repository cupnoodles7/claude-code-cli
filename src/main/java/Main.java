
import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionCreateParams;
import com.openai.models.shared.Tool;
import com.openai.models.shared.ToolFunction;
import com.openai.models.shared.ToolFunctionParameters;
import java.util.Map;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        if (args.length < 2 || !"-p".equals(args[0])) {
            System.err.println("Usage: program -p <prompt>");
            System.exit(1);
        }

        String prompt = args[1];

        // Using local ollama instance
        String apiKey = "dummy-key"; // required by SDK, ignored by Ollama
        String baseUrl = System.getenv()
            .getOrDefault(
                "OLLAMA_BASE_URL",
                "http://localhost:11434/v1");
        String model = System.getenv().getOrDefault("MODEL", "llama3.1:8b");
        System.err.println("Using local ollama model: " + model);

        /* Commented out: OpenRouter support
        // To use OpenRouter instead, uncomment below and set OPENROUTER_API_KEY
        // String apiKey = System.getenv("OPENROUTER_API_KEY");
        // String baseUrl = System.getenv().getOrDefault("OPENROUTER_BASE_URL", "https://openrouter.ai/api/v1");
        // String model = System.getenv().getOrDefault("MODEL", "anthropic/claude-haiku-4.5");
        // if (apiKey == null || apiKey.isEmpty()) {
        //     throw new RuntimeException("OPENROUTER_API_KEY is not set");
        // }
        */

        //creates and configures the HTTP client
        OpenAIClient client = OpenAIOkHttpClient.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .build();

        // Create the Read tool specification
        Map<String, Object> filePathProperty = new java.util.HashMap<>();
        filePathProperty.put("type", "string");
        filePathProperty.put("description", "The path to the file to read");
        
        Map<String, Object> propertiesMap = new java.util.HashMap<>();
        propertiesMap.put("file_path", filePathProperty);
        
        Tool readToolSpec = Tool.builder()
                .type("function")
                .function(ToolFunction.builder()
                        .name("Read")
                        .description("Read and return the contents of a file")
                        .parameters(ToolFunctionParameters.builder()
                                .type("object")
                                .properties(propertiesMap)
                                .required(List.of("file_path"))
                                .build())
                        .build())
                .build();

        // Send request with tool specification
        ChatCompletion response = client.chat().completions().create(
                ChatCompletionCreateParams.builder()
                        .model(model)
                        .addUserMessage(prompt)
                        .addTool(readToolSpec)
                        .build());

        if (response.choices().isEmpty()) {
            throw new RuntimeException("no choices in response");
        }

       
        System.out.print(response.choices().get(0).message().content().orElseThrow(() ->
            new RuntimeException("Empty response content"));
    }
}
