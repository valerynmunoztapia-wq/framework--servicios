package ApiClient;

import io.restassured.response.Response;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class MarketplaceFApiPage extends ApiClient {

    public MarketplaceFApiPage(String baseUrl) {
        super(baseUrl);
    }

    // 🔵 Navegación
    public Response abrirApiPrincipal() {
        return getRequest("/");
    }

    // 🔵 Login
    public Response login(String correo, String password) {
        String body = "{ \"email\": \"" + correo + "\", \"password\": \"" + password + "\" }";
        return postRequest("/auth/login", body);
    }

    public void validarLoginExitoso(Response response) {
        String token = response.jsonPath().getString("token");
        assertTrue(token != null && !token.isEmpty(), "Login fallido: no se recibió token");
    }

    public boolean validarLoginError(Response response) {
        String error = response.jsonPath().getString("error");
        return error != null && !error.isEmpty();
    }

    // 🔵 Registro
    public Response registrarUsuario(String correo, String password) {
        String body = "{ \"email\": \"" + correo + "\", \"password\": \"" + password + "\" }";
        return postRequest("/auth/register", body);
    }

    // 🔵 Búsqueda
    public Response buscarProducto(String producto) {
        return getRequest("/search?query=" + producto);
    }

    public void validarResultadosBusqueda(Response response, String producto) {
        List<String> nombres = response.jsonPath().getList("results.name");
        assertTrue(nombres.stream().anyMatch(n -> n.toLowerCase().contains(producto.toLowerCase())),
                "No se encontraron resultados para: " + producto);
    }

    // 🔵 Carrito
    public Response agregarAlCarrito(String productoId) {
        String body = "{ \"productId\": \"" + productoId + "\" }";
        return postRequest("/cart/add", body);
    }

    public Response obtenerCarrito() {
        return getRequest("/cart");
    }

    public void validarProductoEnCarrito(Response response, String productoId) {
        List<String> productos = response.jsonPath().getList("cart.items.id");
        assertTrue(productos.contains(productoId), "El producto no está en el carrito");
    }

    public Response eliminarDelCarrito(String productoId) {
        return deleteRequest("/cart/remove/" + productoId);
    }

    public void validarCarritoVacio(Response response) {
        List<String> productos = response.jsonPath().getList("cart.items");
        assertTrue(productos.isEmpty(), "El carrito no está vacío");
    }

    // 🔵 Checkout
    public Response iniciarCheckout() {
        return postRequest("/checkout/start", "{}");
    }

    public void validarIngresoCheckout(Response response) {
        String estado = response.jsonPath().getString("status");
        assertEquals("checkout_started", estado, "No se inició el checkout");
    }

    public Response iniciarCheckoutSinDatos() {
        return postRequest("/checkout/start", "{}");
    }

    public boolean validarCamposObligatorios(Response response) {
        List<String> errores = response.jsonPath().getList("errors");
        return errores != null && !errores.isEmpty();
    }

    // 🔵 Contacto con vendedor
    public Response contactarVendedorMessenger(String producto) {
        String body = "{ \"product\": \"" + producto + "\", \"message\": \"Hola, estoy interesado\" }";
        return postRequest("/messenger/contact", body);
    }
}
