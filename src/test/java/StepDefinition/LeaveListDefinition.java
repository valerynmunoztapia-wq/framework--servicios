package StepDefinition;
import ApiClient.LeaveListApiClient;
import io.cucumber.java.en.*;
import io.restassured.response.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class LeaveListDefinition {

    private LeaveListApiClient leaveListApiClient;
    private Response response;

    @Given("la API base de LeaveList es {string}")
    public void laApiBaseDeLeaveListEs(String baseUrl) {
        leaveListApiClient = new LeaveListApiClient(baseUrl);
    }

    @When("consulto permisos desde {string} hasta {string}")
    public void consultoPermisosDesdeHasta(String fromDate, String toDate) {
        response = leaveListApiClient.obtenerPermisos(fromDate, toDate);
    }

    @Then("la respuesta de LeaveList debe tener código {int}")
    public void laRespuestaDeLeaveListDebeTenerCodigo(int statusCode) {
        assertEquals(statusCode, response.getStatusCode());
    }

    @Then("los permisos deben incluir al empleado {string}")
    public void losPermisosDebenIncluirAlEmpleado(String empleado) {
        leaveListApiClient.validarPermisosEmpleado(response, empleado);
    }

    @Then("la respuesta debe mostrar mensaje de sin registros")
    public void laRespuestaDebeMostrarMensajeDeSinRegistros() {
        leaveListApiClient.validarSinRegistros(response);
    }

    @When("creo un permiso para empleado {string} de tipo {string} en fecha {string}")
    public void creoUnPermisoParaEmpleado(String empleado, String tipo, String fecha) {
        response = leaveListApiClient.crearPermiso(empleado, tipo, fecha);
    }

    @Then("el permiso debe ser creado con código {int}")
    public void elPermisoDebeSerCreadoConCodigo(int statusCode) {
        assertEquals(statusCode, response.getStatusCode());
    }
}
