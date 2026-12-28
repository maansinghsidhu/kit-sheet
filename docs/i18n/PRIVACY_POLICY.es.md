# Política de Privacidad — KitSheet

**Desarrollador:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Dirección:** 89 Queens Head Road, Birmingham, Reino Unido  
**Paquete:** `com.northfield.kitsheet`  
**Fecha de Vigencia:** 28 de diciembre de 2026

## 1. Almacenamiento Offline
KitSheet almacena tus inventarios de maletas Pelican, números de serie, tarifas base y órdenes de rodaje localmente en tu dispositivo mediante Android Room y DataStore. No se requiere cuenta ni inicio de sesión para usar las funciones principales.

## 2. Permiso de Cámara
`android.permission.CAMERA` se utiliza exclusivamente cuando abres el escáner de series y maletas para fotografiar etiquetas o contenidos. Las fotos nunca se suben a menos que actives explícitamente el análisis con Gemini AI en modo Pro.

## 3. Sincronización Cloud y Gemini AI (Pro)
Si decides iniciar sesión con Google en la configuración Pro, tus datos se autentican mediante Firebase Identity Platform (`kit-sheet-mjbgx`) y se sincronizan únicamente con tu registro de usuario privado en Cloud Firestore (`kit-sheet`). Al usar el extractor de briefs o auditoría de fotos por Gemini AI, los textos o imágenes enviados se procesan a través de Firebase AI Logic (`gemini-2.5-flash`) únicamente para devolver los datos estructurados.

## 4. Compras y Publicidad
Las suscripciones y desbloqueos vitalicios dentro de la app se procesan de forma segura a través de Google Play Billing. KitSheet contiene **cero SDKs de publicidad de terceros** y **cero rastreo de comportamiento**.

## 5. Contacto y Eliminación de Datos
Para solicitar la eliminación de registros sincronizados en la nube o realizar preguntas de privacidad, escribe a `maanindersinghsidhu@gmail.com`.
