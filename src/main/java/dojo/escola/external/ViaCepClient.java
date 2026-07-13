package dojo.escola.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Optional;

@Component
public class ViaCepClient {

    private final HttpClient httpClient;
    private final String baseUrl;
    private final ObjectMapper objectMapper;

    @Autowired
    public ViaCepClient(ObjectMapper objectMapper) {
        this(HttpClient.newHttpClient(), "https://viacep.com.br/ws", objectMapper);
    }

    public ViaCepClient(HttpClient httpClient, String baseUrl, ObjectMapper objectMapper) {
        this.httpClient = httpClient;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.objectMapper = objectMapper;
    }

    public Optional<Endereco> buscarPorCep(String cep) {
        String cepNormalizado = cep.replaceAll("\\D", "");
        if (cepNormalizado.length() != 8) {
            throw new IllegalArgumentException("CEP deve conter 8 dígitos");
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/" + cepNormalizado + "/json/"))
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                return Optional.empty();
            }
            Endereco endereco = objectMapper.readValue(response.body(), Endereco.class);
            if (endereco == null || endereco.erro()) {
                return Optional.empty();
            }
            return Optional.of(endereco);
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Falha ao consultar CEP", e);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Endereco(
            String cep,
            String logradouro,
            String complemento,
            String bairro,
            String localidade,
            String uf,
            @JsonProperty("erro") boolean erro
    ) {
    }
}
