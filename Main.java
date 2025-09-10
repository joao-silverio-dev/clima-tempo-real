import org.json.JSONObject;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);
        System.out.println("Digite a cidade à pesquisar: ");

        String cidade = scan.nextLine();
        try {
            String dadosClimaticos = getDadosClimaticos(cidade);
            imprimirDadosClimaticos(dadosClimaticos);

            if (dadosClimaticos.contains("\"code\":1006")) {
                System.out.println("Localização não encontrada");
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

    }

    public static String getDadosClimaticos(String cidade) throws Exception {
        String apiKey = Files.readString(Paths.get("apiKey.txt")).trim();

        String formataNomeCidade = URLEncoder.encode(cidade, StandardCharsets.UTF_8);
        String apiUrl = "http://api.weatherapi.com/v1/current.json?key=" + apiKey + "&q=" + formataNomeCidade;
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(apiUrl)).build();

        HttpClient client = HttpClient.newHttpClient();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        return response.body();
    }

    public static void imprimirDadosClimaticos(String dados) {
        JSONObject dadosJson = new JSONObject(dados);
        JSONObject metInfo = dadosJson.getJSONObject("current");
        StringBuilder stb = new StringBuilder();

        stb.append("Cidade: " + dadosJson.getJSONObject("location").getString("name") + "\n");
        stb.append("País: " + dadosJson.getJSONObject("location").getString("country") + "\n");
        stb.append("Temperatura: " + dadosJson.getJSONObject("current").getDouble("temp_c") + "\n");
        stb.append("Condição: " + dadosJson.getJSONObject("current").getJSONObject("condition").getString("text"));
        System.out.println(stb);
    }

}
