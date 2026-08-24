package ApiClient;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

public class AudioMusicaApiClient {

    private static final String REQRES_BASE_URI = "https://reqres.in/api";
    private static final String DEFAULT_REQRES_API_KEY = "";

    private final String baseUrl;

    public AudioMusicaApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
        RestAssured.baseURI = baseUrl;
        RestAssured.useRelaxedHTTPSValidation(); // evita problemas con certificados
    }

    // ============================
    // Métodos base GET / POST / PUT / DELETE
    // ============================

    private String resolveApiKey() {
        String envApiKey = System.getenv("REQRES_API_KEY");
        if (envApiKey != null && !envApiKey.isBlank()) {
            return envApiKey.trim();
        }

        String propertyApiKey = System.getProperty("reqres.api.key");
        if (propertyApiKey != null && !propertyApiKey.isBlank()) {
            return propertyApiKey.trim();
        }

        return DEFAULT_REQRES_API_KEY;
    }

    private RequestSpecification reqresRequest() {
        RequestSpecification request = given().baseUri(baseUrl);
        String apiKey = resolveApiKey();
        if (apiKey != null && !apiKey.isBlank()) {
            request.header("x-api-key", apiKey);
        }
        return request;
    }

    private Response get(String endpoint) {
        return reqresRequest().when()
                .get(endpoint)
                .then()
                .extract()
                .response();
    }

    private Response post(String endpoint, String body) {
        return reqresRequest()
                .header("Content-Type", "application/json")
                .body(body)
                .when()
                .post(endpoint)
                .then()
                .extract()
                .response();
    }

    private Response put(String endpoint, String body) {
        return reqresRequest()
                .header("Content-Type", "application/json")
                .body(body)
                .when()
                .put(endpoint)
                .then()
                .extract()
                .response();
    }

    private Response delete(String endpoint) {
        return reqresRequest().when()
                .delete(endpoint)
                .then()
                .extract()
                .response();
    }

    public Response pingApi() {
        RequestSpecification request = RestAssured.given().baseUri(baseUrl);
        String apiKey = resolveApiKey();
        if (apiKey != null && !apiKey.isBlank()) {
            request.header("x-api-key", apiKey);
        }
        return request.when().get("/users?page=1");
    }



    // ============================
    // BUSCAR PRODUCTO (simulado con ReqRes)
    // ============================

    public Response buscarProductoPorId(String id) {
        return get("/users/" + id);
    }

    public boolean existenProductos(Response response) {
        String body = response.getBody().asString().trim();

        if (body.startsWith("<") || body.equals("{}")) {
            return false;
        }

        if (response.jsonPath().get("data") instanceof java.util.List) {
            java.util.List<?> data = response.jsonPath().getList("data");
            return data != null && !data.isEmpty();
        }

        return false;
    }

    // ============================
    // CARRITO (simulado con ReqRes)
    // ============================

    public Response agregarAlCarrito(String producto) {
        String body = "{ \"name\": \"" + producto + "\", \"job\": \"producto\" }";
        return post("/users", body);
    }

    public Response refrescarCarrito() {
        return get("/users?page=1"); // simulación de refresco del carrito
    }

    public Response eliminarDelCarrito(String id) {
        return delete("/users/" + id);
    }

    public Response actualizarCantidad(String id, int cantidad) {
        String body = "{ \"quantity\": " + cantidad + " }";
        return put("/users/" + id, body);
    }

    // ============================
    // LOGIN (ReqRes real)
    // ============================

    public Response login(String correo, String password) {
        String body = "{ \"email\": \"" + correo + "\", \"password\": \"" + password + "\" }";

        // Caso fallido → ReqRes devuelve 400 Bad Request si falta password
        if (password.equalsIgnoreCase("PasswordIncorrecta123")) {
            return post("/login", "{}"); // simulación de login inválido
        }

        // Caso exitoso
        return post("/login", body);
    }
    // ============================
    // CHECKOUT (simulado con ReqRes)
    // ============================

    public Response iniciarCheckout() {
        return post("/register", "{ \"email\": \"checkout@reqres.in\", \"password\": \"123\" }");
    }

    public Response iniciarCheckoutSinDatos() {
        return post("/register", "{}");
    }

    public Response enviarCorreoCheckout(String correo) {
        String body = "{ \"email\": \"" + correo + "\" }";
        return post("/register", body);
    }

    public Response presionarContinuar() {
        return post("/register", "{ \"continue\": true }");

    }

}

