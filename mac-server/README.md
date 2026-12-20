# Servidor privado Mac
En Terminal: `ollama pull llama3.2:3b`. Abre Ollama o ejecuta `ollama serve` si no está activo.
Obtén la IP Wi-Fi con `ipconfig getifaddr en0` (si no aparece, consulta ajustes de red).
Desde esta carpeta ejecuta `python3 server.py IP_DE_TU_MAC`.
En JARVIS introduce la URL y el token:huella que muestra Terminal. Ambos equipos deben estar en la misma red. No abras puertos del router ni compartas el token. Mantén Mac encendido. Ctrl+C detiene el servidor.
El servidor usa únicamente Ollama local y un modelo fijo. No incluye modelos en el teléfono ni respaldo cloud. La pantalla autorizada viaja cifrada al Mac. El certificado se verifica por huella.
