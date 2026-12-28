# Plano: mini gateway de pagamentos

O lojista cria uma cobrança. Um provedor simulado confirma o pagamento depois. O lojista é
avisado e pode consultar ou estornar.

**Stack:** Java, Spring Boot, Maven, PostgreSQL, Flyway, Kafka, Redis, Docker, LocalStack
(S3 e SQS), Terraform, k6, Prometheus e Grafana.

**Ritmo:** cerca de 3h30 por semana. "Semana" é um bloco de trabalho: se não couber, ela
continua na seguinte. Se atrasar muito, corte as semanas 11 e 12 antes das outras.

## Antes da semana 1

Nesta ordem:

1. ~~Curso "Spring Boot 3: desenvolva uma API Rest em Java" (Alura, 10h).~~ Concluído.
2. ~~Curso "Spring Boot 3: aplique boas práticas e proteja uma API Rest" (Alura, 12h), só as
   seções "Boas práticas na API" e "Lidando com erros".~~ Concluído. O restante fica para a
   semana 10.
3. Curso "Docker na prática para Backend Java" (Alura, 8h), só as seções "Docker para
   Desenvolvimento" e "Orquestração com Docker Compose". Termina com um `compose.yaml` neste
   repo que sobe o Postgres e mantém os dados depois de remover o container.

A conta grátis do LocalStack só é necessária na semana 4. O token fica no `.env`, nunca no Git.

---

## Fase 1: encostar em tudo, do jeito simples

### Semana 1. Criar e consultar cobrança
- **Fazer:** `POST /charges` e `GET /charges/{id}`, com Postgres no Docker e Flyway.
  Dinheiro em centavos ou `BigDecimal`, com a escolha justificada. Erro do cliente nunca vira 500.
- **Quebrar:** aumentar a carga com k6 até a API não aguentar.
- **Pronto quando:** você tem um número de referência (req/s, p95 e p99) e sabe repeti-lo.
- **Explicar:** o que acontece entre a requisição chegar e a resposta sair?

### Semana 2. Testes, CI e métricas
- **Fazer:** testes de unidade e com Testcontainers; GitHub Actions; Prometheus e Grafana.
- **Quebrar:** `GET /charges` sem paginação, muitas linhas e a JVM com `-Xmx256m`, até dar
  `OutOfMemoryError`. Depois, paginar.
- **Pronto quando:** PR com teste quebrado não entra, e você viu a memória subir no gráfico.
- **Explicar:** teste de unidade ou de integração, quando usar cada um?

### Semana 3. O provedor confirma
- **Fazer:** um provedor simulado, em outro processo, com duas partes: um endpoint HTTP que
  registra a cobrança e um evento no Kafka que confirma o pagamento. A API consome o evento.
  O provedor fica atrás de uma interface, para o domínio não depender dele.
- **Quebrar:** parar o consumidor, gerar 1.000 pagamentos e religar.
- **Pronto quando:** você sabe dizer de onde ele voltou a ler, e por quê.
- **Explicar:** tópico, partição, offset e grupo de consumidores.

### Semana 4. Serviços da AWS com LocalStack
- **Fazer:** comprovante no S3; fila SQS para avisar o lojista por webhook; bucket e fila
  criados com Terraform.
- **Quebrar:** derrubar o LocalStack no meio de um pagamento.
- **Pronto quando:** a cobrança é confirmada mesmo sem S3, e um comando recria os recursos.
- **Explicar:** por que Kafka em um lugar e SQS no outro?

---

## Fase 2: quebrar e consertar

### Semana 5. A cobrança enviada duas vezes
- **Quebrar:** enviar a mesma cobrança 50 vezes, em sequência e em paralelo.
- **Fazer:** idempotência na criação.
- **Pronto quando:** existe uma cobrança só, e todas as respostas são coerentes.
- **Explicar:** o que acontece se a segunda requisição chegar com a primeira em andamento?

### Semana 6. Estornos simultâneos
- **Fazer:** estorno total e parcial.
- **Quebrar:** 100 estornos ao mesmo tempo na mesma cobrança.
- **Pronto quando:** um teste mostra o estorno a mais antes da correção e passa sempre
  depois. Você comparou lock pessimista e otimista com números.
- **Explicar:** níveis de isolamento, lost update e deadlock.

### Semana 7. Evento perdido e evento repetido
- **Quebrar:** matar a API entre salvar e publicar; matar o consumidor antes do commit do offset.
- **Fazer:** outbox e consumidor idempotente.
- **Pronto quando:** depois de 20 quedas forçadas, nenhum evento se perde nem tem efeito duplo.
- **Explicar:** por que "exatamente uma vez" é difícil?

### Semana 8. Mensagem que sempre falha
- **Quebrar:** publicar uma mensagem inválida e ver o que acontece com as outras.
- **Fazer:** retentativa com espera crescente, DLQ e reprocessamento. Assinar o webhook (HMAC).
- **Pronto quando:** a mensagem ruim não trava as outras, e o lojista valida a origem do aviso.
- **Explicar:** quando tentar de novo e quando desistir?

### Semana 9. Provedor lento
- **Quebrar:** provedor respondendo em 2s, chamado dentro da transação. Com 10 conexões no
  pool, a conta dá 10 / 2 = 5 req/s. Confirmar com k6. Usar Toxiproxy para queda de rede.
- **Fazer:** tirar a chamada da transação; timeout, retentativa e circuit breaker.
- **Pronto quando:** com o provedor lento, a consulta de cobrança continua rápida.
- **Explicar:** por que a API travou com a CPU quase parada?

### Semana 10. Um lojista não vê dados do outro
- **Quebrar:** trocar o id na URL e acessar a cobrança de outro lojista; rajada de requisições.
- **Fazer:** Spring Security com JWT, checagem de dono e limite de requisições com Redis.
- **Pronto quando:** testes de ataque recebem 401, 403 ou 404, e 429, conforme o caso.
- **Explicar:** autenticação ou autorização? O que um JWT garante, e o que não garante?

---

## Fase 3: volume e documentação

### Semana 11. Cinco milhões de cobranças
- **Quebrar:** consultar por lojista e período sem índice; ir para uma página muito distante.
- **Fazer:** ler o `EXPLAIN ANALYZE`, criar o índice certo, paginar por cursor, cache no Redis.
- **Pronto quando:** você tem o p99 antes e depois de cada mudança, isoladamente.
- **Explicar:** quando um índice atrapalha? Quando o cache mostra dado velho?

### Semana 12. Documentar o sistema
- **Fazer:** README em inglês com diagrama, como rodar e os 3 melhores experimentos com
  números. Resumir 3 experimentos: problema, medição, correção e trade-off.
- **Pronto quando:** outra pessoa clona e roda com um comando, e o README explica a
  arquitetura e os limites medidos.

---

## Depois, se fizer sentido

1. Kubernetes local (kind): duas réplicas, matar uma durante o teste de carga.
2. Um deploy na AWS real, com alarme de orçamento, apagado no mesmo dia.
3. Um agente de IA que investiga pagamentos suspeitos.

## Conteúdos

Regra: ver só o necessário para a semana, no máximo um terço do tempo dela, e ir para o código.
Ninguém precisa terminar um curso.

### Cursos

| Quando | Assunto | Curso | Como fazer |
|---|---|---|---|
| Antes da 1 | Spring Boot | Alura, Spring Boot 3: desenvolva uma API Rest em Java | Concluído |
| Antes da 1 | Spring Boot | Alura, Spring Boot 3: aplique boas práticas e proteja uma API Rest | Concluído ("Boas práticas na API" e "Lidando com erros") |
| Antes da 1 | Docker | Alura, Docker na prática para Backend Java | "Docker para Desenvolvimento" e "Orquestração com Docker Compose" |
| Se precisar | Docker | Alura, Docker: criando e gerenciando containers | Só "Persistindo dados", se volume não ficar claro |
| 2 | Testes | Alura, testes de integração em Java (JUnit 5, Mockito, Testcontainers) | Só as aulas de JUnit e Testcontainers |
| 2 | Métricas | Alura, Observabilidade: coletando métricas de uma aplicação com Prometheus | Instrumentação e PromQL básico |
| 2 | Grafana | Alura, Monitoramento com Prometheus, Grafana e Alertmanager | Só a parte de painéis |
| 3 | Kafka | Udemy, Apache Kafka for Beginners, Stephane Maarek | Teoria, produtor e consumidor |
| 4 | Terraform | Alura, Terraform: provisionando infraestrutura na nuvem | Provider, resource, plan, apply e state |
| 10 | Segurança | Alura, Spring Boot 3: aplique boas práticas e proteja uma API Rest | Spring Security, JSON Web Token e Controle de acesso |
| 12 | Docker | Alura, Docker na prática para Backend Java | "Build e Teste com Docker", para rodar a API em container |

### Sem curso: documentação e prática

| Quando | Assunto | Onde |
|---|---|---|
| 1 | k6 | Documentação oficial |
| 2 | GitHub Actions | Guia oficial de build Java com Maven |
| 4 | S3 e SQS | Documentação do LocalStack e do AWS SDK para Java |
| 9 | Circuit breaker | Documentação do Resilience4j |
| 10 | Redis | Documentação oficial |
| 11 | Índices | use-the-index-luke.com (grátis) |

### Leitura

| Quando | Assunto | Onde |
|---|---|---|
| Um item por semana | Java | *Effective Java*, Joshua Bloch |
| 5 | Pagamentos | newsletter.pragmaticengineer.com/p/designing-a-payment-system |
| 6 | Transações | *Designing Data-Intensive Applications*, cap. 7 (1ª ed.) |
| 9 | Falhas em produção | *Release It!*, Michael Nygard, caps. 4 e 5 |

YouTube para dúvidas pontuais: Michelli Brito e Giuliana Bezerra.
