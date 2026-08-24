package StepDefinition;

import Constant.Constant;
import io.cucumber.java.*;

public class Hooks {

    private Scenario scenario;
    private static final String evidenceMode = System.getProperty("evidence", "fullEvidence");

    @Before
    public void setUp(Scenario scenario) {
        this.scenario = scenario;
        Constant.scenarioStep = scenario;
        Constant.build_name = "Framework Servicios API";

        System.out.println("\n" + "=".repeat(80));
        System.out.println("🧪 Iniciando scenario: " + scenario.getName());
        System.out.println("=".repeat(80));
    }

    @AfterStep
    public void afterStep() {
        if ("fullEvidence".equalsIgnoreCase(evidenceMode) && Constant.lastResponse != null) {
            String body = Constant.lastResponse.getBody().asString();
            scenario.attach(
                    body.getBytes(),
                    "application/json",
                    "[STEP] Response Body"
            );
            System.out.println("✓ Evidencia adjuntada en step.");
        }
    }

    @After
    public void tearDown() {
        String estado = scenario.isFailed() ? "❌ FALLIDO" : "✅ EXITOSO";

        System.out.println("\n" + "=".repeat(80));
        System.out.println("Scenario " + estado + ": " + scenario.getName());
        System.out.println("=".repeat(80) + "\n");

        if (scenario.isFailed() && Constant.lastResponse != null) {
            String body = Constant.lastResponse.getBody().asString();
            scenario.attach(
                    body.getBytes(),
                    "application/json",
                    "[FAIL] Última respuesta"
            );
            System.out.println("✓ Evidencia adjuntada en fallo.");
        }
    }
}

