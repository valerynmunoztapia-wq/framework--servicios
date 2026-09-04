package ApiClient;

import Core.BaseApiClient;
import io.restassured.response.Response;
import java.util.HashMap;
import java.util.Map;

public class PcFactoryApiClient extends BaseApiClient {

    public PcFactoryApiClient(String baseUrl) {
        super(baseUrl);
    }

    // 🔹 Login
    public Response login(String email, String password) {
        Map<String, Object> body = new HashMap<>();
        body.put("usuario", email);
        body.put("password", password);
        return post("/login", body);
    }

    // 🔹 Búsqueda de productos
    public Response searchProduct(String query) {
        return get("/productos?search=" + query);
    }

    // 🔹 Filtrar por categoría
    public Response filterByCategory(String categoria) {
        return get("/productos?categoria=" + categoria);
    }

    // 🔹 Agregar producto al carrito
    public Response addToCart(int productId, int cantidad) {
        Map<String, Object> body = new HashMap<>();
        body.put("productoId", productId);
        body.put("cantidad", cantidad);
        return post("/carrito/agregar", body);
    }

    // 🔹 Eliminar producto del carrito
    public Response removeFromCart(int productId) {
        Map<String, Object> body = new HashMap<>();
        body.put("productoId", productId);
        return post("/carrito/eliminar", body);
    }

    // 🔹 Validar carrito
    public Response getCart() {
        return get("/carrito");
    }

    // 🔹 Checkout
    public Response checkout(Map<String, Object> datosCheckout) {
        return post("/checkout", datosCheckout);
    }

    // 🔹 Historial de órdenes
    public Response getOrderHistory(String usuarioId) {
        return get("/ordenes?usuario=" + usuarioId);
    }

    // 🔹 Aplicar cupón
    public Response applyCoupon(String cupon) {
        Map<String, Object> body = new HashMap<>();
        body.put("codigo", cupon);
        return post("/checkout/cupon", body);
    }
}
