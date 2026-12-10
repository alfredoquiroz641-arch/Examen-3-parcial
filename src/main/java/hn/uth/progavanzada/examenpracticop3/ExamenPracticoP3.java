/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package hn.uth.progavanzada.examenpracticop3;

/**
 *
 * @author Usuario
 */

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class ExamenPracticoP3 {

    private static final String BASE_URL = "https://jsonplaceholder.typicode.com";

    public static void main(String[] args) {
        int ultimoDigitoCuenta = 6; 
        int N = ultimoDigitoCuenta + 1;
        String nombreEstudiante = "Alfredo Quiroz"; 

        HttpClient client = HttpClient.newHttpClient();
        ObjectMapper mapper = new ObjectMapper();
        List<Post> posts = List.of();

        try {
            // 1. Consumir JSON (GET /posts?userId=N)
            HttpRequest getRequest = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/posts?userId=" + N))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> getResponse = client.send(
                    getRequest,
                    HttpResponse.BodyHandlers.ofString()
            );

            System.out.println("GET /posts?userId=" + N + " -> " + getResponse.statusCode());

            if (getResponse.statusCode() == 200) {
                posts = mapper.readValue(
                        getResponse.body(),
                        new TypeReference<List<Post>>() {}
                );
                System.out.println("Posts recibidos: " + posts.size());
                for (Post p : posts) {
                    System.out.println("  ID: " + p.getId() + " | Titulo: " + p.getTitle());
                }
            } else {
                System.out.println("Respuesta no exitosa en GET: " + getResponse.statusCode());
            }

            // 2. Procesar con streams y lambdas
            Optional<Post> postMasLargo = posts.stream()
                    .filter(p -> p.getTitle() != null)
                    .max(Comparator.comparingInt(p -> p.getTitle().length()));

            String tituloMasLargo = postMasLargo
                    .map(Post::getTitle)
                    .orElse("Sin resultados");
            System.out.println("Titulo mas largo: " + tituloMasLargo);

            long cantidadBodyMayor150 = posts.stream()
                    .filter(p -> p.getBody() != null && p.getBody().length() > 150)
                    .count();
            System.out.println("Posts con body de mas de 150 caracteres: " + cantidadBodyMayor150);

            // 3. Exponer JSON (POST /posts) y guardar archivo
            Post nuevoPost = new Post(
                    N,
                    0,
                    "Examen P3 - " + nombreEstudiante,
                    "Envio de prueba del examen practico de Programacion Avanzada."
            );

            String jsonEnviado = mapper.writeValueAsString(nuevoPost);
            System.out.println("JSON enviado: " + jsonEnviado);

            HttpRequest postRequest = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/posts"))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonEnviado))
                    .build();

            HttpResponse<String> postResponse = client.send(
                    postRequest,
                    HttpResponse.BodyHandlers.ofString()
            );

            System.out.println("POST /posts -> " + postResponse.statusCode());
            if (postResponse.statusCode() == 201) {
                Post creado = mapper.readValue(postResponse.body(), Post.class);
                System.out.println("ID asignado: " + creado.getId());
            } else {
                System.out.println("No se creo el recurso. Codigo: " + postResponse.statusCode());
            }

            String nombreArchivo = "posts-usuario-" + N + ".json";
            File archivoJson = new File(nombreArchivo);
            mapper.writerWithDefaultPrettyPrinter().writeValue(archivoJson, posts);
            System.out.println("Archivo generado: " + archivoJson.getAbsolutePath());

            // 4. Manejo de errores (GET /posts/9999 -> 404)
            HttpRequest errorRequest = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/posts/9999"))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> errorResponse = client.send(
                    errorRequest,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (errorResponse.statusCode() == 404) {
                System.out.println("GET /posts/9999 -> 404 | El post no existe");
            } else {
                System.out.println("GET /posts/9999 -> " + errorResponse.statusCode());
            }

        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            System.out.println("Error durante la comunicacion o procesamiento: " + e.getMessage());
        }
    }
}