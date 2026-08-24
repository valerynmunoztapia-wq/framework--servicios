package ApiClient;

import Core.BaseApiClient;
import io.restassured.response.Response;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MarketplaceFApiClient extends BaseApiClient {

    public MarketplaceFApiClient(String baseUrl) {
        super(baseUrl);
    }

    // HOME
    public Response abrirApiPrincipal() {
        return get("/");
    }

    // LOGIN
    public Response login(String usuario, String password) {
        String body = "{ \"user\": \"" + usuario + "\", \"password\": \"" + password + "\" }";
        return post("/auth/login", body);
    }

    public void validarLogin(Response response) {
        String token = response.jsonPath().getString("token");
        assertTrue(token != null && !token.isEmpty(), "Login fallido: no se recibió token");
    }

    // REGISTRO
    public Response registrar(String usuario, String email) {
        String body = "{ \"user\": \"" + usuario + "\", \"email\": \"" + email + "\" }";
        return post("/auth/register", body);
    }

    // BUSCAR PRODUCTO
    public Response buscarProducto(String producto) {
        return get("/search?query=" + producto);
    }
    public boolean validarLoginError(Response response) {
        String mensaje = response.jsonPath().getString("error");
        return mensaje != null && !mensaje.isEmpty();
    }

    public void validarProductoEncontrado(Response response, String nombreEsperado) {
        List<String> nombres = response.jsonPath().getList("results.name");
        assertTrue(nombres.contains(nombreEsperado), "El producto no fue encontrado");
    }

    // AGREGAR AL CARRITO
    public Response agregarAlCarrito(String productoId) {
        String body = "{ \"id\": \"" + productoId + "\" }";
        return post("/cart/add", body);
    }

    public Response obtenerCarrito() {
        return get("/cart");
    }

    public void validarProductoEnCarrito(Response response, String productoId) {
        List<String> productos = response.jsonPath().getList("cart.items.id");
        assertTrue(productos.contains(productoId), "El producto no está en el carrito");
    }

    // ELIMINAR DEL CARRITO
    public Response eliminarDelCarrito(String productoId) {
        return delete("/cart/remove/" + productoId);
    }

    public void validarCarritoVacio(Response response) {
        List<String> productos = response.jsonPath().getList("cart.items");
        assertTrue(productos.isEmpty(), "El carrito no está vacío");
    }

    // CHECKOUT
    public Response iniciarCheckout() {
        return post("/checkout/start", "{}");
    }

    public void validarCheckout(Response response) {
        String estado = response.jsonPath().getString("status");
        assertEquals("checkout_started", estado, "No se inició el checkout");
    }
    public boolean validarCamposObligatorios(Response response) {
        List<String> errores = response.jsonPath().getList("errors");
        return errores != null && !errores.isEmpty();
    }
    // CONTACTAR SOPORTE
    public Response contactarSoporte(String mensaje) {
        String body = "{ \"message\": \"" + mensaje + "\" }";
        return post("/messenger/contact", body);
    }
}

