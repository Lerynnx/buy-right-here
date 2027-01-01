# React + TypeScript + Vite

## Ejecutar con Docker

Desde la raíz del proyecto:

```bash
docker compose up --build
```

La aplicación estará disponible en `http://localhost:3000`. El frontend sirve `/api`
mediante Nginx hacia el contenedor `api-gateway`, mientras que Keycloak sigue siendo
accesible desde el navegador en `http://localhost:8081`.

Para desarrollo local, `pnpm dev` mantiene el mismo contrato: Vite proxifica `/api`
hacia `http://localhost:8080`.

## Checkout

El desplegable del carrito usa la API protegida del `cart-service`: `GET /api/cart`,
`POST /api/cart/items`, `PUT /api/cart/items/{productId}`, `DELETE
/api/cart/items/{productId}` y `DELETE /api/cart`. Cada petición requiere el token de
Keycloak. Las cantidades se guardan por sujeto del token en Redis con TTL deslizante de
30 días por defecto; los datos de producto se consultan de nuevo al mostrar el carrito.
Los carritos anónimos no están habilitados.

El botón **Process order** sigue preparando el resumen y los datos de entrega; **Checkout**
queda pendiente de la implementación de `order-service` y no vacía el carrito.
Los datos de contacto y dirección se leen de los atributos del perfil de Keycloak incluidos
en el token. Al pulsar el avatar o el nombre del usuario se abre la sección **Personal info**
de la consola de cuenta de Keycloak, donde se pueden editar nombre, email, teléfono y dirección.
Keycloak no ofrece edición ni almacenamiento de foto de perfil de forma nativa.

El export del realm define el perfil editable y los mappers del cliente `frontend`. Para realms
ya existentes, la importación inicial no aplica cambios: configura los atributos de usuario en
`Realm Settings > User Profile` y añade los mappers al cliente `frontend` desde la consola de
administración. Los cambios al perfil se reflejarán en un token nuevo.

This template provides a minimal setup to get React working in Vite with HMR and some Oxlint rules.

Currently, two official plugins are available:

- [@vitejs/plugin-react](https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react) uses [Oxc](https://oxc.rs)
- [@vitejs/plugin-react-swc](https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react-swc) uses [SWC](https://swc.rs/)

## React Compiler

The React Compiler is not enabled on this template because of its impact on dev & build performances. To add it, see [this documentation](https://react.dev/learn/react-compiler/installation).

## Expanding the Oxlint configuration

If you are developing a production application, we recommend enabling type-aware lint rules by installing `oxlint-tsgolint` and editing `.oxlintrc.json`:

```json
{
  "$schema": "./node_modules/oxlint/configuration_schema.json",
  "plugins": ["react", "typescript", "oxc"],
  "options": {
    "typeAware": true
  },
  "rules": {
    "react/rules-of-hooks": "error",
    "react/only-export-components": ["warn", { "allowConstantExport": true }]
  }
}
```

See the [Oxlint rules documentation](https://oxc.rs/docs/guide/usage/linter/rules) for the full list of rules and categories.
