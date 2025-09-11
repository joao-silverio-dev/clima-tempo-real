import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Scanner;

import org.json.JSONObject;

public class Main {
    public static void main(String[] args) {
        Scanner consoleRead = new Scanner(System.in);
        System.out.print("Digite a cidade que deseja pesquisar: ");
        String cidade = consoleRead.nextLine();

        try {
            System.out.println(retornaDadosClima(getDadosClima(cidade)));
        } catch (Exception _) {
            System.out.println("Não foi possível encontrar essa cidade");
        }

        consoleRead.close();
    }

    public static String getDadosClima(String cidade) throws Exception {
        String apiKey = Files.readString(Paths.get("apiKey.txt"));

        String formataCidade = URLEncoder.encode(cidade, StandardCharsets.UTF_8);
        String apiURL = "http://api.weatherapi.com/v1/current.json?key=" + apiKey + "&q=" + formataCidade;

        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(apiURL)).build();

        HttpClient client = HttpClient.newHttpClient();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        return response.body();
    }

    public static String retornaDadosClima(String dados) {
        StringBuilder stb = new StringBuilder();
        JSONObject dadosJson = new JSONObject(dados);
        String[] dadoStrings = new String[] {
                "Cidade: ",
                "Temperatura: ",
                "Condição: "
        };

        String[] dadosJsonStrings = new String[] {
                dadosJson.getJSONObject("location").getString("name"),
                Double.toString(dadosJson.getJSONObject("current").getDouble("temp_c")),
                dadosJson.getJSONObject("current").getJSONObject("condition").getString("text")
        };

        for (int i = 0; i < 3; i++) {
            stb.append(dadoStrings[i] + dadosJsonStrings[i] + "\n");
        }

        return stb.toString();
    }
}