package es.iescamas.socket;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Servidor TCP que atiende clientes mediante un hilo por conexión.
 * Sirve HTML básico y un favicon desde src/main/resources/favicon.ico
 */
public class HiloPorClienteServidor implements Runnable {
	
	private final long startTime = System.currentTimeMillis();

    /** Puerto donde escucha el servidor. */
    protected int serverPort = 9001;

    /** Socket servidor. */
    protected ServerSocket serversocket = null;

    /** Flag de parada. */
    protected boolean isStopped;

    /** Referencia al hilo que ejecuta run(). */
    protected Thread runningThread = null;

    public HiloPorClienteServidor(int serverPort) {
        this.serverPort = serverPort;
    }

    @Override
    public void run() {
        synchronized (this) {
            this.runningThread = Thread.currentThread();
        }

        openServerSocket();

        while (!isStopped()) {
            try {
                Socket clientSocket = this.serversocket.accept();

                new Thread(() -> {
                    try {
                        processClientRequest(clientSocket);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }, "client-" + clientSocket.getPort()).start();

            } catch (IOException e) {
                if (isStopped()) {
                    System.out.println("Server stopped.");
                    return;
                }
                throw new RuntimeException("Error accepting client connection", e);
            }
        }

        System.out.println("Server Stopped");
    }

    /**
     * Procesa la conexión de un cliente.
     */
    private void processClientRequest(Socket clientSocket) throws IOException {
        try (clientSocket;
             InputStream in = clientSocket.getInputStream();
             BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.US_ASCII));
             OutputStream out = clientSocket.getOutputStream()) {

            // 1) Leer la primera línea: "GET /ruta HTTP/1.1"
            String requestLine = br.readLine();
            if (requestLine == null || requestLine.isBlank()) return;

            String path = "/";
            if (requestLine.startsWith("GET ")) {
                int start = 4;
                int end = requestLine.indexOf(' ', start);
                if (end > start) 
                	path = requestLine.substring(start, end);
            }

            // 2) Favicon: servir el fichero real desde resources y salir
            if ("/favicon.ico".equals(path)) {
                serveFavicon(out);
                return;
            }

            // 3) Datos del cliente
            String clientIp = clientSocket.getInetAddress().getHostAddress();
            int clientPort = clientSocket.getPort(); // puerto remoto del cliente
            String remote = clientSocket.getRemoteSocketAddress().toString(); // /IP:PUERTO

            long time = System.currentTimeMillis();
            String fecha = new SimpleDateFormat("dd/MM/yy HH:mm:ss").format(new Date(time));
            
            
            
            //modificacion1(calculo de hora uptime
            
         
            long uptimeMillis = System.currentTimeMillis() - startTime;
            long seconds = (uptimeMillis / 1000) % 60;
            long minutes = (uptimeMillis / (1000 * 60)) % 60;
            String uptimeFormat = String.format("%d min, %d seg", minutes, seconds);
            String horaInicio = new SimpleDateFormat("HH:mm:ss").format(new Date(startTime));
            
            
            //modificacion nombre 
            
            String mensajeSaludo = "Servidor OK"; 
            if (path.startsWith("/nombre/")) {
                // lo que hay después de "/nombre/"
                String nombreExtraido = path.substring(8);
                
                
                if (!nombreExtraido.isEmpty()) {
                    mensajeSaludo = "Hola " + nombreExtraido;
                }
            }
            

//            String body = "<html>"
//                    + "<head>"
//                    + "<link rel='icon' href='/favicon.ico'>"
//                    + "<title>Programación de Servicios y Procesos</title>"
//                    +"<style>"
//                    + "  body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background: #f0f2f5; color: #333; display: flex; justify-content: center; padding-top: 50px; }"
//                    + "  .card { background: white; padding: 2rem; border-radius: 12px; box-shadow: 0 4px 15px rgba(0,0,0,0.1); width: 400px; }"
//                    + "  h1 { color: #2563eb; border-bottom: 2px solid #e5e7eb; padding-bottom: 10px; }"
//                    + "  .info-tag { font-weight: bold; color: #4b5563; }"
//                    + "  .stats { background: #eff6ff; padding: 10px; border-radius: 8px; margin-top: 15px; font-size: 0.9em; }"
//                    + "  a { color: #2563eb; text-decoration: none; font-weight: bold; }"
//                    + "  a:hover { text-decoration: underline; }"
//                    + "</style>"
//                    + "</head>"
//                    + "<body style='background-color: coral;'>"
//                    + "<h3 style='color:blue;'>Servidor OK</h3>"
//                    + "<h1 style='color:blue;'>" + mensajeSaludo + "</h1>"
//                    + "<p>Path: " + path + "</p>"
//                    + "<p>Server: " + fecha + "</p>"
//                    + "<p>Hilo: " + Thread.currentThread().getName() + "</p>"
//                    + "<p>Cliente IP: " + clientIp + "</p>"
//                    + "<p>Cliente puerto: " + clientPort + "</p>"
//                    + "<p>Remote: " + remote + "</p>"
//                   
//                	+ "    <p><span class='info-tag'>Ruta actual:</span> <code>" + path + "</code></p>"
//                	+ "    <div class='stats'>"
//                	+ "      <p><b>⚙️ Datos del Servidor:</b></p>"
//                	+ "      <p>Puerto Local: " + serversocket.getLocalPort() + "</p>"
//                	+ "      <p>Hora Inicio: " + horaInicio + "</p>"
//                	+ "      <p>Uptime: " + uptimeFormat + "</p>"
//                	+ "    </div>"
//                    + "</body></html>";
            
         // Mejora2 HTML bien estructurado y con estilos aplicados
            String body = "<html>"
                + "<head>"
                + "  <meta charset='UTF-8'>"
                + "  <link rel='icon' href='/favicon.ico'>"
                + "  <title>Servidor PSP - Panel de Control</title>"
                + "  <style>"
                
                + "    body { font-family: 'Segoe UI', sans-serif; background: #f0f2f5; margin: 0; display: flex; justify-content: center; align-items: center; min-height: 100vh; }"
             
                + "    .card { background: white; padding: 2.5rem; border-radius: 16px; box-shadow: 0 10px 25px rgba(0,0,0,0.1); width: 450px; text-align: left; }"
                + "    h1 { color: #2563eb; margin: 0 0 1rem 0; font-size: 1.8rem; border-bottom: 2px solid #f0f2f5; padding-bottom: 10px; }"
                + "    h3 { color: #10b981; margin: 0; font-size: 0.9rem; text-transform: uppercase; letter-spacing: 1px; }"
                + "    p { margin: 8px 0; color: #4b5563; font-size: 0.95rem; }"
                + "    code { background: #e5e7eb; padding: 2px 6px; border-radius: 4px; font-family: monospace; color: #1e40af; }"
               
                + "    .stats { background: #eff6ff; padding: 15px; border-radius: 12px; margin-top: 20px; border: 1px solid #dbeafe; }"
                + "    .info-tag { font-weight: bold; color: #1e3a8a; display: inline-block; width: 110px; }"
                + "    .footer { margin-top: 20px; text-align: center; font-size: 0.8rem; color: #9ca3af; }"
                + "    a { color: #2563eb; text-decoration: none; font-weight: bold; }"
                + "    a:hover { text-decoration: underline; }"
                + "  </style>"
                + "</head>"
                + "<body>"
                + "  <div class='card'>"
                + "    <h3>Servidor Online ✅</h3>"
                + "    <h1>" + mensajeSaludo + "</h1>"
                
                + "    <p><span class='info-tag'>📍 Ruta:</span> <code>" + path + "</code></p>"
                + "    <p><span class='info-tag'>🧵 Hilo:</span> " + Thread.currentThread().getName() + "</p>"
                + "    <p><span class='info-tag'>🌐 Cliente IP:</span> " + clientIp + "</p>"
                + "    <p><span class='info-tag'>🔌 Puerto:</span> " + clientPort + "</p>"

                + "    <div class='stats'>"
                + "      <p style='margin-bottom: 10px;'><b>⚙️ Estado del Sistema</b></p>"
                + "      <p><span class='info-tag'>Puerto Local:</span> " + serversocket.getLocalPort() + "</p>"
                + "      <p><span class='info-tag'>Inicio:</span> " + horaInicio + "</p>"
                + "      <p><span class='info-tag'>Uptime:</span> " + uptimeFormat + "</p>"
                + "    </div>"
                
                + "    <div class='footer'>"
                + "      <p><a href='/'>🏠 Volver al inicio</a></p>"
                + "      <p>Programación de Servicios y Procesos</p>"
                + "    </div>"
                + "  </div>"
                + "</body></html>";

            byte[] bodyBytes = body.getBytes(StandardCharsets.UTF_8);

            String headers =
                    "HTTP/1.1 200 OK\r\n" +
                    "Content-Type: text/html; charset=UTF-8\r\n" +
                    "Content-Length: " + bodyBytes.length + "\r\n" +
                    "Connection: close\r\n" +
                    "\r\n";

            out.write(headers.getBytes(StandardCharsets.US_ASCII));
            out.write(bodyBytes);
            out.flush();

            // Log: ignorar favicon (ya se devuelve arriba) y registrar petición normal
            System.out.println("[" + Thread.currentThread().getName() + "] " + requestLine);
            System.out.println("[" + Thread.currentThread().getName() + "] Cliente: " + remote);
            System.out.println("[" + Thread.currentThread().getName() + "] Petición procesada: " + fecha);
        }
    }

    /**
     * Sirve el favicon real desde el classpath: src/main/resources/favicon.ico
     */
    private void serveFavicon(OutputStream out) throws IOException {
        try (InputStream iconStream = HiloPorClienteServidor.class.getResourceAsStream("/favicon.ico")) {

            if (iconStream == null) {
                out.write(("HTTP/1.1 404 Not Found\r\nConnection: close\r\n\r\n")
                        .getBytes(StandardCharsets.US_ASCII));
                out.flush();
                return;
            }

            byte[] iconBytes = iconStream.readAllBytes();

            String headers =
                    "HTTP/1.1 200 OK\r\n" +
                    "Content-Type: image/x-icon\r\n" +
                    "Content-Length: " + iconBytes.length + "\r\n" +
                    "Connection: close\r\n" +
                    "\r\n";

            out.write(headers.getBytes(StandardCharsets.US_ASCII));
            out.write(iconBytes);
            out.flush();
        }
    }

    private synchronized boolean isStopped() {
        return isStopped;
    }

    private void openServerSocket() {
        try {
            this.serversocket = new ServerSocket(this.serverPort);
        } catch (IOException ex) {
            throw new RuntimeException("Cannot open port " + serverPort, ex);
        }
    }

    public synchronized void stop() {
        this.isStopped = true;
        try {
            if (this.serversocket != null) {
                this.serversocket.close();
            }
        } catch (IOException e) {
            System.err.println(e);
        }
    }
}
