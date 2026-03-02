# Sistema de Transferencia de Archivos UDP para LAN

## Descripción
Este proyecto implementa un sistema robusto de transferencia de archivos en una red de área local (LAN) utilizando el protocolo UDP. El sistema consta de un servidor intermediario que facilita la comunicación entre un cliente emisor y un cliente receptor, asegurando transferencias eficientes y seguras.

## Arquitectura (Principios SOLID)
- **UDPFileServer.java**: Punto de entrada que instancia `UdpServer`.
- **UdpServer**: Clase responsable de manejar conexiones UDP y transferencias (Single Responsibility).
- **UDPFileClientSender.java**: Punto de entrada que instancia `UdpSender`.
- **UdpSender**: Clase para enviar archivos (Open-Closed para extensiones futuras).
- **UDPFileClientReceiver.java**: Punto de entrada que instancia `UdpReceiver`.
- **UdpReceiver**: Clase para recibir archivos.
- **Logger.java**: Utilidad para logging (Dependency Inversion, inyectable).
- **Script de Pruebas (test.sh)**: Automatiza pruebas con archivos de diversos tamaños.

## Características Técnicas
- **Protocolo**: UDP estándar con fragmentación en paquetes de 4096 bytes.
- **Límite de Tamaño**: Soporta archivos hasta 65,535 bytes (límite teórico UDP).
- **Logs Avanzados**: Registra timestamps, IPs, puertos, tamaños, tiempos de transferencia y estados.
- **Manejo de Errores**: Excepciones capturadas para robustez.
- **Pruebas Automatizadas**: Verificación con archivos de 20 bytes a 1 MB.
- **Principios SOLID**: Código modular, extensible y mantenible.

## Requisitos
- Java 8 o superior.
- Sistema operativo con soporte para sockets UDP (Linux/Mac/Windows).

## Instalación y Ejecución
1. **Compilar**:
   ```
   javac *.java
   ```

2. **Ejecutar Servidor**:
   ```
   java UDPFileServer
   ```

3. **Ejecutar Receptor** (en terminal separada):
   ```
   java UDPFileClientReceiver <puerto>
   ```

4. **Ejecutar Emisor** (en terminal separada):
   ```
   java UDPFileClientSender
   ```
   Ingresar IPs, puertos y ruta del archivo.

5. **Pruebas Automatizadas**:
   ```
   ./test.sh
   ```

## Logs y Monitoreo
Los logs se almacenan en `server_log.txt` con formato:
```
YYYY-MM-DD HH:MM:SS | Mensaje detallado con IPs, tamaños y tiempos.
```
Ejemplo:
```
2026-03-02 00:12:59 | Recibiendo archivo 'test.txt' para reenviar a localhost:9999 (de /127.0.0.1:54809)
2026-03-02 00:12:59 | Archivo reenviado correctamente a cliente B. Tiempo total: 16 ms
```

## Evaluación de Rendimiento
Pruebas con archivos de diferentes tamaños muestran transferencias eficientes:
- Pequeño (20 bytes): ~16 ms
- Medio (100 KB): ~3 ms
- Grande (1 MB): ~15 ms
- Máximo UDP (65 KB): ~1 ms

## Consideraciones de Seguridad
- Comunicación en LAN; no implementa encriptación.
- Validación de encabezados para prevenir errores.
- Manejo de excepciones para evitar crashes.

## Contribución
Proyecto educativo para la Actividad 2 de Sistemas en Red. Código abierto para fines académicos.

## Licencia
Este proyecto es de uso educativo y no tiene licencia específica.