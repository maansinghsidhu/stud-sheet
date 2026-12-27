# Política de Privacidad — StudSheet (`com.northfield.studsheet`)

**Fecha de vigencia:** 27 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Dirección:** 89 Queens Head Road, Birmingham, Reino Unido  
**URL de la política en línea:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stud-sheet

## 1. Operación Offline Local First
StudSheet funciona 100% offline por defecto. Todos los cómputos de placas de pladur, huecos, cálculos de estructura, libros de precios unitarios y historiales de obras se almacenan localmente en su dispositivo en Room SQLite y Android DataStore. No requerimos registro de cuenta y StudSheet no incluye SDKs de publicidad ni rastreadores de análisis de terceros.

## 2. Inicio de Sesión Opcional con Google y Sincronización en la Nube (Pro)
Si decide iniciar sesión mediante Google Credential Manager para sincronizar proyectos entre dispositivos, StudSheet se autentica utilizando Firebase Identity Platform (inquilino `stud-sheet-wo23f`) y almacena únicamente sus registros de metadatos sincronizados bajo su ruta privada `users/{uid}` en Cloud Firestore (`stud-sheet`). Puede cerrar sesión en cualquier momento, manteniendo sus datos locales intactos.

## 3. Extracción Opcional de Planos y Fotos de Paredes con IA (Pro)
Cuando selecciona un plano o una foto de pared estructurada mediante el selector de fotos de Android sin permisos (`PickVisualMedia`), StudSheet envía únicamente esa imagen seleccionada a Firebase AI Logic (`gemini-2.5-flash`) para extraer las dimensiones de las habitaciones y los huecos. StudSheet no solicita permisos amplios de `READ_MEDIA_IMAGES` o `CÁMARA`.

## 4. Facturación de Google Play
Las suscripciones dentro de la aplicación y las compras únicas de por vida se procesan exclusivamente a través de Google Play Billing. Northfield Software LTD nunca recibe ni almacena los datos de su tarjeta de pago.

## 5. Contacto y Eliminación de Datos
Para solicitar la eliminación de datos sincronizados en la nube o realizar consultas de privacidad, comuníquese a `maanindersinghsidhu@gmail.com`.
