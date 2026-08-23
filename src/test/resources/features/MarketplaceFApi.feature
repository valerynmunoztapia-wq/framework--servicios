@MarketplaceF @TC-001
Feature: Navegación en MarketplaceF (API)

  Scenario: Abro la API principal
    Given la API base de Marketplace es "https://api.miempresa.com/marketplace"
    Then la API responde con status 200

  @MarketplaceF @TC-002
  Scenario Outline: Login exitoso
    Given la API base de Marketplace es "https://api.miempresa.com/marketplace"
    When inicio sesión con correo "<correo>" y contraseña "<contraseña>"
    Then el login debe ser exitoso

    Examples:
      | correo            | contraseña |
      | test01@test.com   | Test1234   |
      | test02@test.com   | Test1234   |

  @MarketplaceF @TC-003
  Scenario Outline: Login inválido
    Given la API base de Marketplace es "https://api.miempresa.com/marketplace"
    When inicio sesión con correo "<correo>" y contraseña "<contraseña>"
    Then debería mostrarse un mensaje de error de login

    Examples:
      | correo            | contraseña |
      | test01@test.com   | Test1235   |
      | test02@test.com   | Test1236   |

  @MarketplaceF @TC-004
  Scenario Outline: Registro de usuario
    Given la API base de Marketplace es "https://api.miempresa.com/marketplace"
    When registro usuario con correo "<correo>" y contraseña "<contraseña>"
    Then debo visualizar "Account Created!"

    Examples:
      | correo            | contraseña |
      | test01@test.com   | Test1234   |
      | test02@test.com   | Test1234   |

  @MarketplaceF @TC-005
  Scenario Outline: Buscar productos
    Given la API base de Marketplace es "https://api.miempresa.com/marketplace"
    When busco el producto "<producto>"
    Then los resultados deben incluir "<producto>"

    Examples:
      | producto   |
      | laptop     |
      | bicicleta  |
      | celular    |

  @MarketplaceF @TC-006
  Scenario Outline: Persistencia de búsqueda
    Given la API base de Marketplace es "https://api.miempresa.com/marketplace"
    When busco el producto "<producto>"
    And refresco la búsqueda
    Then los resultados deben incluir "<producto>"

    Examples:
      | producto   |
      | laptop     |
      | bicicleta  |
      | celular    |

  @MarketplaceF @TC-007
  Scenario Outline: Filtrar productos por categoría
    Given la API base de Marketplace es "https://api.miempresa.com/marketplace"
    When busco productos en la categoría "<categoría>"
    Then los resultados deben pertenecer a la categoría "<categoría>"

    Examples:
      | categoría   |
      | Electrónica |
      | Ropa        |
      | Hogar       |

  @MarketplaceF @TC-008
  Scenario Outline: Ver detalle de un producto
    Given la API base de Marketplace es "https://api.miempresa.com/marketplace"
    When busco el producto "<producto>"
    And selecciono el primer resultado
    Then debería mostrar el detalle del producto con nombre, precio y vendedor

    Examples:
      | producto   |
      | bicicleta  |
      | laptop     |
      | celular    |

  @MarketplaceF @TC-009
  Scenario Outline: Agregar producto al carrito
    Given la API base de Marketplace es "https://api.miempresa.com/marketplace"
    When agrego el producto "<productoId>" al carrito
    Then el producto "<productoId>" debe estar en el carrito

    Examples:
      | productoId |
      | 101        |
      | 102        |
      | 103        |

  @MarketplaceF @TC-010
  Scenario Outline: Eliminar producto del carrito
    Given tengo un producto "<productoId>" en el carrito
    When elimino el producto "<productoId>"
    Then el carrito debería quedar vacío

    Examples:
      | productoId |
      | 101        |
      | 102        |
      | 103        |

  @MarketplaceF @TC-011
  Scenario Outline: Persistencia de carrito
    Given agrego el producto "<productoId>" al carrito
    When refresco el carrito
    Then el producto "<productoId>" debe seguir en el carrito

    Examples:
      | productoId |
      | 101        |
      | 102        |
      | 103        |

  @MarketplaceF @TC-012
  Scenario Outline: Inicio de Checkout
    Given tengo un producto "<productoId>" en el carrito
    When inicio el checkout
    Then debería mostrarse la pantalla de checkout

    Examples:
      | productoId |
      | 101        |
      | 102        |
      | 103        |

  @MarketplaceF @TC-013
  Scenario Outline: Validar campos obligatorios del checkout
    Given tengo un producto "<productoId>" en el carrito
    When inicio el checkout sin completar datos
    Then debería mostrar mensajes de error en los campos obligatorios

    Examples:
      | productoId |
      | 101        |
      | 102        |
      | 103        |

  @MarketplaceF @TC-014
  Scenario Outline: Flujo de contacto con vendedor
    Given busco el producto "<producto>"
    And selecciono el primer resultado
    When contacto al vendedor por Messenger
    Then debería poder enviar un mensaje al vendedor

    Examples:
      | producto   |
      | bicicleta  |
      | laptop     |
      | celular    |

