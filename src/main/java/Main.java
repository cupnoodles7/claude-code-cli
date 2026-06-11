
import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionCreateParams;

public class Main {
    public static void main(String[] args) {
        if (args.length < 2 || !"-p".equals(args[0])) {
            System.err.println("Usage: program -p <prompt>");
            System.exit(1);
        }

        String prompt = args[1];

        // Check if using local ollama
        boolean useLocalOllama = "true".equals(System.getenv("USE_LOCAL_OLLAMA"));

        String apiKey;
        String baseUrl;
        String model;

        if (useLocalOllama) {
            // Use local ollama instance
            apiKey = "dummy-key"; // required by SDk, ignored by Ollama
            baseUrl = System.getenv()
        .getOrDefault(
            "OLLAMA_BASE_URL",
            "http://localhost:11434/v1");
            model = System.getenv().getOrDefault("MODEL", "llama3.1:8b");
            System.err.println("Using local ollama model: " + model);
        } else {
            // Use OpenRouter API
            apiKey = System.getenv("OPENROUTER_API_KEY");
            baseUrl = System.getenv("OPENROUTER_BASE_URL");
            if (baseUrl == null || baseUrl.isEmpty()) {
                baseUrl = "https://openrouter.ai/api/v1";
            }
            model = System.getenv().getOrDefault("MODEL", "anthropic/claude-haiku-4.5");

            if (apiKey == null || apiKey.isEmpty()) {
                throw new RuntimeException("OPENROUTER_API_KEY is not set");
            }
        }

        OpenAIClient client = OpenAIOkHttpClient.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .build();

        ChatCompletion response = client.chat().completions().create(
                ChatCompletionCreateParams.builder()
                        .model(model)
                        .addUserMessage(prompt)
                        .build());

        if (response.choices().isEmpty()) {
            throw new RuntimeException("no choices in response");
        }

       
        System.out.print(response.choices().get(0).message().content().orElseThrow(() ->
            new RuntimeException("Empty response content"));
    }
}
