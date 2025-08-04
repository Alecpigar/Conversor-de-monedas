package conection;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Optional;

public class PrincipalConBusqueda {

    private static final HttpClient client = HttpClient.newHttpClient();

    public static Optional<String> fetchData(String url){
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        try{
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if(response.statusCode() == 200){
                return Optional.of(response.body());
            } else {
                System.out.println("Error en la respuesta HTTP:  "+response.statusCode());
                return Optional.empty();
            }
        }catch (IOException | InterruptedException e){
            System.out.println("Error al conectar: "+e.getMessage());
            return Optional.empty();
        }
    }
}
