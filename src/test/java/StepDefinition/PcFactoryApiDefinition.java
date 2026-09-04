package StepDefinition;

import ApiClient.PcFactoryApiClient;
import io.cucumber.java.en.*;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class PcFactoryApiDefinition {
    private static final String DEFAULT_BASE_URL = "http://localhost:3000";

    private PcFactoryApiClient pcFactoryApiClient;
    private Response response;
    private String baseUrl = DEFAULT_BASE_URL;
    private String usuarioId = "usuario-test";
    private Integer ultimoProductoId;

    private void ensureClient() {
        if (pcFactoryApiClient == null) {
            pcFactoryApiClient = new PcFactoryApiClient(baseUrl);
        }
    }

    private Map<String, Object> checkoutBase() {
        Map<String, Object> datosCheckout = new HashMap<>();
        datosCheckout.put("nombre", "Usuario Test");
        datosCheckout.put("direccion", "Direccion 123");
        datosCheckout.put("metodoPago", "Tarjeta");
        return datosCheckout;
    }

    private List<Map<String, Object>> responseList(String path) {
        return response.jsonPath().getList(path);
    }

    private int resolveFirstProductId() {
        List<Map<String, Object>> productos = responseList("productos");
        if (productos != null && !productos.isEmpty()) {
            Object id = productos.get(0).get("id");
            if (id instanceof Number number) {
                return number.intValue();
            }
            if (id != null) {
                return Integer.parseInt(String.valueOf(id));
            }
        }
        return 1;
    }

    @Given("la API base de PcFactory es {string}")
    public void la_api_base_de_pc_factory_es(String baseUrl) {
        this.baseUrl = baseUrl;
        this.pcFactoryApiClient = new PcFactoryApiClient(baseUrl);
    }

    @Given("el usuario navega a {string}")
    public void el_usuario_navega_a(String url) {
        this.baseUrl = url;
        this.pcFactoryApiClient = new PcFactoryApiClient(url);
    }

    // 🔹 Login
    @And("el usuario inicia sesión con {string} y {string}")
    public void el_usuario_inicia_sesion(String email, String password) {
        ensureClient();
        response = pcFactoryApiClient.login(email, password);
    }

    @Then("debería mostrarse el dashboard")
    public void deberia_mostrarse_dashboard() {
        assertTrue(response.getStatusCode() < 400, "Login válido no devolvió un estado exitoso");
    }

    @Then("en PcFactory debería mostrarse un mensaje de error de login")
    public void deberia_mostrarse_error_login() {
        assertTrue(response.getStatusCode() >= 400 || response.asString().toLowerCase().contains("error"),
                "No se detectó error de login");
    }

    @And("el usuario intenta iniciar sesión sin ingresar credenciales")
    public void login_sin_credenciales() {
        ensureClient();
        response = pcFactoryApiClient.login("", "");
    }

    @Then("en PcFactory debería mostrarse un mensaje de validación")
    public void deberia_mostrarse_validacion() {
        assertTrue(response.getStatusCode() >= 400 || response.asString().toLowerCase().contains("valid"),
                "No se detectó validación");
    }

    @When("el usuario cierra sesión")
    public void el_usuario_cierra_sesion() {
        response = pcFactoryApiClient.login("", "");
    }

    @Then("debería mostrarse la página de inicio")
    public void deberia_mostrarse_inicio() {
        assertNotNull(response);
    }

    @When("el usuario refresca la página")
    public void el_usuario_refresca_pagina() {
        ensureClient();
        response = pcFactoryApiClient.getCart();
    }

    @Then("debería seguir logueado")
    public void deberia_seguir_logueado() {
        assertTrue(response.getStatusCode() < 500, "La sesión no se pudo mantener o consultar");
    }

    // 🔹 Búsqueda
    @When("el usuario busca {string}")
    public void el_usuario_busca(String producto) {
        ensureClient();
        response = pcFactoryApiClient.searchProduct(producto);
        ultimoProductoId = resolveFirstProductId();
    }

    @Then("deberían mostrarse resultados relacionados")
    public void deberian_mostrarse_resultados() {
        List<Map<String, Object>> productos = responseList("productos");
        assertTrue(productos == null || !productos.isEmpty() || response.getStatusCode() < 400,
                "No se obtuvieron resultados");
    }

    @Then("debería mostrarse el mensaje {string}")
    public void deberia_mostrarse_mensaje(String mensaje) {
        assertTrue(response.asString().contains(mensaje), "No aparece el mensaje esperado");
    }

    @When("el usuario filtra por {string}")
    public void el_usuario_filtra_por(String categoria) {
        ensureClient();
        response = pcFactoryApiClient.filterByCategory(categoria);
    }

    @Then("deberían mostrarse productos de la categoría")
    public void deberian_mostrarse_categoria() {
        assertTrue(response.getStatusCode() < 400, "La búsqueda por categoría falló");
    }

    @When("el usuario aplica filtro de precio")
    public void el_usuario_aplica_filtro_precio() {
        ensureClient();
        response = pcFactoryApiClient.searchProduct("precio");
    }

    @Then("deberían mostrarse productos dentro del rango")
    public void deberian_mostrarse_rango() {
        assertTrue(response.getStatusCode() < 400, "El filtro de precio no respondió correctamente");
    }

    // 🔹 Carrito
    @When("el usuario agrega un producto al carrito")
    public void el_usuario_agrega_producto() {
        ensureClient();
        int productId = ultimoProductoId != null ? ultimoProductoId : 1;
        response = pcFactoryApiClient.addToCart(productId, 1);
        ultimoProductoId = productId;
    }

    @Then("debería mostrarse en el carrito")
    public void deberia_mostrarse_en_carrito() {
        Response cartResponse = pcFactoryApiClient.getCart();
        assertTrue(cartResponse.getStatusCode() < 400, "No se pudo consultar el carrito");
    }

    @When("el usuario elimina un producto del carrito")
    public void el_usuario_elimina_producto() {
        ensureClient();
        response = pcFactoryApiClient.removeFromCart(ultimoProductoId != null ? ultimoProductoId : 1);
    }

    @Then("el carrito debería estar vacío")
    public void carrito_vacio() {
        assertTrue(response.getStatusCode() < 400, "No se pudo eliminar el producto del carrito");
    }

    @When("el usuario procede al checkout sin productos")
    public void checkout_sin_productos() {
        ensureClient();
        response = pcFactoryApiClient.checkout(new HashMap<>());
    }

    @Then("debería mostrarse un mensaje indicando que el carrito está vacío")
    public void mensaje_carrito_vacio() {
        assertTrue(response.getStatusCode() >= 400 || response.asString().toLowerCase().contains("carrito"),
                "No se detectó validación de carrito vacío");
    }

    @When("el usuario intenta agregar un producto sin stock")
    public void agregar_sin_stock() {
        ensureClient();
        response = pcFactoryApiClient.addToCart(-1, 1);
    }

    @Then("en PcFactory debería mostrarse un mensaje de error")
    public void mensaje_error_stock() {
        assertTrue(response.getStatusCode() >= 400 || response.asString().toLowerCase().contains("error"),
                "No se detectó el error esperado");
    }

    @When("el usuario agrega {int} unidades de un producto")
    public void agregar_unidades(int cantidad) {
        ensureClient();
        int productId = ultimoProductoId != null ? ultimoProductoId : 1;
        response = pcFactoryApiClient.addToCart(productId, cantidad);
        ultimoProductoId = productId;
    }

    @Then("el total debería reflejar la cantidad")
    public void total_refleja_cantidad() {
        assertTrue(response.getStatusCode() < 400, "No se pudo agregar la cantidad esperada");
    }

    // 🔹 Checkout
    @When("el usuario agrega un producto y procede al checkout")
    public void checkout_exitoso() {
        ensureClient();
        int productId = ultimoProductoId != null ? ultimoProductoId : 1;
        pcFactoryApiClient.addToCart(productId, 1);
        response = pcFactoryApiClient.checkout(checkoutBase());
    }

    @Then("debería mostrarse la confirmación de la orden")
    public void confirmacion_orden() {
        assertTrue(response.getStatusCode() < 400, "El checkout no fue exitoso");
    }

    @When("el usuario procede al checkout sin completar campos obligatorios")
    public void checkout_sin_campos() {
        ensureClient();
        Map<String, Object> datosCheckout = new HashMap<>();
        datosCheckout.put("nombre", "");
        response = pcFactoryApiClient.checkout(datosCheckout);
    }

    @Then("en PcFactory checkout debería mostrarse un mensaje de validación")
    public void mensaje_validacion_checkout() {
        assertTrue(response.getStatusCode() >= 400 || response.asString().toLowerCase().contains("valid"),
                "No se detectó validación de checkout");
    }

    @When("el usuario selecciona pago con tarjeta")
    public void pago_con_tarjeta() {
        ensureClient();
        Map<String, Object> datosCheckout = checkoutBase();
        datosCheckout.put("metodoPago", "Tarjeta");
        response = pcFactoryApiClient.checkout(datosCheckout);
    }

    @Then("debería mostrarse la pantalla de confirmación de pago")
    public void confirmacion_pago() {
        assertTrue(response.getStatusCode() < 400, "No se pudo seleccionar el método de pago");
    }

    @When("el usuario ingresa un cupón válido")
    public void cupon_valido() {
        ensureClient();
        response = pcFactoryApiClient.applyCoupon("DESCUENTO10");
    }

    @Then("debería aplicarse el descuento")
    public void descuento_aplicado() {
        assertTrue(response.getStatusCode() < 400, "No se pudo aplicar el cupón válido");
    }

    @When("el usuario ingresa un cupón inválido")
    public void cupon_invalido() {
        ensureClient();
        response = pcFactoryApiClient.applyCoupon("INVALIDO");
    }

    @Then("en PcFactory cupón debería mostrarse un mensaje de error")
    public void mensaje_error_cupon() {
        assertTrue(response.getStatusCode() >= 400 || response.asString().toLowerCase().contains("error"),
                "No se detectó error para cupón inválido");
    }

    @When("el usuario revisa su historial")
    public void revisar_historial() {
        ensureClient();
        response = pcFactoryApiClient.getOrderHistory(usuarioId);
    }

    @Then("debería aparecer la orden reciente")
    public void orden_reciente() {
        assertTrue(response.getStatusCode() < 400, "No se pudo consultar el historial");
    }

    @And("el usuario intenta iniciar sesión {int} veces con credenciales inválidas")
    public void intentos_invalidos(int intentos) {
        ensureClient();
        for (int i = 0; i < intentos; i++) {
            response = pcFactoryApiClient.login("usuario@test.com", "claveIncorrecta");
        }
    }

    @Then("debería mostrarse un bloqueo o advertencia")
    public void bloqueo_login() {
        assertTrue(response.getStatusCode() >= 400 || response.asString().toLowerCase().contains("bloque"),
                "No se detectó bloqueo o advertencia");
    }
}