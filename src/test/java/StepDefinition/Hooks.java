package StepDefinition;

import Constant.Constant;
import io.cucumber.java.*;

public class Hooks {

    private Scenario scenario;
    private static final String evidenceMode = System.getProperty("evidence", "failOnly");

    @Before
    public void setUp(Scenario scenario) {
        this.scenario = scenario;

        // Guardar scenario para StepDefinitions que adjuntan evidencia
        Constant.scenarioStep = scenario;
        Constant.build_name = "Framework Servicios API";

        System.out.println("\n" + "=".repeat(80));
        System.out.println("🧪 Iniciando scenario: " + scenario.getName());
        System.out.println("=".repeat(80));
    }

    @AfterStep
    public void afterStep() {
        if ("fullEvidence".equalsIgnoreCase(evidenceMode)) {
            System.out.println("ℹ Evidencia completa activada (ApiContext ya no se usa).");
        }
    }

    @After
    public void tearDown() {
        String estado = scenario.isFailed() ? "❌ FALLIDO" : "✅ EXITOSO";

        System.out.println("\n" + "=".repeat(80));
        System.out.println("Scenario " + estado + ": " + scenario.getName());
        System.out.println("=".repeat(80) + "\n");

        if (scenario.isFailed()) {
            System.out.println("ℹ Adjuntar evidencia desde ApiClient o StepDefinition (ApiContext ya no se usa).");
        }
    }
}

