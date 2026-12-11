# Projeto Full Stack: API Carros + React

Aplicação web full stack para gerenciar carros. O back-end é a API Carros em Spring Boot, fornecida pela instituição, com ajustes de segurança. O front-end é uma aplicação React que consome essa API.

## Visão geral

A aplicação permite:

- fazer login com e-mail e senha (autenticação com JWT);
- listar carros, com paginação de 10 em 10;
- consultar os detalhes de um carro;
- cadastrar, editar e excluir carros;
- sair da aplicação (logout).

Todas as telas de carros exigem login. Sem um token válido, a API responde `401` e o front-end volta para a tela de login.

## Mockup

O mockup das telas (login, lista, detalhes e cadastro/edição) está em [`docs/mockup.pdf`](docs/mockup.pdf). Ele foi feito antes do layout final e orientou o visual do front-end.

## Tecnologias

**Back-end (`api/trabalho_final_react_noite`)**

- Java 21
- Spring Boot 3.4 (Web, Data JPA, Security)
- Banco H2 em memória
- JWT com a biblioteca `java-jwt` (Auth0)
- Senhas com hash BCrypt
- Lombok
- Maven (via Maven Wrapper `mvnw`)

**Front-end (`front`)**

- React 19
- Vite
- React Router
- Axios

## Estrutura de pastas

```
PosGrad_FullStack/
├── api/trabalho_final_react_noite/   # API Spring Boot
│   └── src/main/java/com/acme/cars/
│       ├── config/       # Spring Security, filtro JWT, CORS
│       ├── controller/   # Rotas REST
│       ├── service/      # Regras de negócio e geração/validação do token
│       ├── repository/   # Acesso ao banco (Spring Data JPA)
│       └── model/        # Entidades Carro e Usuario
└── front/                            # Aplicação React
    └── src/
        ├── components/   # Telas: Login, ListaCarros, DetalheCarro, FormCarro, RotaPrivada
        └── services/     # api.js: configuração do Axios e envio do token
```

## Mudanças feitas na API fornecida

1. **Rotas protegidas com Spring Security.** Antes, as rotas de carros não exigiam token. Agora, só `POST /api/usuarios/login` e o console do H2 são públicos. Arquivos: `config/SecurityConfig.java` e `config/JwtFilter.java`.
2. **CORS configurado para o front-end.** A rota de login não tinha `@CrossOrigin`, e o navegador bloqueava a chamada vinda do React. O CORS agora fica no `SecurityConfig` e libera `http://localhost:5173`.
3. **Senha fora das respostas.** `GET /api/usuarios` devolvia a senha dos usuários. O campo `password` agora tem `@JsonIgnore`.
4. **Senhas com BCrypt.** O `data.sql` guarda o hash BCrypt das senhas, e o login compara com `PasswordEncoder.matches`.
5. **Total de carros na listagem.** O `CarroController` montava o header `X-Total-Count`, mas não o enviava na resposta. Agora ele é enviado, e o front-end usa esse valor na paginação.
6. **Chave do JWT fora do código.** A chave vem da variável de ambiente `JWT_SECRET`, configurada em `application.yaml`.

## Principais desafios

- Cópias de arquivos com " 2" no nome, criadas pela sincronização do iCloud na pasta `Documents`, geravam o erro `Unable to find a single main class`. A solução foi rodar `./mvnw clean` para apagar a pasta `target`.
- O navegador bloqueava o login por CORS, porque a rota de login da API não liberava outras origens.
- Bloquear as rotas no back-end sem trocar a forma de gerar o token que a API já usava. A solução foi um filtro (`JwtFilter`) que reaproveita o `TokenService` existente.

## Como rodar localmente

### Pré-requisitos

- Java 21 ou superior (`java -version`)
- Node.js 20.19 ou superior (`node -v`)

O Maven não precisa ser instalado, porque o projeto usa o Maven Wrapper.

### 1. Back-end

```bash
cd api/trabalho_final_react_noite
./mvnw clean spring-boot:run
```

A API sobe em `http://localhost:8080`.

**Variável de ambiente (opcional em desenvolvimento):**

| Variável     | Uso                              | Valor padrão                                         |
|--------------|----------------------------------|------------------------------------------------------|
| `JWT_SECRET` | Chave de assinatura dos tokens JWT | `chave-local-de-desenvolvimento-troque-em-producao` |

Em produção, defina `JWT_SECRET` com um valor próprio:

```bash
export JWT_SECRET="um-valor-longo-e-aleatorio"
./mvnw spring-boot:run
```

O banco H2 é recriado a cada inicialização com 86 carros e 5 usuários (arquivo `data.sql`). Os dados cadastrados somem quando a API é reiniciada.

### 2. Front-end

Em outro terminal:

```bash
cd front
npm install
npm run dev
```

Abra `http://localhost:5173`.

### 3. Usuário para teste

| E-mail           | Senha      |
|------------------|------------|
| `wile@acme.com`  | `senha123` |

Os outros usuários do `data.sql` (`roadrunner@acme.com`, `daffy@acme.com`, `bugs@acme.com`, `elmer@acme.com`) usam a mesma senha.

## Rotas da API

| Método | Rota                       | Autenticação | Descrição               |
|--------|----------------------------|--------------|-------------------------|
| POST   | `/api/usuarios/login`      | Não          | Login, devolve o token  |
| GET    | `/api/usuarios/my-profile` | Sim          | Dados do usuário logado |
| GET    | `/api/carros`              | Sim          | Lista paginada (headers `page` e `size`) |
| GET    | `/api/carros/{id}`         | Sim          | Detalhes de um carro    |
| POST   | `/api/carros`              | Sim          | Cadastra um carro       |
| PUT    | `/api/carros/{id}`         | Sim          | Atualiza um carro       |
| DELETE | `/api/carros/{id}`         | Sim          | Exclui um carro         |

As rotas autenticadas exigem o header `Authorization: Bearer <token>`. A pasta `api/trabalho_final_react_noite/collections` tem coleções para importar no Postman e no Insomnia.

## Testes

### Testes automatizados (back-end)

Os testes seguem o padrão Arrange, Act, Assert e ficam em `api/trabalho_final_react_noite/src/test/java/com/acme/cars/`. Cada camada é testada separadamente:

| Arquivo | Camada | Ferramentas | O que testa |
|---------|--------|-------------|-------------|
| `repository/CarroRepositoryTest.java` | Repositório | `@DataJpaTest` e banco H2 | Salvar um carro e buscar por id no banco |
| `service/CarroServiceTest.java` | Service | JUnit 5 e Mockito (`@Mock`, `@InjectMocks`) | Salvar, listar paginado, buscar, atualizar e excluir, incluindo carro inexistente. O repositório é simulado. |
| `controller/CarroControllerTest.java` | Controller | `@WebMvcTest`, MockMvc e `@MockitoBean` | Status HTTP (201, 200, 404, 204), corpo JSON e header `X-Total-Count`. O service é simulado. |
| `CarsApplicationTests.java` | Aplicação | `@SpringBootTest` | Se a aplicação inteira sobe sem erro |

Para rodar todos os testes:

```bash
cd api/trabalho_final_react_noite
./mvnw test
```

### Testes manuais

Também foram feitos testes manuais, com `curl` e no navegador.

**API (`curl`)**

1. `GET /api/carros` sem token responde `401`.
2. Login com `wile@acme.com` e `senha123` devolve um token.
3. Login com senha errada responde `403` com a mensagem `Usuario ou senha invalidos`.
4. `GET /api/usuarios` com token devolve os usuários sem o campo `password`.

**Front-end (navegador)**

1. Sem login, qualquer tela redireciona para `/login`.
2. Login com senha errada mostra "E-mail ou senha inválidos."
3. A lista mostra 10 carros por página, com "Página 1 de 9". "Anterior" fica desativado na primeira página e "Próxima" na última. Clicar em um carro abre os detalhes.
4. `/carros/9999` mostra "Carro não encontrado."
5. O cadastro bloqueia campos vazios e ano menor que 1900.
6. A edição abre o formulário preenchido e salva as mudanças.
7. A exclusão pede confirmação, e cancelar não exclui.
8. "Sair" apaga o token, e o botão "Voltar" do navegador não reabre as telas protegidas.

## Limitações conhecidas

- **Logout:** o JWT não tem sessão no servidor. O "Sair" apaga o token do navegador, mas uma cópia do token continua válida até expirar (7 dias).
- **Banco em memória:** os dados voltam ao estado inicial a cada reinicialização da API.

## Deploy

O deploy (etapa opcional) não foi feito. A aplicação roda localmente seguindo os passos acima.
