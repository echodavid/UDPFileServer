#!/bin/bash

# Script para compilar y probar el sistema de transferencia de archivos UDP

echo "Limpiando archivos previos..."
rm -f server_log.txt test_*.txt

echo "Creando archivos de prueba de diferentes tamaños..."
echo "Contenido pequeño." > test_small.txt
dd if=/dev/zero of=test_medium.txt bs=1k count=100 2>/dev/null  # 100KB
dd if=/dev/zero of=test_large.txt bs=1M count=1 2>/dev/null   # 1MB
dd if=/dev/zero of=test_max_udp.txt bs=1 count=65535 2>/dev/null  # 65535 bytes (límite UDP)

echo "Compilando archivos Java..."
javac *.java
if [ $? -ne 0 ]; then
    echo "Error en compilación. Abortando."
    exit 1
fi
echo "Compilación exitosa."

echo "Iniciando servidor UDP..."
java UDPFileServer &
SERVER_PID=$!
sleep 1

echo "Iniciando cliente receptor en puerto 9999..."
java UDPFileClientReceiver 9999 &
RECEIVER_PID=$!
sleep 1

echo "Probando transferencia con archivos de diferentes tamaños..."
for file in test_small.txt test_medium.txt test_large.txt test_max_udp.txt; do
    echo "Enviando $file..."
    cat "$file" | head -c 50  # Mostrar primeros 50 chars
    echo -e "localhost\n9876\nlocalhost\n9999\n$file" | java UDPFileClientSender
    sleep 3  # Esperar a que se complete
    if [ -f "$file" ]; then
        echo "Archivo $file recibido correctamente."
    else
        echo "Error: $file no recibido."
    fi
done

echo "Deteniendo procesos..."
kill $SERVER_PID
kill $RECEIVER_PID

echo "Verificando recepción de archivos..."
for file in test_small.txt test_medium.txt test_large.txt test_max_udp.txt; do
    if [ -f "$file" ]; then
        size=$(stat -f%z "$file" 2>/dev/null || stat -c%s "$file" 2>/dev/null)
        echo "Archivo $file recibido correctamente ($size bytes)."
    else
        echo "Error: $file no recibido."
    fi
done

echo "Verificando logs del servidor..."
if [ -f "server_log.txt" ]; then
    echo "Logs del servidor:"
    cat server_log.txt
else
    echo "No se encontraron logs."
fi

echo "Prueba completada."