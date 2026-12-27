# Política de Privacidad de EquityTaper

**Fecha de Vigencia:** 27 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contacto:** maanindersinghsidhu@gmail.com

## 1. Arquitectura de Privacidad Central (Offline-First)
EquityTaper está diseñada como una **herramienta offline-first de amortización hipotecaria, reducción de principal y punto de equilibrio de refinanciamiento**. Los cálculos financieros centrales, calendarios de amortización, recortes globales, proyecciones de eliminación de PMI, exportaciones CSV e informes PDF personalizados se ejecutan **100% localmente en su dispositivo**.

- **No** requerimos creación de cuentas ni credenciales bancarias para usar EquityTaper.
- Todos los perfiles hipotecarios, eventos de principal global y escenarios de refinanciamiento se almacenan de manera privada en su dispositivo dentro de una base de datos local cifrada Room y preferencias de Jetpack DataStore.
- La copia de seguridad automática no cifrada de Android excluye su base de datos de hipotecas Room local.

## 2. Funciones Opcionales en la Nube y Servicios de Terceros
Las solicitudes de red ocurren **únicamente** cuando usted invoca explícitamente una función en línea opcional:

1. **Sincronización Opcional Multidispositivo en la Nube (Pro):** Si elige iniciar sesión con Google Credential Manager (Google Sign-In) y pulsa **Sincronizar Cloud**, EquityTaper se autentica a través de un inquilino aislado de Firebase Identity Platform (equity-taper-56ejh) y almacena su documento JSON de hipoteca cifrado y enfocado al usuario dentro de nuestra base de datos Cloud Firestore nombrada (equity-taper). Solo su cuenta autenticada puede leer o eliminar sus registros aislados por inquilino.
2. **Analizador Opcional Gemini 2.5 Flash Closing Disclosure (Pro):** Si pulsa **Extraer Términos** o **Elegir Foto**, el texto o la imagen seleccionada se transmite a través de TLS mediante Firebase AI Logic al modelo Gemini 2.5 Flash de Google exclusivamente para analizar cifras estructuradas de principal, APR, depósito en garantía (escrow), PMI, originación y costos de cierre de regreso a su dispositivo.
3. **Google Play Billing:** Las suscripciones dentro de la aplicación (equitytaper_pro_monthly, equitytaper_pro_yearly) y el desbloqueo de por vida (equitytaper_pro_lifetime) se procesan estrictamente mediante Google Play Billing. Northfield Software LTD nunca recibe ni almacena los detalles de su tarjeta de pago.

## 3. Cero Anuncios y Cero Rastreo Comportamental
EquityTaper contiene **cero SDKs de publicidad de terceros**, cero identificadores de rastreo multi-aplicación y cero recolectores de telemetría ocultos.

## 4. Exportación, Retención y Eliminación de Datos
- **Exportación:** Puede exportar sus calendarios de amortización a CSV/PDF o respaldar su espacio de trabajo en JSON local en cualquier momento.
- **Eliminación:** Eliminar un préstamo localmente borra su calendario y cotizaciones de refinanciamiento de inmediato. Desinstalar EquityTaper borra todos los datos locales de Room y DataStore. Para solicitar la eliminación de registros de Sincronización Cloud opcionales, envíe un correo a maanindersinghsidhu@gmail.com.

## 5. Contáctenos
Si tiene preguntas sobre privacidad, contacte a **Northfield Software LTD**, 89 Queens Head Road, Birmingham, UK, en maanindersinghsidhu@gmail.com.
