# EquityTaper

**EquityTaper** es una herramienta de grado profesional para la amortización de hipotecas, recortes bisemanales y análisis de punto de equilibrio de refinanciamiento, desarrollada por **Northfield Software LTD**.

## Resumen

EquityTaper está diseñada para propietarios de viviendas que desean recortar años de su calendario de amortización hipotecaria, modelar recortes de capital globales (lump-sum), rastrear la eliminación de PMI y calcular puntos exactos de equilibrio de refinanciamiento; todo de manera local con privacidad completa y sin necesidad de credenciales bancarias.

## Características Principales

- **Motor de Amortización al Centavo Exacto**: Modelado preciso de calendarios de amortización BigDecimal para hipotecas de tasa fija y ajustable.
- **Simulador Bisemanal y Global**: Modele reducciones bisemanales y abonos extraordinarios a principal con recortes de pagos opcionales para ver telemetría inmediata de meses y ahorros de intereses.
- **Eliminación Automática de PMI**: Seguimiento y notificación automática de umbrales del 78% y 80% LTV para la eliminación del Seguro Hipotecario Privado.
- **Analizador NPV de Punto de Equilibrio de Refinanciamiento**: Calcule horizontes reales de punto de equilibrio de valor presente neto considerando costos de cierre, puntos de descuento y nuevas APR.
- **Analizador de Documentos Gemini 2.5 Flash**: Análisis asistido por IA de estimaciones de préstamos (Loan Estimates) y divulgaciones de cierre directamente en entradas de amortización estructuradas.
- **Widgets y Accesos Directos Glance**: Widgets de pantalla de inicio y accesos directos para acceso instantáneo a calculadoras de amortización.
- **Privacidad Primero**: Ejecución 100% offline con cero inicio de sesión obligatorio y sincronización segura opcional multidispositivo mediante Firebase.
- **Sin Anuncios**: Experiencia de herramientas prosumer limpia y sin distracciones.

## Tabla de Características

| Característica | Nivel Gratuito | Nivel Pro |
| :--- | :---: | :---: |
| Amortización al Centavo Exacto y Calculadora Bisemanal | ✅ | ✅ |
| Gráfica de Curva Dual Principal vs. Interés | ✅ | ✅ |
| Recorte Global y Estimador PMI para Préstamo Único | ✅ | ✅ |
| Exportación CSV de Amortización Mensual a 30 Años | ✅ | ✅ |
| Analizador Gemini 2.5 Flash Loan Estimate & Closing Disclosure | ❌ | ✅ |
| Sincronización Segura en la Nube Multidispositivo (Firebase Auth + Firestore) | ❌ | ✅ |
| Matriz de Refinanciamiento Multilicitador y Punto de Equilibrio de Puntos | ❌ | ✅ |
| Exportación de Calendario PDF con Marca de Cliente/Corredor | ❌ | ✅ |

## Política de Privacidad

Para detalles sobre la recolección de datos y privacidad, consulte la [Política de Privacidad](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#equity-taper).

## Instrucciones de Compilación

Para compilar el APK de depuración localmente:

`ash
./gradlew assembleDebug
`

## Licencia

Copyright © 2026 Northfield Software LTD. Licenciado bajo la Licencia Apache-2.0.
