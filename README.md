# RED CEREBRO 2000 — Native 17 alpha
Proyecto Android independiente de V15. Java, Android 8+ (API 26).
Órdenes: `Jarvis, abre Cámara`; `manda SMS a Ana: Hola`.
SMS abre borrador, no envía directamente. Compartir video abre selector, no publica automáticamente. Voz depende del reconocedor instalado y puede usar internet. No incluye LLM, automatización de pantalla ni creación de video. No solicita accesibilidad ni permisos de envío directo.
Compilar con JDK 17, SDK 35 y Gradle 8.9: `gradle :app:assembleDebug`. Workflow GitHub Actions incluido, no ejecutado aquí. APK debug no es versión final.
El ZIP anterior se conserva en legacy/ como referencia, no se integra en la app nativa.

## V17.1
Prototipo de control de pantalla por accesibilidad, limitado a la aplicación elegida. Activar servicio en Ajustes y usar botón de control. Cada acción requiere selección y autorización. No incluye modelo IA ni autonomía. No compilado ni probado en Android. Las ventanas de diálogo pueden impedir recuperar la ventana objetivo; requiere prueba física. Cuatro comprobaciones Java de política ejecutadas con -ea.

## 17.2
IA externa compatible con Chat Completions HTTPS: configurar URL completa, modelo y clave en cada consulta. Las etiquetas de pantalla y el objetivo se transmiten únicamente al autorizar consulta; pueden contener datos privados. No usar en pantallas sensibles. No hay proveedor incluido ni garantía de gratuidad. Cada acción propuesta requiere confirmación; no hay bucle autónomo. La respuesta done no prueba éxito. Se vuelve a observar antes de ejecutar. Detener invalida respuestas pendientes, pero no interrumpe la solicitud HTTPS ya enviada. Pruebas Java de Decision: 7 comprobaciones. Integración Android y proveedor no probados; APK no compilado.

## 17.4 — ciclo asistido
Una autorización de consulta conserva objetivo y credenciales en memoria durante el ciclo. Tras cada acción confirmada y aceptada, se observa nuevamente la aplicación y se solicita otra decisión. Máximo 20 acciones por sesión; detener invalida respuestas pendientes. El modelo recibe la última acción aceptada, no una prueba de éxito. No hay ejecución autónoma sin confirmación. No se ha compilado Android ni probado Ollama real.

## 17.5 Mobile
Gemini/Groq chat via HTTPS, manual provider selection, voice button executes recognized commands, local time/date. API keys in memory only. Use a free account without billing; app cannot verify account billing or model pricing. xAI blocked. No cloud screen control, wake word, automatic fallback or Android build validation yet. Mac agent retained.

## 17.6
Configura Gemini y Groq por separado; el último es preferido. Respaldo ante HTTP 429/408/5xx o conexión/timeout. El historial temporal de tres turnos se comparte con el proveedor activo; no introduzcas datos privados. Bórralo desde el botón. Temporizadores mediante Reloj, con confirmación. Sin verificación de facturación ni pruebas Android. No incluye escucha permanente.

## 17.7
Gemini, Groq, OpenRouter y Mistral. Solo cuentas sin facturación, confirmación manual; la lista de modelos no certifica precios ni consulta el estado de facturación. OpenRouter restringido a rutas gratuitas. Configura claves propias, no compartas datos sensibles. Desactivar APIs impide nuevas consultas, no cancela una solicitud en curso. Sin APK ni pruebas de red. Modelos pueden retirarse.

## 17.8
Control móvil: configura una cuenta gratuita, habilita accesibilidad, elige aplicación y pulsa IA móvil · objetivo. Autoriza compartir etiquetas visibles con los proveedores configurados; confirma cada acción. No uses pantallas sensibles. Las etiquetas de campos editables se sustituyen parcialmente, pero otros textos pueden contener datos privados.
Límite local compartido de 30 solicitudes por proveedor por día UTC, en memoria (se reinicia al cerrar proceso); pausa de una hora tras HTTP 429. No garantiza ausencia de cargos si la cuenta tiene facturación. Alarmas: «Jarvis, pon una alarma a las 07:30». Nota privada local única, reemplazable, no cifrada adicionalmente y no enviada automáticamente a IA. Desactivar APIs impide nuevas consultas, no cancela una solicitud ya enviada.
Compilación Android pendiente; workflow de GitHub Actions incluido, no ejecutado. No incluye modelo neuronal offline ni escucha permanente.

## V17.44 — Vision & Office Reader
Ver `CHANGELOG-17.44.md` para capacidades, límites y estado de verificación. OCR de imágenes y lectura de XLSX/PPTX están en Productividad. El modelo OCR se resuelve al compilar, no es un LLM.
