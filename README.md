# Orange Retro Tab

Paquete retro en **una sola app ligera** para Galaxy Tab 4 7.0 **SM-T230NU, Android 4.4.2 (API 19)**.
Sin cuentas, sin Play Store, sin ROMs ni BIOS.

Incluye: gestor de archivos (copiar/mover/renombrar/borrar/buscar, Descargas, Bluetooth, microSD, instalar APK), navegador ligero con **bloqueador de anuncios/rastreadores por dominio**, favoritos y buscador; lector .txt/.md con tamaño de letra; música MP3/OGG/WAV/M4A; fotos; notas con exportar; juegos propios (serpiente, rompebloques, invasores, memoria, 2048 mini) y Arcade Lite propio.

Créditos: zakponeck · vargvikernes05@gmail.com

Límites honestos: el motor web de Android 4.4 es viejo; sitios simples sí, banco/correo/redes pesadas/YouTube moderno no. No metas cuentas importantes en Android 4.4.

Ver `GUIA.md` para pasar el APK por Bluetooth o microSD sin gestor de archivos.

## v1.1.0 — Navegador más completo
Pestañas ligeras (hasta 5, guardar dirección sin cargar todas), historial reciente con borrado, favoritos borrables con presión larga, descargas a Download con aviso, modo lectura (extrae texto, A-/A+, guardar en Descargas), buscar en página, barra de progreso y detener, página de inicio fijable, sitios ligeros (Wikipedia, buscador, Wikcionario, Gutenberg, BBC Mundo), imágenes sí/no para ahorrar datos, JavaScript sí/no, vista móvil/escritorio, tamaño de letra, copiar/compartir enlace, abrir en otro navegador, limpiar caché/cookies, y certificados no confiables se detienen por seguridad. Misma firma que v1.0.0: instala encima y conserva datos.

## v1.2.0 — Navegador bonito en vertical + certificados modernos
Rediseño del navegador para tableta vertical: barra de dirección visible arriba, página justo debajo, herramientas en secciones con botones grandes en 2 columnas sin texto cortado, menú lateral más angosto en vertical. Certificados: Android 4.4 trae raíces viejas y rechazaba sitios buenos; ahora la app incluye raíces modernas (121 autoridades) y valida cadena + nombre del sitio antes de dejar pasar una página. Certificado falso, vencido o de otro sitio sigue detenido. Sin cuentas. Misma firma: instala encima y conserva favoritos/notas.

## v1.3.0 — Navegador a pantalla completa + carga en blanco corregida
El navegador ahora se abre a pantalla completa: sin menú lateral ni título, barra compacta arriba (atrás, dirección, Ir, recargar, menú ☰, salir), pestañas y la página ocupando todo el resto. Todas las herramientas (modo lectura, favoritos, historial, sitios ligeros, ajustes, buscar en página, copiar/compartir, limpiar caché) viven en el botón ☰. Botón atrás del sistema navega o sale del navegador. Carga: buscador cambiado a DuckDuckGo Lite (el HTML pesado llegaba en blanco en Android 4.4), WebView fuera del scroll que lo dejaba blanco, capa de software para GPU vieja, y si una página llega en blanco o no carga, se muestra pantalla propia con Reintentar / Buscador ligero / Wikipedia en vez de blanco vacío. Misma firma: instala encima y conserva favoritos/notas.

## v1.4.0 — Aviso de actualización encontrada
Al abrir la app se comprueba sola en GitHub Releases (máximo cada 6 horas) y también hay botón «Buscar actualización» en Inicio y Créditos. Si hay versión nueva aparece «🍊 Actualización encontrada» con las notas y botón Descargar: el APK se baja dentro de la app a Download usando las raíces TLS modernas (Android 4.4 no se bloquea por certificados viejos), con barra de progreso, y al terminar se abre el instalador. Sin cuenta y sin Play Store. Misma firma: instala encima y conserva favoritos/notas.

## v1.5.0 — Lector propio para Wikipedia y buscador
Wikipedia y DuckDuckGo llegaban en blanco en el motor web viejo de Android 4.4. Ahora esos sitios (y Wikcionario, Gutenberg, BBC) se abren con el **lector propio**: la app descarga la página ella misma con TLS moderno y raíces incluidas, y la muestra como texto limpio a pantalla completa, sin anuncios, con título, tamaño de letra A-/A+, favorito y enlaces tocables al final. Buscar palabras en la barra usa DuckDuckGo Lite por el lector propio. Si una página normal llega en blanco, se reintenta sola con el lector propio. Botón atrás vuelve a la página anterior del lector. Sin cuentas. Misma firma: instala encima y conserva favoritos/notas.

## v1.7.0 — Pulido sin romper Android 4.4
Archivos: copiar/pegar ya no sobrescribe en silencio ni borra el original si la copia falla (temporal + verificación de tamaño + renombrado), renombrar/crear carpeta avisa si el nombre ya existe y los nombres con `/` o `..` se rechazan. Actualización: el APK se baja a un temporal, se verifica el tamaño exacto y solo entonces pasa a Download (una descarga cortada ya no deja un APK parcial que el instalador rechaza); el asset se acepta solo si es `Orange-Retro-Tab-*.apk` del repo oficial. Juegos: el bucle se detiene al salir (antes seguía corriendo y gastando batería). Notas se guardan solas al salir de la app y el tamaño de letra del lector se recuerda. Listas con tope (400 archivos, 60 fotos) para no colgar la tableta, música sigue sola a la siguiente canción. Misma firma: instala encima y conserva favoritos/notas. Fuera de la página Orange, como siempre.

## v1.6.0 — Buscador corregido: handshake TLS en Android 4.4
DuckDuckGo cortaba la conexión en la tableta (`SSLProtocolException: handshake aborted ... sslv3 alert handshake failure`): el lector ofrecía todos los cifrados viejos de Android 4.4 (RC4, DES, MD5…) junto con TLS 1.0/1.1 y el nombre del sitio (SNI) se perdía, así que el servidor moderno rechazaba el saludo. Ahora el lector abre su propio socket TLS: **TLS 1.2 solo, cifrados modernos (ECDHE/DHE + AES-GCM/CBC), SNI correcto y certificado verificado contra las raíces incluidas**; si TLS 1.2 fallara, reintenta una vez permitiendo TLS 1.1. Si DuckDuckGo falla o pone reto anti-bot, la búsqueda pasa sola a **Mojeek** y, si también falla, a **Wikipedia**. Sin cuentas. Misma firma: instala encima y conserva favoritos/notas.
