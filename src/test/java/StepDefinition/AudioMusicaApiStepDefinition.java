package StepDefinition;

import ObjectPage.AudiomusicaApiPage;
import io.cucumber.java.en.*;
import io.restassured.response.Response;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class AudiomusicaDefinition {

    private AudiomusicaApiPage audiomusicaPage;
    private Response response;
    private String ultimoProducto;

    @Given("la API base de Audiomusica es {string}")
    public void laApiBaseDeAudiomusicaEs(String baseUrl) {
        audiomusicaPage = new AudiomusicaApiPage(baseUrl);
    }

    // 🔵 Búsqueda
    @When("busco el producto {string}")
    public void buscoElProducto(String producto) {
        ultimoProducto = producto;
        response = audiomusicaPage.buscarProducto(producto);
    }

    @Then("la respuesta debe incluir productos")
    public void laRespuestaDebeIncluirProductos() {
        audiomusicaPage.validarResultadosBusqueda(response, ultimoProducto);
    }

    @Then("la respuesta debe indicar que no existen productos")
    public void laRespuestaDebeIndicarQueNoExistenProductos() {
        assertTrue(audiomusicaPage.noExistenProductos(response));
    }

    // 🔵 Carrito
    @When("agrego el producto {string} al carrito")
    public void agregoElProductoAlCarrito(String productoId) {
        response = audiomusicaPage.agregarAlCarrito(productoId);
    }

    @Then("el producto {string} debe estar en el carrito")
    public void elProductoDebeEstarEnElCarrito(String productoId) {
        Response carrito = audiomusicaPage.obtenerCarrito();
        audiomusicaPage.validarProductoEnCarrito(carrito, productoId);
    }

    @When("elimino el producto {string}")
    public void eliminoElProducto(String productoId) {
        response = audiomusicaPage.eliminarDelCarrito(productoId);
    }

    @Then("el carrito debe estar vacío")
    public void elCarritoDebeEstarVacio() {
        audiomusicaPage.validarCarritoVacio(audiomusicaPage.obtenerCarrito());
    }

    @When("aumento la cantidad del producto a {int}")
    public void aumentoLaCantidadDelProducto(int cantidad) {
        response = audiomusicaPage.actualizarCantidad(ultimoProducto, cantidad);
    }

    @Then("la cantidad en el carrito debe ser {int}")
    public void laCantidadEnElCarritoDebeSer(int cantidad) {
        audiomusicaPage.validarCantidad(response, cantidad);
    }

    @Then("el subtotal debe actualizarse")
    public void elSubtotalDebeActualizarse() {
        audiomusicaPage.validarSubtotal(response);
    }

    // 🔵 Login
    @When("inicio sesión con correo {string} y contraseña {string}")
    public void inicioSesion(String correo, String password) {
        response = audiomusicaPage.login(correo, password);
    }

    @Then("el login debe ser exitoso")
    public void elLoginDebeSerExitoso() {
        audiomusicaPage.validarLoginExitoso(response);
    }

    @Then("la respuesta debe mostrar mensaje de error")
    public void laRespuestaDebeMostrarMensajeDeError() {
        assertTrue(audiomusicaPage.validarMensajeError(response));
    }

    // 🔵 Checkout
    @When("inicio el checkout")
    public void inicioElCheckout() {
        response = audiomusicaPage.iniciarCheckout();
    }

    @Then("la respuesta debe indicar ingreso al checkout")
    public void laRespuestaDebeIndicarIngresoAlCheckout() {
        audiomusicaPage.validarIngresoCheckout(response);
    }

    @When("inicio el checkout sin completar datos")
    public void inicioCheckoutSinDatos() {
        response = audiomusicaPage.iniciarCheckoutSinDatos();
    }

    @Then("la respuesta debe mostrar mensaje de campos obligatorios")
    public void laRespuestaDebeMostrarMensajeDeCamposObligatorios() {
        assertTrue(audiomusicaPage.validarCamposObligatorios(response));
    }

    @When("escribo el correo {string} en checkout")
    public void escriboCorreoCheckout(String correo) {
        response = audiomusicaPage.enviarCorreoCheckout(correo);
    }

    @Then("la respuesta debe mostrar mensaje de correo inválido")
    public void laRespuestaDebeMostrarMensajeDeCorreoInvalido() {
        assertTrue(audiomusicaPage.validarCorreoInvalido(response));
    }
}
