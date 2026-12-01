# Finanzas Valixk

App familiar de Hugo y Valeria. Los datos viven en la cuenta de Claude (misma base de datos para todos los celulares), por eso **todos los celulares ven la misma información** si abren el app con la misma cuenta de Claude.

## 1. Subir a GitHub
1. Crea un repositorio nuevo (privado está bien).
2. Sube TODO el contenido de esta carpeta (incluida la carpeta oculta `.github`).
3. En el repo: **Settings → Pages → Source: GitHub Actions**.
4. Pestaña **Actions**: espera que corran "Compilar APK" y "Publicar página de instalación".

## 2. Android
- En **Actions → Compilar APK** abre la última corrida y baja `FinanzasSMS-apk`; instala `app-debug.apk` (permite "fuentes desconocidas").
- Trae el ícono del app y el botón para jalar SMS de G&T y BAC.
- Al abrir, entra con el código por correo de tu cuenta de Claude (no con Google).

## 3. iPhone
Apple no permite instalar apps fuera de la tienda sin cuenta de desarrollador, así que en iPhone se instala como acceso directo con ícono:
1. En Safari abre `https://TU-USUARIO.github.io/NOMBRE-DEL-REPO/`
2. Botón compartir → **Agregar a pantalla de inicio**.
3. Abre el ícono y entra con tu cuenta de Claude. (El iPhone no puede leer SMS; allí se pegan los mensajes en el app.)

## Sincronizar con otro celular
Abre el app en el otro celular e inicia sesión con la misma cuenta de Claude, o con la de Valeria si el artefacto está compartido con ella. No hay que copiar nada.

Ícono original: `icono-1024.png`.

## Copia del app
`copia-del-app/index.html` es una copia de respaldo del app (la versión en vivo se abre desde el enlace de Claude, así que siempre está actualizada).
