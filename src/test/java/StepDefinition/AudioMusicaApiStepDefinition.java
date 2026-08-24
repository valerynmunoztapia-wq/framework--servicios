package StepDefinition;

import ApiClient.AudioMusicaApiClient;
import io.cucumber.java.en.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.Assertions;
import Constant.Constant;



import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class AudioMusicaApiStepDefinition {

    private static final String DEFAULT_BASE_URL = "http://localhost:3000";
    private AudioMusicaApiClient audioMusicaApiClient;
    private Response response;
    private String ultimoProducto;
    private String baseUrl = DEFAULT_BASE_URL;

    @Given("la API base de Audiomusica es {string}")
    public void laApiBaseDeAudiomusicaEs(String baseUrl) {
        this.baseUrl = baseUrl;
        audioMusicaApiClient = new AudioMusicaApiClient(baseUrl);
        response = audioMusicaApiClient.pingApi(); // llamada inicial segura
    }

    private void ensureClient() {
        if (audioMusicaApiClient == null) {
            audioMusicaApiClient = new AudioMusicaApiClient(baseUrl);
        }
    }

    @When("hago una petición GET a la API de audiomusica")
    public void hagoUnaPeticionGETALaApiDeAudiomusica() {
        ensureClient();
        response = audioMusicaApiClient.pingApi();
        Constant.lastResponse = response;

        // Debug: imprimir status y body
        System.out.println("🔎 Status code: " + response.getStatusCode());
        System.out.println("🔎 Body: " + response.getBody().asString());
    }


    @Then("la API de audiomusica responde con status {int}")
    public void laApiDeAudiomusicaRespondeConStatus(int statusCode) {
        assertEquals(statusCode, response.getStatusCode(),
                "La API no respondió con el status esperado");
        Constant.lastResponse = response;
    }

    // ============================
    // BUSCAR PRODUCTO
    // ============================

    @When("busco el producto en audiomusica {string}")
    public void buscoProductoInexistente(String id) {
        ensureClient();
        ultimoProducto = id;
        response = audioMusicaApiClient.buscarProductoPorId(id);
        Constant.lastResponse = response;
    }

    @Then("la respuesta debe indicar que no existen productos en audiomusica")
    public void validarProductoInexistente() {
        assertTrue(!audioMusicaApiClient.existenProductos(response),
                "Se esperaba que no existieran productos, pero la respuesta trae resultados");
    }


    @Then("la respuesta debe incluir productos en audiomusica")
    public void laRespuestaDebeIncluirProductosEnAudiomusica() {
        assertTrue(audioMusicaApiClient.existenProductos(response),
                "No se encontraron productos en la respuesta");
    }

    // ============================
    // CARRITO
    // ============================

    @When("agrego el producto {string} al carrito de audiomusica")
    public void agregoElProductoAlCarritoDeAudiomusica(String productoId) {
        ensureClient();
        ultimoProducto = productoId;
        response = audioMusicaApiClient.agregarAlCarrito(productoId);
        Constant.lastResponse = response;
    }
    @When("refresco el carrito de audiomusica")
    public void refrescoElCarritoDeAudiomusica() {
        ensureClient();
        response = audioMusicaApiClient.refrescarCarrito();
        Constant.lastResponse = response;
    }

    @Then("el producto {string} debe estar en el carrito de audiomusica")
    public void elProductoDebeEstarEnElCarritoDeAudiomusica(String productoId) {
        String body = response.getBody().asString();
        assertTrue(body.contains(productoId),
                "El producto no está en el carrito de audiomusica");
    }

    @When("elimino el producto {string} del carrito de audiomusica")
    public void eliminoElProductoDelCarritoDeAudiomusica(String productoId) {
        ensureClient();
        response = audioMusicaApiClient.eliminarDelCarrito(productoId);
        Constant.lastResponse = response;
    }

    @Then("el carrito de audiomusica debe estar vacío")
    public void elCarritoDeAudiomusicaDebeEstarVacio() {
        assertEquals(204, response.getStatusCode(),
                "El carrito de audiomusica no está vacío");
    }

    @When("aumento la cantidad del producto en audiomusica a {int}")
    public void aumentoLaCantidadDelProductoEnElCarritoDeAudiomusica(int cantidad) {
        ensureClient();
        response = audioMusicaApiClient.actualizarCantidad(ultimoProducto, cantidad);
        Constant.lastResponse = response;
    }

    @Then("la cantidad en el carrito de audiomusica debe ser {int}")
    public void laCantidadEnElCarritoDeAudiomusicaDebeSer(int cantidad) {
        int cantidadActual = response.jsonPath().getInt("quantity");
        assertEquals(cantidad, cantidadActual,
                "La cantidad en el carrito de audiomusica no coincide");
    }
    @Then("el subtotal de audiomusica debe actualizarse")
    public void elSubtotalDeAudiomusicaDebeActualizarse() {
        // Simulación: verificamos que la respuesta tenga un campo "subtotal"
        // y que sea mayor a 0 (indicando que se recalculó).
        int subtotal = response.jsonPath().getInt("subtotal");
        assertTrue(subtotal > 0, "El subtotal no se actualizó correctamente");
    }


    // ============================
    // LOGIN
    // ============================

    @When("inicio sesión en audiomusica con correo {string} y contraseña {string}")
    public void inicioSesionConCorreoYContrasena(String correo, String password) {
        ensureClient();
        response = audioMusicaApiClient.login(correo, password);
        Constant.lastResponse = response;
    }

    @Then("en audiomusica la respuesta debe indicar login exitoso")
    public void laRespuestaDebeIndicarLoginExitoso() {
        assertEquals(200, response.getStatusCode(),
                "El login no fue exitoso");
    }
    @Then("en audiomusica la respuesta debe indicar login fallido")
    public void laRespuestaDebeIndicarLoginFallido() {
        assertEquals(400, response.getStatusCode(),
                "El login debería haber fallado");
    }
    @Then("el usuario de audiomusica debe permanecer sin sesión")
    public void elUsuarioDeAudiomusicaDebePermanecerSinSesion() {
        // Validamos que el login fallido no haya creado token ni sesión
        String body = response.getBody().asString();
        assertEquals(400, response.getStatusCode(),
                "El login debería haber fallado");
        assertTrue(body.contains("error") || body.isEmpty(),
                "El usuario no debería tener sesión activa");
    }


    // ============================
    // CHECKOUT
    // ============================

    @When("en audiomusica inicio el checkout")
    public void inicioElCheckout() {
        ensureClient();
        response = audioMusicaApiClient.iniciarCheckout();
        Constant.lastResponse = response;
    }

    @Then("en audiomusica la respuesta debe indicar ingreso al checkout")
    public void laRespuestaDebeIndicarIngresoAlCheckout() {
        assertEquals(200, response.getStatusCode(),
                "No se ingresó correctamente al checkout");
    }

    @When("en audiomusica inicio el checkout sin completar datos")
    public void inicioCheckoutSinDatos() {
        ensureClient();
        response = audioMusicaApiClient.iniciarCheckoutSinDatos();
        Constant.lastResponse = response;
    }

    @Then("en audiomusica la respuesta debe mostrar mensaje de campos obligatorios")
    public void laRespuestaDebeMostrarMensajeDeCamposObligatorios() {
        assertEquals(400, response.getStatusCode(),
                "No se validaron los campos obligatorios");
    }

    @When("en audiomusica escribo el correo {string} en checkout de audiomusica")
    public void escriboCorreoCheckout(String correo) {
        ensureClient();
        response = audioMusicaApiClient.enviarCorreoCheckout(correo);
        Constant.lastResponse = response;
    }

    @Then("en audiomusica la respuesta debe mostrar mensaje de correo inválido")
    public void laRespuestaDebeMostrarMensajeDeCorreoInvalido() {
        assertEquals(400, response.getStatusCode(),
                "El correo debería ser inválido");
    }

   @And("en audiomusica presiono continuar")
    public void presionoContinuarEnAudiomusica() {
        ensureClient();
        response = audioMusicaApiClient.presionarContinuar();
        Constant.lastResponse = response;
    }

    @Then("en audiomusica la respuesta debe indicar que se continuó correctamente")
    public void laRespuestaDebeIndicarQueSeContinuoCorrectamente() {
        assertEquals(200, response.getStatusCode(),
                "No se pudo continuar correctamente");
    }
}


