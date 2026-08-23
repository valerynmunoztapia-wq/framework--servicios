package ApiClient;

import Core.BaseApiClient;
import io.restassured.response.Response;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class LeaveListApiClient extends BaseApiClient {

    public LeaveListApiClient(String baseUrl) {
        super(baseUrl);
    }

    // ============================================================
    // 🔵 Métodos reales del cliente LeaveList
    // ============================================================

    // Obtener lista de permisos
    public Response obtenerPermisos(String fromDate, String toDate) {
        return get("/leave?from=" + fromDate + "&to=" + toDate);
    }

    // Crear nueva solicitud de permiso
    public Response crearPermiso(String empleado, String tipo, String fecha) {
        String body = "{ \"employee\": \"" + empleado + "\", \"type\": \"" + tipo + "\", \"date\": \"" + fecha + "\" }";
        return post("/leave", body);
    }

    // Validar que existen permisos para un empleado
    public void validarPermisosEmpleado(Response response, String empleado) {
        List<String> empleados = response.jsonPath().getList("employee");
        assertTrue(empleados.contains(empleado),
                "No se encontraron permisos para el empleado: " + empleado);
    }

    // Validar mensaje de "sin registros"
    public void validarSinRegistros(Response response) {
        String mensaje = response.jsonPath().getString("message");
        assertTrue(mensaje.contains("No Records Found"),
                "No apareció el mensaje esperado de 'sin registros'.");
    }
}

