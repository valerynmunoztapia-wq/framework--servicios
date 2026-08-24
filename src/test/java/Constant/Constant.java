package Constant;

import io.cucumber.java.Scenario;
import io.restassured.response.Response;

public class Constant {
    // Scenario actual para adjuntar evidencia
    public static Scenario scenarioStep;

    // Nombre del build o suite
    public static String build_name;

    // Última respuesta de la API (se setea en StepDefinitions)
    public static Response lastResponse;
}
