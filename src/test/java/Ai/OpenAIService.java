package Ai;

import okhttp3.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;

/**
 * OpenAIService adaptado a API REST.
 * Genera endpoints alternativos cuando uno falla.
 */
public class OpenAIService {
    private static final String API_URL = "https://api.openai.com/v1/chat/completions";

    // La API Key debe estar definida como variable de entorno OPENAI_API_KEY
    private final String apiKey = System.getenv("OPENAI_API_KEY");
    private final OkHttpClient client = new OkHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Genera un endpoint alternativo cuando el original falla.
     * @param endpointOriginal El endpoint que falló (ej: "/leave/list")
     * @param contexto Texto opcional con información del error o respuesta
     * @return Nuevo endpoint sugerido por IA
     */
    public String generarNuevoEndpoint(String endpointOriginal, String contexto) throws Exception {
        String prompt = """
                Eres experto en APIs REST.
                
                El siguiente endpoint falló:
                %s
                
                Contexto del error/respuesta:
                %s
                
                Genera SOLO un endpoint alternativo válido.
                Sin explicaciones.
                """.formatted(endpointOriginal, contexto);
        return llamarChatCompletion(prompt);
    }
    private String llamarChatCompletion(String prompt) throws Exception {
        Map<String, Object> requestMap = new HashMap<>();
        requestMap.put("model", "gpt-4.1-mini");

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "user", "content", prompt));
        requestMap.put("messages", messages);

        String body = mapper.writeValueAsString(requestMap);

        Request request = new Request.Builder()
                .url(API_URL)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(body, MediaType.parse("application/json")))
                .build();

        Response response = client.newCall(request).execute();
        String responseBody = response.body().string();

        Map result = mapper.readValue(responseBody, Map.class);
        List choices = (List) result.get("choices");
        Map choice = (Map) choices.get(0);
        Map message = (Map) choice.get("message");

        return message.get("content").toString().trim();
    }
}
