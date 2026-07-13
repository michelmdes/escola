package dojo.escola.external;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ViaCepClientTest {

    private HttpServer server;
    private int port;
    private String lastPath;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/", exchange -> {
            lastPath = exchange.getRequestURI().getPath();
            byte[] body = """
                    {"cep":"01310-100","logradouro":"Av. Paulista","complemento":"","bairro":"Bela Vista","localidade":"São Paulo","uf":"SP"}
                    """.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        port = server.getAddress().getPort();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void buscaEnderecoPorCep() {
        ViaCepClient client = new ViaCepClient(
                java.net.http.HttpClient.newHttpClient(), "http://localhost:" + port, new ObjectMapper());
        Optional<ViaCepClient.Endereco> endereco = client.buscarPorCep("01310-100");

        assertTrue(endereco.isPresent());
        assertEquals("Av. Paulista", endereco.get().logradouro());
        assertEquals("São Paulo", endereco.get().localidade());
        assertTrue(lastPath.contains("01310100"));
    }

    @Test
    void rejeitaCepInvalido() {
        ViaCepClient client = new ViaCepClient(
                java.net.http.HttpClient.newHttpClient(), "http://localhost:" + port, new ObjectMapper());
        assertThrows(IllegalArgumentException.class, () -> client.buscarPorCep("123"));
    }
}
