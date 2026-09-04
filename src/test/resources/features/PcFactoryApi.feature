Feature: Flujo completo de compra en PC Factory
  Como cliente
  Quiero iniciar sesión, buscar, agregar al carrito y hacer checkout
  Para poder completar una compra

  Background:
    Given el usuario navega a "http://localhost:3000"

  @PcFactory @TC-001
  Scenario: Login válido
    And el usuario inicia sesión con "usuario@test.com" y "password123"
    Then debería mostrarse el dashboard

  @PcFactory @TC-002
  Scenario: Login inválido
    And el usuario inicia sesión con "usuario@test.com" y "claveIncorrecta"
    Then en PcFactory debería mostrarse un mensaje de error de login

  @PcFactory @TC-003
  Scenario: Login con campos vacíos
    And el usuario intenta iniciar sesión sin ingresar credenciales
    Then en PcFactory debería mostrarse un mensaje de validación

  @PcFactory @TC-004
  Scenario: Logout exitoso
    And el usuario inicia sesión con "usuario@test.com" y "password123"
    When el usuario cierra sesión
    Then debería mostrarse la página de inicio

  @PcFactory @TC-005
  Scenario: Persistencia de sesión
    And el usuario inicia sesión con "usuario@test.com" y "password123"
    When el usuario refresca la página
    Then debería seguir logueado


  @PcFactory @TC-006
  Scenario: Búsqueda de producto existente
    And el usuario inicia sesión con "usuario@test.com" y "password123"
    When el usuario busca "Notebook"
    Then deberían mostrarse resultados relacionados

  @PcFactory @TC-007
  Scenario: Búsqueda sin resultados
    And el usuario inicia sesión con "usuario@test.com" y "password123"
    When el usuario busca "XYZ123"
    Then debería mostrarse el mensaje "No se encontraron resultados"

  @PcFactory @TC-008
  Scenario: Búsqueda por categoría
    And el usuario inicia sesión con "usuario@test.com" y "password123"
    When el usuario filtra por "Monitores"
    Then deberían mostrarse productos de la categoría

  @PcFactory @TC-009
  Scenario: Búsqueda con filtros avanzados
    And el usuario inicia sesión con "usuario@test.com" y "password123"
    When el usuario aplica filtro de precio
    Then deberían mostrarse productos dentro del rango


  @PcFactory @TC-010
  Scenario: Agregar producto al carrito
    And el usuario inicia sesión con "usuario@test.com" y "password123"
    When el usuario agrega un producto al carrito
    Then debería mostrarse en el carrito

  @PcFactory @TC-011
  Scenario: Eliminar producto del carrito
    And el usuario inicia sesión con "usuario@test.com" y "password123"
    When el usuario elimina un producto del carrito
    Then el carrito debería estar vacío

  @PcFactory @TC-012
  Scenario: Carrito vacío
    And el usuario inicia sesión con "usuario@test.com" y "password123"
    When el usuario procede al checkout sin productos
    Then debería mostrarse un mensaje indicando que el carrito está vacío

  @PcFactory @TC-013
  Scenario: Validación de stock
    And el usuario inicia sesión con "usuario@test.com" y "password123"
    When el usuario intenta agregar un producto sin stock
    Then en PcFactory debería mostrarse un mensaje de error

  @PcFactory @TC-014
  Scenario: Cantidad de productos
    And el usuario inicia sesión con "usuario@test.com" y "password123"
    When el usuario agrega 3 unidades de un producto
    Then el total debería reflejar la cantidad


  @PcFactory @TC-015
  Scenario: Checkout exitoso
    And el usuario inicia sesión con "usuario@test.com" y "password123"
    When el usuario agrega un producto y procede al checkout
    Then debería mostrarse la confirmación de la orden

  @PcFactory @TC-016
  Scenario: Checkout con datos faltantes
    And el usuario inicia sesión con "usuario@test.com" y "password123"
    When el usuario procede al checkout sin completar campos obligatorios
    Then en PcFactory checkout debería mostrarse un mensaje de validación

  @PcFactory @TC-017
  Scenario: Selección de método de pago
    And el usuario inicia sesión con "usuario@test.com" y "password123"
    When el usuario selecciona pago con tarjeta
    Then debería mostrarse la pantalla de confirmación de pago

  @PcFactory @TC-018
  Scenario: Validación de cupones válidos
    And el usuario inicia sesión con "usuario@test.com" y "password123"
    When el usuario ingresa un cupón válido
    Then debería aplicarse el descuento

  @PcFactory @TC-019
  Scenario: Validación de cupones inválidos
    And el usuario inicia sesión con "usuario@test.com" y "password123"
    When el usuario ingresa un cupón inválido
    Then en PcFactory cupón debería mostrarse un mensaje de error

  @PcFactory @TC-020
  Scenario: Historial de órdenes
    And el usuario inicia sesión con "usuario@test.com" y "password123"
    When el usuario revisa su historial
    Then debería aparecer la orden reciente

  @PcFactory @TC-021
  Scenario: Seguridad de login
    And el usuario intenta iniciar sesión 5 veces con credenciales inválidas
    Then debería mostrarse un bloqueo o advertencia

  @PcFactory @TC-022
  Scenario: Flujo completo de compra
    And el usuario inicia sesión con "usuario@test.com" y "password123"
    When el usuario busca "Notebook"
    And agrega el primer producto al carrito
    And procede al checkout
    Then debería mostrarse la confirmación de la orden
