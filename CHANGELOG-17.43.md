# 17.43-alpha — NEXUS Productivity & Verification

## Implementado
- Agenda local cifrada: agregar, completar, reabrir y eliminar hasta 100 tareas. Sin sincronización ni recordatorios propios. El calendario externo permite preparar citas y guardarlas manualmente.
- PowerPoint editable: plantilla 16:9, encabezado, paginación automática de hasta 60 diapositivas. Exporta texto de la última respuesta, no genera imágenes ni diseña contenido por sí solo.
- Lectura local de TXT/CSV UTF-8 y texto principal DOCX. Límites de tamaño, validación de codificación y rechazo de DTD/entidades externas. Vista privada; no se transmite automáticamente.
- El campo de entrada acepta la transferencia voluntaria de archivos de hasta 6000 caracteres. La selección de motor sigue bajo control del usuario.
- Las exportaciones exitosas ya no sustituyen la última respuesta exportable.
- Nuevo grupo de herramientas Agenda personal.
- Flujo GitHub Actions: compila APK y APK de pruebas, ejecuta pruebas Java y servidor, prepara emulador API 35 e instala ambos APK; prueba interfaz matemática, cifrado, lectura DOCX y exportación PPTX antes de publicar el artefacto.
- Plantilla de presentación creada para este proyecto usando python-pptx (MIT, https://github.com/scanny/python-pptx). No es dependencia de Android.

## Verificación ejecutada
- 36 clases de pruebas Java: todas correctas.
- 4 pruebas Python del servidor privado: correctas.
- Presentación Java de tres diapositivas abierta con python-pptx; comprobados texto, caracteres especiales y paginación.
- Sintaxis shell de test-android-smoke.sh verificada.
- Gradle, SDK Android, adb y emulador no disponibles en el entorno de esta revisión. El flujo GitHub Actions y las pruebas Android fueron escritos, pero no ejecutados. No se generó APK.
- No se ha medido consumo, rendimiento ni compatibilidad del Moto G24. La lectura DOCX extrae texto del cuerpo (no tablas con estructura, imágenes, encabezados ni OCR); PPTX no ha sido renderizado en PowerPoint. Los límites de importación pueden excluir documentos grandes.
- El modelo generativo integrado en Android, OCR, investigación automática, automatización general y multimedia continúan pendientes.

## Compilación
El workflow se ejecuta al subir el proyecto a un repositorio GitHub con Actions habilitado (las cuotas del plan pueden aplicar) o mediante workflow_dispatch. El artefacto de depuración solo se publica si se completan los pasos correctamente. No se ha subido el proyecto a ningún repositorio ni activado servicio externo.
