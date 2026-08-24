# Framework--servicios

## Mock local para Cucumber + RestAssured

1. Levantar el mock en una terminal separada:
   - PowerShell: `./gradlew mockApi`
   - o directamente: `node src/mock-api/server.js`
2. En otra terminal, correr las pruebas:
   - `./gradlew test --no-daemon`

Para ejecutar solo Marketplace o AudioMusica, usa un filtro de tags:
- Marketplace: `./gradlew test --no-daemon -Dcucumber.filter.tags="@MarketplaceF"`
- AudioMusica: `./gradlew test --no-daemon -Dcucumber.filter.tags="@AudioMusica"`

Nota: el proyecto actual ejecuta todas las features bajo `src/test/resources/features`, por lo que también puede incluir escenarios no relacionados con Marketplace/AudioMusica.

### Endpoints mockados
- `GET /`
- `GET /search?query=<texto>`
- `POST /auth/login`
- `POST /auth/register`
- `POST /login`
- `POST /register`
- `GET /users`
- `GET /users/:id`
- `POST /users`
- `DELETE /users/:id`
- `PUT /users/:id`
- `GET /cart`
- `POST /cart/add`
- `DELETE /cart/remove/:id`
- `PUT /cart/update`
- `POST /checkout/start`
- `POST /checkout/email`
- `POST /messenger/contact`

### Nota de contrato
- El escenario de AudioMusica para validación de correo en checkout tiene una aserción contradictoria: espera `200` y luego `400` sobre la misma respuesta. El mock devuelve `400` cuando el correo es inválido.
