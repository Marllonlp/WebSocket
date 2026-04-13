package org.example.service;

import org.example.dto.ClimaMessage;
import org.example.model.Cidade;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class ClimaScheduler {

    private static final Logger logger = LoggerFactory.getLogger(ClimaScheduler.class);

    private final OpenMeteoService openMeteoService;
    private final SimpMessagingTemplate messagingTemplate;

    public ClimaScheduler(OpenMeteoService openMeteoService,
                          SimpMessagingTemplate messagingTemplate) {
        this.openMeteoService = openMeteoService;
        this.messagingTemplate = messagingTemplate;
    }

    private final List<Cidade> cidades = List.of(
            new Cidade("São Paulo", -23.5505, -46.6333),
            new Cidade("Rio de Janeiro", -22.9068, -43.1729),
            new Cidade("Belo Horizonte", -19.9167, -43.9345),
            new Cidade("Curitiba", -25.4284, -49.2733),
            new Cidade("Porto Alegre", -30.0346, -51.2177),
            new Cidade("Salvador", -12.9777, -38.5016),
            new Cidade("Recife", -8.0476, -34.8770),
            new Cidade("Brasília", -15.7939, -47.8828),
            new Cidade("Goiânia", -16.6864, -49.2643),
            new Cidade("Vianópolis", -16.7447, -48.5153)
    );

    @Scheduled(fixedRate = 5000)
    public void enviarClima() {
        try {
            Cidade cidade = cidades.get(ThreadLocalRandom.current().nextInt(cidades.size()));
            ClimaMessage clima = openMeteoService.consultarClima(cidade);

            messagingTemplate.convertAndSend("/topic/clima", clima);

            logger.info("Enviado para /topic/clima -> {}", clima);
        } catch (Exception e) {
            logger.error("Erro ao consultar/enviar clima", e);
        }
    }
}