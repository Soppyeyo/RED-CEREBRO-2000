# 17.31 — Inteligencia privada LAN
Chat generativo mediante Ollama en ordenador propio, separado del endpoint de control. HTTPS con huella SHA-256 y token. Sin respaldo nube automático en modo LAN. Historial LAN separado, credenciales volátiles. No es inferencia en Android ni funciona sin conexión LAN. No se ha probado la integración Android ni Ollama real.
## Uso
En el ordenador con Ollama instalado: `ollama pull llama3.2:3b`, iniciar Ollama y ejecutar `python3 mac-server/server.py IP_PRIVADA`. En Android abrir Herramientas > Conectar inteligencia privada. Usar la URL mostrada sustituyendo `/v1/chat/completions` por `/v1/jarvis/chat` y copiar token:huella por un canal seguro. No exponer el puerto a internet. El servidor y el cliente deben actualizarse juntos.
## Pruebas
24 suites Java existentes y 4 pruebas Python de validación. No son pruebas de transporte TLS ni de inferencia.
