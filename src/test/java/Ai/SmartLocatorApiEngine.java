package Ai;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/**
 * SmartApiEngine: motor inteligente para llamadas API
 * - Ejecuta request con RestAssured
 * - Si falla, usa IA para sugerir endpoint alternativo
 */
public class SmartLocatorApiEngine {
    private final RequestSpecification requestSpec;
    private final OpenAIService aiService = new OpenAIService();

    public SmartLocatorApiEngine(RequestSpecification requestSpec) {
        this.requestSpec = requestSpec;
    }

    /**
     * Ejecuta GET a un endpoint
     * @param endpoint ruta relativa (ej: "/leave/list")
     * @return Response de RestAssured
     */
    public Response get(String endpoint) {
        try {
            Response resp = requestSpec.get(endpoint);
            if (resp.statusCode() == 200) {
                return resp;
            }
            throw new RuntimeException("Status inesperado: " + resp.statusCode());
        } catch (Exception ex) {
            System.out.println("Fallo en endpoint: " + endpoint);

            try {
                // ✅ CORRECCIÓN: pasar siempre 2 argumentos
                String nuevoEndpoint = aiService.generarNuevoEndpoint(
                        endpoint,                      // argumento 1: endpoint original
                        "Error: " + ex.getMessage()    // argumento 2: contexto
                );

                System.out.println("Nuevo endpoint IA: " + nuevoEndpoint);

                Response resp = requestSpec.get(nuevoEndpoint);
                if (resp.statusCode() == 200) {
                    System.out.println("Endpoint recuperado");
                    return resp;
                }
                throw new RuntimeException("IA no logró recuperar endpoint");
            } catch (Exception iaEx) {
                throw new RuntimeException("No fue posible recuperar endpoint", iaEx);
            }
        }
    }

    /**
     * Ejecuta POST con body JSON
     */
    public Response post(String endpoint, String jsonBody) {
        try {
            Response resp = requestSpec.body(jsonBody).post(endpoint);
            if (resp.statusCode() == 200 || resp.statusCode() == 201) {
                return resp;
            }
            throw new RuntimeException("Status inesperado: " + resp.statusCode());
        } catch (Exception ex) {
            System.out.println("Fallo en POST: " + endpoint);

            try {
                String nuevoEndpoint = aiService.generarNuevoEndpoint(
                        endpoint,
                        "Error: " + ex.getMessage()
                );

                System.out.println("Nuevo endpoint IA: " + nuevoEndpoint);

                Response resp = requestSpec.body(jsonBody).post(nuevoEndpoint);
                if (resp.statusCode() == 200 || resp.statusCode() == 201) {
                    System.out.println("POST recuperado");
                    return resp;
                }
                throw new RuntimeException("IA no logró recuperar POST");
            } catch (Exception iaEx) {
                throw new RuntimeException("No fue posible recuperar POST", iaEx);
            }
        }
    }
}

