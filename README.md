# RangoJá — Plataforma de Pedidos e Delivery

Projeto desenvolvido para a disciplina **55PPR - Padrões de Projeto** (Engenharia de Software — UDESC CEAVI), ministrada pelo Prof. Ivens Diego Müller.

## Integrantes

- Lucas Marschner Franke
- [Nome completo do segundo integrante]

## Sobre o Projeto

Núcleo de domínio em **Java puro (17+)** para a plataforma fictícia de delivery local **RangoJá** (Alto Vale do Itajaí / Ibirama), focado na aplicação prática e cumulativa dos padrões de projeto GoF sem uso de frameworks ou bibliotecas externas.

Todo o código-fonte segue o padrão em **inglês** (conforme alinhamento prévio com o professor), enquanto a documentação e a interação de console são mantidas em português. Valores monetários utilizam `java.math.BigDecimal`.

## Status Atual

- **Etapa 0 (Concluída):** estrutura base do projeto, esqueleto executável e esboço do modelo de domínio (`docs/domain-model-initial.md`).
- **Entrega 1 (Em desenvolvimento):** cadastro de restaurantes/cardápio, criação de pedidos, Singleton (configurações e geração de IDs), Factory Method (canais de venda) e Abstract Factory (provedores de pagamento).

## Como Compilar e Executar

### Pelo IntelliJ IDEA
1. Abra a pasta raiz do repositório no IntelliJ IDEA com JDK 17 ou superior configurado.
2. Garanta que a pasta `src/` esteja marcada como **Sources Root**.
3. Execute a classe `br.udesc.ceavi.ppr.rangoja.Main`.

### Pela Linha de Comando
Na raiz do projeto:

```bash
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out br.udesc.ceavi.ppr.rangoja.Main