# Desafio DSMovie RestAssured

Desafio da Devsuperior: implementar os testes de API do projeto **DSMovie** utilizando **RestAssured**.

## Sobre o projeto DSMovie

DSMovie é um sistema de filmes e avaliações:

- A **visualização** dos filmes é pública (não precisa de login).
- **Inserir, atualizar e deletar** filmes é permitido apenas para usuários **ADMIN**.
- **Avaliar** um filme (registrar uma nota) é permitido para qualquer usuário logado, **CLIENT** ou **ADMIN**.
- A entidade `Score` guarda a nota (0 a 5) que cada usuário deu a cada filme. A cada nova avaliação, o sistema recalcula a média das notas (`score`) e a quantidade de votos (`count`) do filme.

## Estrutura do repositório

- `dsmovie-projeto-base/` — API Spring Boot do DSMovie (o back-end que será testado).
- `dsmovie-restassured/` — projeto de testes de API em RestAssured, onde o desafio deve ser resolvido.

## O que precisa ser feito

Implementar os testes de API abaixo usando RestAssured, nas classes já criadas em
`dsmovie-restassured/src/test/java/com/devsuperior/dsmovie/controllers/`.

**O mínimo para aprovação no desafio são 8 dos 10 testes.**

### `MovieControllerRA`
- `findAllShouldReturnOkWhenMovieNoArgumentsGiven`
- `findAllShouldReturnPagedMoviesWhenMovieTitleParamIsNotEmpty`
- `findByIdShouldReturnMovieWhenIdExists`
- `findByIdShouldReturnNotFoundWhenIdDoesNotExist`
- `insertShouldReturnUnprocessableEntityWhenAdminLoggedAndBlankTitle`
- `insertShouldReturnForbiddenWhenClientLogged`
- `insertShouldReturnUnauthorizedWhenInvalidToken`

### `ScoreControllerRA`
- `saveScoreShouldReturnNotFoundWhenMovieIdDoesNotExist`
- `saveScoreShouldReturnUnprocessableEntityWhenMissingMovieId`
- `saveScoreShouldReturnUnprocessableEntityWhenScoreIsLessThanZero`

## Como rodar

1. Suba a API do DSMovie (perfil `test`, com banco H2 em memória):

   ```bash
   cd dsmovie-projeto-base
   ./mvnw spring-boot:run
   ```

2. Com a API rodando (porta padrão `8080`), rode os testes do RestAssured:

   ```bash
   cd dsmovie-restassured
   ./mvnw test
   ```

O helper `TokenUtil` (em `dsmovie-restassured/.../tests/TokenUtil.java`) já está pronto e obtém o token de acesso via `POST /oauth2/token`, usando as credenciais `client_id`/`client_secret` configuradas na API (`myclientid` / `myclientsecret`).

Os usuários de teste (email/senha) estão cadastrados em `dsmovie-projeto-base/src/main/resources/import.sql`.
