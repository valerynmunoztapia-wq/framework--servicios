@AudioMusica
Feature: Comprar producto en Audiomusica (API)

  Background:
    Scenario: Verificar que la API de Audiomusica está disponible
    Given la API base de Audiomusica es "http://localhost:3000"
    When hago una petición GET a la API de audiomusica
    Then la API de audiomusica responde con status 200

  @AudioMusica @TC-005
  Scenario: Buscar un producto inexistente
    When busco el producto en audiomusica "999"
    Then la respuesta debe indicar que no existen productos en audiomusica

  @AudioMusica @TC-006
  Scenario: Agregar producto al carrito de audiomusica
    When busco el producto en audiomusica "GUITARRA"
    Then la respuesta debe incluir productos en audiomusica
    When agrego el producto "GUITARRA" al carrito de audiomusica
    Then el producto "GUITARRA" debe estar en el carrito de audiomusica

  @AudioMusica @TC-007
  Scenario: Agregar múltiples unidades
    Given la API base de Audiomusica es "http://localhost:3000"
    When busco el producto en audiomusica "GUITARRA"
    Then la respuesta debe incluir productos en audiomusica
    When agrego el producto "GUITARRA" al carrito de audiomusica
    And aumento la cantidad del producto en audiomusica a 2
    Then la cantidad en el carrito de audiomusica debe ser 2
    And el subtotal de audiomusica debe actualizarse

  @AudioMusica @TC-008
  Scenario: Eliminar producto del carrito
    Given la API base de Audiomusica es "http://localhost:3000"
    When agrego el producto "GUITARRA" al carrito de audiomusica
    And elimino el producto "GUITARRA" del carrito de audiomusica
    Then el carrito de audiomusica debe estar vacío

  @AudioMusica @TC-009
  Scenario: Carrito persistente
    Given la API base de Audiomusica es "http://localhost:3000"
    When agrego el producto "GUITARRA" al carrito de audiomusica
    And refresco el carrito de audiomusica
    Then el producto "GUITARRA" debe estar en el carrito de audiomusica

  @AudioMusica @TC-010
  Scenario: Login exitoso
    Given la API base de Audiomusica es "http://localhost:3000"
    When inicio sesión en audiomusica con correo "usuario@gmail.com" y contraseña "Password123"
    Then en audiomusica la respuesta debe indicar login exitoso

  @AudioMusica @TC-013
  Scenario: Login inválido
    Given la API base de Audiomusica es "http://localhost:3000"
    When inicio sesión en audiomusica con correo "usuario@gmail.com" y contraseña "PasswordIncorrecta123"
    Then en audiomusica la respuesta debe indicar login fallido
    And el usuario de audiomusica debe permanecer sin sesión

  @AudioMusica @TC-014
  Scenario: Inicio del proceso de checkout
    Given la API base de Audiomusica es "http://localhost:3000"
    When agrego el producto "GUITARRA" al carrito de audiomusica
    And en audiomusica inicio el checkout
    Then en audiomusica la respuesta debe indicar ingreso al checkout
    And en audiomusica escribo el correo "correo@gmail" en checkout de audiomusica

  @AudioMusica @TC-019
  Scenario: Validar campos obligatorios del checkout
    Given la API base de Audiomusica es "http://localhost:3000"
    When agrego el producto "GUITARRA" al carrito de audiomusica
    And en audiomusica inicio el checkout sin completar datos
    Then en audiomusica la respuesta debe mostrar mensaje de campos obligatorios

  @AudioMusica @TC-018
  Scenario: Validar formato de correo
    Given la API base de Audiomusica es "http://localhost:3000"
    When agrego el producto "GUITARRA" al carrito de audiomusica
    And en audiomusica inicio el checkout
    And en audiomusica escribo el correo "correo@" en checkout de audiomusica
    And en audiomusica presiono continuar
    Then en audiomusica la respuesta debe mostrar mensaje de correo inválido
