# 17.44 alpha — VISION & OFFICE READER

- OCR local con modelo latino empaquetado ML Kit 16.0.1, selección explícita de imagen sin permiso general de archivos. Límite 12 MiB comprimidos, 3 MP decodificados, orientación EXIF; se aplaza con política DEFER. No se transmite la imagen ni su texto a un proveedor conversacional automáticamente. ML Kit es un SDK externo (no se afirma que sus modelos sean de código abierto); consultar sus términos y avisos de privacidad.
- Lectura textual XLSX y PPTX con límites de tamaño y número de entradas ZIP, rechazo de DTD y entidades externas, sin evaluar fórmulas ni cargar enlaces externos. Excel muestra referencias de celdas y valores guardados; no interpreta estilos, gráficos, fechas formateadas ni nombres de hojas. PowerPoint muestra texto, no imágenes, notas ni elementos gráficos. El orden es el de números de partes internas, no necesariamente el orden de presentación/hojas del usuario.
- Diálogos privados y transferencia manual de textos de hasta 6000 caracteres al campo de conversación. Una operación de lectura a la vez por actividad. No es un aislamiento completo frente a archivos hostiles.
- Pruebas JVM para límites de imagen y lector OOXML; ampliación del smoke test Android para leer archivos generados y OCR sobre una imagen sintética. AndroidX habilitado.
- Referencia OCR: https://developers.google.com/ml-kit/vision/text-recognition/v2/android
- No contiene pesos de LLM Android ni APK. No se ha ejecutado el smoke test Android ni resuelto dependencias Gradle en el entorno actual.

- Revisión local de permisos declarados por aplicaciones visibles en el lanzador, con enlaces a ajustes del sistema; no detecta malware ni evalúa uso real de permisos. Sin QUERY_ALL_PACKAGES.
