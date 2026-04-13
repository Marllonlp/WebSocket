package org.example.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.example.dto.ClimaMessage;
import org.example.model.Cidade;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

@Service
public class OpenMeteoService {

    private final RestTemplate restTemplate = new RestTemplate();
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    public ClimaMessage consultarClima(Cidade cidade) {
        String url = """
                https://api.open-meteo.com/v1/forecast
                ?latitude={lat}
                &longitude={lon}
                &current=temperature_2m,weather_code
                &timezone=America/Sao_Paulo
                """.replace("\n", "");

        JsonNode response = restTemplate.getForObject(
                url,
                JsonNode.class,
                cidade.latitude(),
                cidade.longitude()
        );

        JsonNode current = Objects.requireNonNull(response).path("current");

        double temperatura = current.path("temperature_2m").asDouble();
        int weatherCode = current.path("weather_code").asInt();

        return new ClimaMessage(
                cidade.nome(),
                temperatura,
                traduzirWeatherCode(weatherCode),
                LocalTime.now().format(TIME_FORMATTER)
        );
    }

    private String traduzirWeatherCode(int code) {
        return switch (code) {
            case 0 -> "Céu limpo";
            case 1, 2, 3 -> "Parcialmente nublado";
            case 45, 48 -> "Neblina";
            case 51, 53, 55 -> "Garoa";
            case 56, 57 -> "Garoa congelante";
            case 61, 63, 65 -> "Chuva";
            case 66, 67 -> "Chuva congelante";
            case 71, 73, 75 -> "Neve";
            case 77 -> "Grãos de neve";
            case 80, 81, 82 -> "Pancadas de chuva";
            case 85, 86 -> "Pancadas de neve";
            case 95 -> "Trovoada";
            case 96, 99 -> "Trovoada com granizo";
            default -> "Condição indefinida";
        };
    }
}