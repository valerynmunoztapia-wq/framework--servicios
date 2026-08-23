package ApiClient;

import io.restassured.response.Response;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class AudioMusicaApiPage extends ApiClient {

    public AudioMusicaApiPage(String baseUrl) {
        super(baseUrl);
    }

    // 🔵 Búsqueda
    public Response buscarProducto(String producto) {
        return get("/search?query=" + producto);
    }

    public void validarResultadosBusqueda(Response response, String producto) {
        List<String> nombres = response.jsonPath().getList("results.name");
        assertTrue(nombres.stream().anyMatch(n -> n.toLowerCase().contains(producto.toLowerCase())),
                "No se encontraron resultados para: " + producto);
    }

    public boolean noExistenProductos(Response response) {
        List<String> resultados = response.jsonPath().getList("results");
        return resultados == null || resultados.isEmpty();
    }

    // 🔵 Carrito
    public Response agregarAlCarrito(String productoId) {
        String body = "{ \"productId\": \"" + productoId + "\" }";
        return post("/cart/add", body);
    }

    public Response obtenerCarrito() {
        return get("/cart");
    }

    public void validarProductoEnCarrito(Response response, String productoId) {
        List<String> productos = response.jsonPath().getList("cart.items.id");
        assertTrue(productos.contains(productoId), "El producto no está en el carrito");
    }

    public Response eliminarDelCarrito(String productoId) {
        return delete("/cart/remove/" + productoId);
    }

    public void validarCarritoVacio(Response response) {
        List<String> productos = response.jsonPath().getList("cart.items");
        assertTrue(productos.isEmpty(), "El carrito no está vacío");
    }

    public Response actualizarCantidad(String productoId, int cantidad) {
        String body = "{ \"productId\": \"" + productoId + "\", \"quantity\": " + cantidad + " }";
        return put("/cart/update", body);
    }

    public void validarCantidad(Response response, int cantidadEsperada) {
        int cantidad = response.jsonPath().getInt("cart.items[0].quantity");
        assertEquals(cantidadEsperada, cantidad, "La cantidad no coincide");
    }

    public void validarSubtotal(Response response) {
        double subtotal = response.jsonPath().getDouble("cart.subtotal");
        assertTrue(subtotal > 0, "El subtotal no se actualizó");
    }

    // 🔵 Login
    public Response login(String correo, String password) {
        String body = "{ \"email\": \"" + correo + "\", \"password\": \"" + password + "\" }";
        return post("/auth/login", body);
    }

    public void validarLoginExitoso(Response response) {
        String token = response.jsonPath().getString("token");
        assertTrue(token != null && !token.isEmpty(), "Login fallido: no se recibió token");
    }

    public boolean validarMensajeError(Response response) {
        String error = response.jsonPath().getString("error");
        return error != null && !error.isEmpty();
    }

    // 🔵 Checkout
    public Response iniciarCheckout() {
        return post("/checkout/start", "{}");
    }

    public void validarIngresoCheckout(Response response) {
        String estado = response.jsonPath().getString("status");
        assertEquals("checkout_started", estado, "No se inició el checkout");
    }

    public Response iniciarCheckoutSinDatos() {
        return post("/checkout/start", "{}");
    }

    public boolean validarCamposObligatorios(Response response) {
        List<String> errores = response.jsonPath().getList("errors");
        return errores != null && !errores.isEmpty();
    }

    public Response enviarCorreoCheckout(String correo) {
        String body = "{ \"email\": \"" + correo + "\" }";
        return post("/checkout/email", body);
    }

    public boolean validarCorreoInvalido(Response response) {
        String error = response.jsonPath().getString("error");
        return error != null && error.toLowerCase().contains("correo");
    }
}



