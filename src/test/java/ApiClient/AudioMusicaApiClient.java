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
        return RestAssured.given().baseUri(baseUrl).when().get("/");
    }



    // ============================
    // BUSCAR PRODUCTO (simulado con ReqRes)
    // ============================

    public Response buscarProductoPorId(String id) {
        return get("/search?query=" + id);
    }
    public boolean existenProductos(Response response) {
        java.util.List<?> results = response.jsonPath().getList("results");
        return results != null && !results.isEmpty();
    }


    // ============================
    // CARRITO (simulado con ReqRes)
    // ============================


    public Response agregarAlCarrito(String producto) {
        String body = "{ \"productId\": \"" + producto + "\" }";
        return post("/cart/add", body);
    }

    public Response refrescarCarrito() {
        return get("/cart");
    }
    public Response eliminarDelCarrito(String id) {
        return delete("/cart/remove/" + id);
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
        return post("/login", body);
    }

    // ============================
    // CHECKOUT (simulado con ReqRes)
    // ============================

    public Response iniciarCheckout() {
        return post("/checkout/start", "{}");
    }

    public Response iniciarCheckoutSinDatos() {
        return post("/checkout/start", "{ \"email\": \"\", \"password\": \"\" }");
    }
    public Response enviarCorreoCheckout(String correo) {
        String body = "{ \"email\": \"" + correo + "\" }";
        return post("/register", body);
    }

    public Response presionarContinuar() {
        return post("/register", "{ \"continue\": true }");

    }

}

