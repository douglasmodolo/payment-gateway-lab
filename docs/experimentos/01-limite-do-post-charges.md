# 01. Limite de vazão do `POST /charges`

**Data:** 2027-01-01  **Semana:** 1

- **Hipótese:** a API aguenta cerca de 1.000 req/s, e a memória acaba primeiro.
- **Como provoquei:** `k6 run --vus N --duration 30s k6/create-charge.js`, sem pausa entre as
  requisições, aumentando N de 1 a 200. API na máquina local, Postgres 19 no Docker Desktop,
  k6 na mesma máquina (Ryzen 5 5600G, 12 CPUs lógicas, 32 GB). Sem limite de CPU ou de memória
  configurado. Código do commit `5ee768b`.
- **O que aconteceu:** a vazão parou de subir perto de 2.700 req/s, entre 10 e 50 VUs. Dali em
  diante, dobrar os clientes só dobrou o tempo de resposta. Nenhuma requisição falhou.
- **Causa:** a CPU do computador chegou a 100%, dividida entre a API, o Postgres, o Docker e o
  próprio k6.
- **Correção:** pool de conexões de 10 para 20, com ganho de 10% a 12%. Alternativa descartada:
  `synchronous_commit = off`.
- **Limite que sobrou:** cerca de 3.000 req/s nesta máquina, com tudo rodando junto.

## Aumento da carga (pool de 10 conexões)

| VUs | req/s | mediana | p95 | p99 | erros |
|---|---|---|---|---|---|
| 1 (10s) | 326 | 2,59 ms | 5,27 ms | 6,89 ms | 0% |
| 10 | 2.502 | 3,76 ms | 4,94 ms | 7,88 ms | 0% |
| 50 | 2.714 | 17,30 ms | 28,15 ms | 38,28 ms | 0% |
| 100 | 2.703 | 34,67 ms | 62,17 ms | 86,30 ms | 0% |
| 200 | 2.779 | 69,38 ms | 124,29 ms | 155,74 ms | 0% |

## Suspeitas testadas

| Suspeita | Medição | Conclusão |
|---|---|---|
| Memória da API | no máximo 418 MB, de cerca de 7,8 GB disponíveis para a JVM | descartada |
| Pool de conexões | dobrar de 10 para 20 rendeu de 10% a 12%; se fosse o único limite, a vazão dobraria | contribui pouco |
| Espera do disco no commit | sem ela (`synchronous_commit = off`), 3.193 req/s, cerca de 5% a mais | contribui pouco |
| CPU total da máquina | 100% durante a carga | limite encontrado |

Uso de CPU por processo, em CPUs lógicas, com 50 VUs:

| Processo | CPUs |
|---|---|
| Máquina virtual do Docker (o Postgres usa cerca de 1,6) | 3,8 |
| API | 3,1 |
| `com.docker.backend` | 1,6 |
| k6 | 1,2 |

O restante é do sistema operacional e de outros programas. Olhando um processo de cada vez, todos
pareciam ter folga. O limite só apareceu na soma.

Essa última medição foi feita em uma rodada de 20 segundos, ainda com `synchronous_commit = off`.

## Referência (50 VUs, 30s)

| | Antes (pool 10) | Depois (pool 20), rodada 1 | Depois (pool 20), rodada 2 |
|---|---|---|---|
| req/s | 2.714 | 2.981 | 3.034 |
| p95 | 28,15 ms | 25,66 ms | 24,67 ms |
| p99 | 38,28 ms | 34,99 ms | 32,64 ms |
| erros | 0% | 0% | 0% |

Para repetir: reiniciar a API, descartar uma rodada de aquecimento
(`k6 run --vus 10 --duration 30s k6/create-charge.js`) e medir com
`k6 run --vus 50 --duration 30s k6/create-charge.js`.

## Limites da medição

- k6, API e banco dividem a mesma CPU. O número serve para comparar versões nesta máquina, não
  para prever a capacidade em outro ambiente.
- A configuração com 10 conexões foi medida uma vez com 50 VUs.

**Resumo (problema, causa, correção e trade-off):** a vazão do `POST /charges` para em cerca de
3.000 req/s porque a CPU da máquina se esgota. Aumentar o pool de 10 para 20 conexões rendeu cerca
de 10%. Desligar a espera do disco no commit renderia mais 5%, mas a API poderia responder 201 para
uma cobrança que se perde em uma queda de energia. Em um gateway de pagamentos, esse ganho não
compensa o risco, e a opção ficou desligada.
