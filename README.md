# Monitoramento de Temperatura em Tempo Real com WebSockets

Projeto desenvolvido para a disciplina de **Sistemas Distribuídos**, com o objetivo de demonstrar a comunicação em tempo real entre servidor e múltiplos clientes utilizando **WebSockets**, **STOMP** e **SockJS**.

O sistema realiza o monitoramento climático de cidades pré-definidas, consultando periodicamente a temperatura atual em uma API externa e enviando esses dados automaticamente para todos os clientes conectados.

---

## Objetivo

Implementar um sistema distribuído de monitoramento climático em tempo real utilizando o protocolo **STOMP sobre WebSockets**, permitindo que o servidor envie atualizações automáticas para múltiplos clientes sem a necessidade de polling.

---

## Tecnologias Utilizadas

- Java 17
- Spring Boot
- Spring WebSocket
- STOMP
- SockJS
- HTML
- CSS
- JavaScript
- API Open-Meteo

---

## Funcionalidades

- Comunicação em tempo real entre servidor e cliente
- Atualização automática a cada 5 segundos com `@Scheduled`
- Escolha aleatória de uma cidade a cada atualização
- Consulta da temperatura atual em uma API gratuita
- Envio das informações para um tópico WebSocket
- Dashboard web atualizado em tempo real
- Exibição do status da conexão
- Mudança de cor dos cards conforme a temperatura

---

## Estrutura do Projeto

```bash
monitoramento-climatico/
├── pom.xml
├── README.md
└── src/
    └── main/
        ├── java/
        │   └── com/exemplo/clima/
        │       ├── MonitoramentoClimaticoApplication.java
        │       ├── config/
        │       │   └── WebSocketConfig.java
        │       ├── dto/
        │       │   └── ClimaMessage.java
        │       ├── model/
        │       │   └── Cidade.java
        │       └── service/
        │           ├── ClimaScheduler.java
        │           └── OpenMeteoService.java
        └── resources/
            └── static/
                └── index.html
```

---

## Como Rodar o Projeto

```bash
git clone https://github.com/SEU-USUARIO/monitoramento-climatico.git
```

Acesse a pasta do projeto:

```bash
cd monitoramento-climatico
```

### Executando a aplicação

Rode o comando abaixo no terminal:

```bash
mvn spring-boot:run
```

Se tudo estiver configurado corretamente, o servidor será iniciado localmente.

### Acessando o sistema

Abra o navegador e acesse:

```text
http://localhost:8080
```

A página do dashboard será carregada e a conexão WebSocket será feita automaticamente.

---

## Fluxo de Mensagens

O sistema utiliza o modelo **publish/subscribe** com **STOMP sobre WebSockets**.

### 1. Inicialização do servidor

Ao iniciar a aplicação Spring Boot, o endpoint WebSocket é disponibilizado em:

```text
/ws-clima
```

Além disso, o broker simples do Spring é configurado para utilizar tópicos com o prefixo:

```text
/topic
```

### 2. Conexão do cliente

Quando o usuário abre a página no navegador, o JavaScript cria uma conexão com o endpoint `/ws-clima` utilizando **SockJS**.

Sobre essa conexão, o cliente utiliza o protocolo **STOMP** para se inscrever no tópico:

```text
/topic/clima
```

### 3. Agendamento automático

No backend existe um método anotado com:

```java
@Scheduled(fixedRate = 5000)
```

Isso significa que, a cada **5 segundos**, o Spring executa automaticamente a rotina de atualização climática.

### 4. Escolha aleatória da cidade

A cada execução do método agendado, o sistema escolhe aleatoriamente uma cidade entre 10 cidades pré-definidas.

Exemplos de cidades utilizadas:

- São Paulo
- Rio de Janeiro
- Curitiba
- Brasília
- Goiânia
- Vianópolis

### 5. Consulta da API de clima

Após escolher a cidade, o servidor consulta a API **Open-Meteo** para obter:

- temperatura atual
- código da condição climática

Depois disso, o código é convertido para uma descrição legível, como:

- Céu limpo
- Parcialmente nublado
- Chuva
- Trovoada

### 6. Montagem da mensagem

Com os dados obtidos, o servidor monta uma mensagem JSON com a seguinte estrutura:

```json
{
  "cidade": "Vianópolis",
  "temperatura": 28.5,
  "descricao": "Céu limpo",
  "horario": "18:25:13"
}
```

### 7. Envio para o tópico

Após montar a mensagem, o servidor faz o broadcast para o tópico:

```text
/topic/clima
```

Esse envio é realizado com `SimpMessagingTemplate`, permitindo que todos os clientes inscritos recebam os dados em tempo real.

### 8. Atualização da interface

Sempre que uma nova mensagem chega ao navegador, a interface:

- cria ou atualiza o card da cidade
- exibe a temperatura atual
- mostra a condição climática
- mostra o horário da atualização
- altera a cor do card de acordo com a temperatura

---

## Regras Visuais do Dashboard

Os cards mudam de cor conforme a temperatura recebida:

- **Azul**: temperatura baixa
- **Verde**: temperatura amena
- **Vermelho/Laranja**: temperatura alta

Isso facilita a visualização rápida das condições climáticas.

---

## Exemplo de Funcionamento

Fluxo resumido do sistema:

1. O cliente abre a página
2. O navegador conecta no endpoint WebSocket
3. O cliente se inscreve no tópico `/topic/clima`
4. O servidor, a cada 5 segundos:
   - escolhe uma cidade
   - consulta a API
   - monta o JSON
   - envia a mensagem para o tópico
5. Todos os clientes conectados recebem a atualização em tempo real

---

## Print da Aplicação Funcionando

![img.png](img.png)
---