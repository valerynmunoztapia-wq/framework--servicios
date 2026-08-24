package StepDefinition;

import ApiClient.MarketplaceFApiClient;
import io.cucumber.java.en.*;
import io.restassured.RestAssured;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class MarketplaceFApiDefinition {

    private static final String DEFAULT_BASE_URL = "http://localhost:3000";
    private MarketplaceFApiClient marketplaceFApiClient;
    private Response response;
    private String ultimoProducto;
    private String baseUrl = DEFAULT_BASE_URL;
    private Map<String, Object> primerResultado;

    @Given("la API base de Marketplace es {string}")
    public void laApiBaseDeMarketplaceEs(String baseUrl) {
        this.baseUrl = baseUrl;
        marketplaceFApiClient = new MarketplaceFApiClient(baseUrl);
    }

    private void ensureClient() {
        if (marketplaceFApiClient == null) {
            marketplaceFApiClient = new MarketplaceFApiClient(baseUrl);
        }
    }

    private void resetCart() {
        RestAssured.given()
                .relaxedHTTPSValidation()
                .when()
                .post(baseUrl + "/cart/reset");
    }

    @Then("la API responde con status 200")
    public void laApiRespondeConStatus200() {
        ensureClient();
        response = marketplaceFApiClient.abrirApiPrincipal();
        assertEquals(200, response.getStatusCode(), "La API no respondió con 200");
    }

    // Login
    @When("inicio sesión con correo {string} y contraseña {string}")
    public void inicioSesion(String correo, String password) {
        ensureClient();
        response = marketplaceFApiClient.login(correo, password);
    }

    @Then("el login debe ser exitoso")
    public void elLoginDebeSerExitoso() {
        marketplaceFApiClient.validarLogin(response);
    }

    @Then("debería mostrarse un mensaje de error de login")
    public void deberiaMostrarseUnMensajeDeErrorDeLogin() {
        assertTrue(marketplaceFApiClient.validarLoginError(response));
    }

    // Registro
    @When("registro usuario con correo {string} y contraseña {string}")
    public void registroUsuario(String correo, String password) {
        ensureClient();
        response = marketplaceFApiClient.registrar(correo, password);
    }

    @Then("debo visualizar {string}")
    public void deboVisualizar(String mensaje) {
        assertEquals(mensaje, response.jsonPath().getString("message"));
    }

    // Búsqueda
    @When("busco el producto {string}")
    public void buscoElProducto(String producto) {
        ensureClient();
        ultimoProducto = producto;
        response = marketplaceFApiClient.buscarProducto(producto);
    }

    @When("busco productos en la categoría {string}")
    public void buscoProductosEnLaCategoria(String categoria) {
        ensureClient();
        response = marketplaceFApiClient.buscarProducto(categoria);
    }

    @Then("los resultados deben pertenecer a la categoría {string}")
    public void losResultadosDebenPertenecerALaCategoria(String categoria) {
        List<String> categorias = response.jsonPath().getList("results.category");
        assertNotNull(categorias, "La respuesta no contiene categorías");
        assertFalse(categorias.isEmpty(), "No se encontraron resultados para la categoría");
        assertTrue(categorias.stream().allMatch(cat -> categoria.equalsIgnoreCase(String.valueOf(cat))),
                "Hay productos fuera de la categoría esperada");
    }

    @Then("los resultados deben incluir {string}")
    public void losResultadosDebenIncluir(String producto) {
        marketplaceFApiClient.validarProductoEncontrado(response, producto);
    }

    @When("refresco la búsqueda")
    public void refrescoLaBusqueda() {
        ensureClient();
        response = marketplaceFApiClient.buscarProducto(ultimoProducto);
    }

    @And("selecciono el primer resultado")
    public void seleccionoElPrimerResultado() {
        List<Map<String, Object>> resultados = response.jsonPath().getList("results");
        assertNotNull(resultados, "No hay resultados para seleccionar");
        assertFalse(resultados.isEmpty(), "No hay resultados para seleccionar");
        primerResultado = resultados.get(0);
    }

    @Then("debería mostrar el detalle del producto con nombre, precio y vendedor")
    public void deberiaMostrarDetalleProducto() {
        assertNotNull(primerResultado, "No se seleccionó ningún producto");
        assertNotNull(primerResultado.get("name"), "Falta nombre del producto");
        assertNotNull(primerResultado.get("price"), "Falta precio del producto");
        assertNotNull(primerResultado.get("vendor"), "Falta vendedor del producto");
    }

    // Carrito
    @When("agrego el producto {string} al carrito")
    public void agregoElProductoAlCarrito(String productoId) {
        ensureClient();
        resetCart();
        response = marketplaceFApiClient.agregarAlCarrito(productoId);
    }

    @Given("tengo un producto {string} en el carrito")
    public void tengoUnProductoEnElCarrito(String productoId) {
        ensureClient();
        resetCart();
        response = marketplaceFApiClient.agregarAlCarrito(productoId);
    }

    @Then("el producto {string} debe estar en el carrito")
    public void elProductoDebeEstarEnElCarrito(String productoId) {
        Response carrito = marketplaceFApiClient.obtenerCarrito();
        marketplaceFApiClient.validarProductoEnCarrito(carrito, productoId);
    }

    @When("elimino el producto {string}")
    public void eliminoElProducto(String productoId) {
        ensureClient();
        response = marketplaceFApiClient.eliminarDelCarrito(productoId);
    }

    @Then("el carrito debería quedar vacío")
    public void elCarritoDeberiaQuedarVacio() {
        marketplaceFApiClient.validarCarritoVacio(marketplaceFApiClient.obtenerCarrito());
    }

    @When("refresco el carrito")
    public void refrescoElCarrito() {
        ensureClient();
        response = marketplaceFApiClient.obtenerCarrito();
    }

    @Then("el producto {string} debe seguir en el carrito")
    public void elProductoDebeSeguirEnElCarrito(String productoId) {
        marketplaceFApiClient.validarProductoEnCarrito(response, productoId);
    }

    // Checkout
    @When("inicio el checkout")
    public void inicioElCheckout() {
        ensureClient();
        response = marketplaceFApiClient.iniciarCheckout();
    }

    @Then("debería mostrarse la pantalla de checkout")
    public void deberiaMostrarseLaPantallaDeCheckout() {
        marketplaceFApiClient.validarCheckout(response);
    }

    @When("inicio el checkout sin completar datos")
    public void inicioCheckoutSinDatos() {
        ensureClient();
        response = RestAssured.given()
                .relaxedHTTPSValidation()
                .contentType("application/json")
                .body("{\"email\":\"\",\"password\":\"\"}")
                .when()
                .post(baseUrl + "/checkout/start");
    }

    @Then("debería mostrar mensajes de error en los campos obligatorios")
    public void deberiaMostrarMensajesDeErrorEnLosCamposObligatorios() {
        assertTrue(marketplaceFApiClient.validarCamposObligatorios(response));
    }

    // Contacto con vendedor
    @When("contacto al vendedor por Messenger")
    public void contactoAlVendedorPorMessenger() {
        ensureClient();
        response = marketplaceFApiClient.contactarSoporte("Consulta sobre producto " + ultimoProducto);
    }

    @Then("debería poder enviar un mensaje al vendedor")
    public void deberiaPoderEnviarUnMensajeAlVendedor() {
        assertEquals("message_sent", response.jsonPath().getString("status"));
    }
}
