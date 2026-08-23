Feature: Comprar producto en Audiomusica (API)

  @Marketplace @TC-005
  Scenario: Buscar un producto inexistente
    Given la API base de Audiomusica es "https://api.audiomusica.com"
    When busco el producto "zzzdddd123"
    Then la respuesta debe indicar que no existen productos

  @Marketplace @TC-006
  Scenario: Agregar producto al carrito
    Given la API base de Audiomusica es "https://api.audiomusica.com"
    When busco el producto "GUITARRA"
    Then la respuesta debe incluir productos
    When agrego el producto "GUITARRA" al carrito
    Then el producto "GUITARRA" debe estar en el carrito

  @Marketplace @TC-007
  Scenario: Agregar múltiples unidades
    Given la API base de Audiomusica es "https://api.audiomusica.com"
    When busco el producto "GUITARRA"
    Then la respuesta debe incluir productos
    When agrego el producto "GUITARRA" al carrito
    And aumento la cantidad del producto a 2
    Then la cantidad en el carrito debe ser 2
    And el subtotal debe actualizarse

  @Marketplace @TC-008
  Scenario: Eliminar producto del carrito
    Given la API base de Audiomusica es "https://api.audiomusica.com"
    When agrego el producto "GUITARRA" al carrito
    And elimino el producto "GUITARRA"
    Then el carrito debe estar vacío

  @Marketplace @TC-009
  Scenario: Carrito persistente
    Given la API base de Audiomusica es "https://api.audiomusica.com"
    When agrego el producto "GUITARRA" al carrito
    And refresco el carrito
    Then el producto "GUITARRA" debe seguir en el carrito

  @Marketplace @TC-010
  Scenario: Login exitoso
    Given la API base de Audiomusica es "https://api.audiomusica.com"
    When inicio sesión con correo "usuario@gmail.com" y contraseña "Password123"
    Then el login debe ser exitoso

  @Marketplace @TC-013
  Scenario: Login inválido
    Given la API base de Audiomusica es "https://api.audiomusica.com"
    When inicio sesión con correo "usuario@gmail.com" y contraseña "PasswordIncorrecta123"
    Then la respuesta debe mostrar mensaje de error
    And el usuario debe permanecer sin sesión

  @Marketplace @TC-014
  Scenario: Inicio del proceso de checkout
    Given la API base de Audiomusica es "https://api.audiomusica.com"
    When agrego el producto "GUITARRA" al carrito
    And inicio el checkout
    Then la respuesta debe indicar ingreso al checkout
    And escribo el correo "correo@gmail" en checkout

  @Marketplace @TC-019
  Scenario: Validar campos obligatorios del checkout
    Given la API base de Audiomusica es "https://api.audiomusica.com"
    When agrego el producto "GUITARRA" al carrito
    And inicio el checkout sin completar datos
    Then la respuesta debe mostrar mensaje de campos obligatorios

  @Marketplace @TC-018
  Scenario: Validar formato de correo
    Given la API base de Audiomusica es "https://api.audiomusica.com"
    When agrego el producto "GUITARRA" al carrito
    And inicio el checkout
    And escribo el correo "correo@" en checkout
    And presiono continuar
    Then la respuesta debe mostrar mensaje de correo inválido
