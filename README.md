# Sobre o projeto

O **LabReserva** é um sistema web de reserva de laboratórios do campus (IFSP Araraquara), desenvolvido em Java com Servlets, JSP e JDBC. Ele substitui planilhas e mensagens por uma agenda única, com regras de horário, conflito e aprovação.

Cada perfil pode:

| Perfil | Pode | Limites |
|---|---|---|
| **ALUNO** | Consultar agendas, solicitar reservas e cancelar as suas | A reserva nasce `PENDENTE` e precisa de aprovação. Até 2 h por reserva. No máximo 2 reservas futuras ativas |
| **PROFESSOR** | Tudo do aluno, mais reserva recorrente (2 a 8 semanas) | A reserva nasce `CONFIRMADA`. Até 4 h por reserva |
| **ADMIN** | Tudo, mais aprovar e recusar pendentes, cadastrar laboratórios e ver o dashboard | Pode cancelar qualquer reserva, a qualquer momento |

Regras gerais: funcionamento de segunda a sexta, das 07:00 às 23:00, em horas cheias; reservas até 30 dias à frente; duas reservas ativas do mesmo laboratório não podem se sobrepor.

## Tecnologias

| Item | Versão |
|---|---|
| Banco de dados | MySQL 8.x |
| Java | 21 |
| Servidor | Apache Tomcat 10.1 (Servlet 6.0, JSP 3.1, namespace `jakarta.*`) |
| IDE | Eclipse 2026-03 (Enterprise Java and Web Developers), Dynamic Web Project |
| Driver JDBC | mysql-connector-j 9.7.0 |
| JSTL | jakarta.servlet.jsp.jstl 3.0.1 (implementação) e jakarta.servlet.jsp.jstl-api 3.0.2 |
| JSON | Gson 2.11.0 |

Os `.jar` **não** ficam no repositório (estão no `.gitignore`). Cada integrante deve baixá-los, nas versões acima, e copiá-los para `src/main/webapp/WEB-INF/lib`.

## Como executar

### 1. Pré-requisitos

JDK 21, Tomcat 10.1 cadastrado no Eclipse (*Window > Preferences > Server > Runtime Environments*, com o mesmo nome `Apache Tomcat v10.1` para todos), MySQL em execução e os jars da seção anterior em `WEB-INF/lib`.

### 2. Banco de dados

```bash
mysql -u root -p < schema.sql
```

O script recria o banco `labreserva` com as tabelas e os dados de teste (4 laboratórios, sendo 1 inativo; 1 administrador; 2 professores; 3 alunos; reservas passadas e futuras em todos os status). As datas das reservas são relativas ao dia da execução e sempre caem em dias úteis, então o script pode ser executado novamente quando quiser.

### 3. Conexão com o banco (JNDI e pool)

A aplicação obtém as conexões de um pool do Tomcat: o `DataSource` `jdbc/LabReservaDB` é declarado em `src/main/webapp/META-INF/context.xml` (pool com `maxTotal="10"`, `maxIdle="5"` e `maxWaitMillis="10000"`) e acessado por lookup JNDI na classe `ConnectionFactory`. Não há `DriverManager` no código que roda no Tomcat.

**Cada integrante deve trocar `username` e `password` no `context.xml` pelos do seu MySQL local.** Não commite essa alteração. Para o Git ignorar a mudança local do arquivo:

```bash
git update-index --skip-worktree src/main/webapp/META-INF/context.xml
```

Observações:

- O jar `mysql-connector-j` continua em `WEB-INF/lib`. Se o console mostrar `Cannot create JDBC driver`, copie o jar também para a pasta `lib` do Tomcat.
- Depois de alterar o `context.xml`, na aba *Servers* clique com o direito no servidor, escolha *Clean...* e reinicie.
- Ao subir a aplicação, o console deve mostrar `[LabReserva] Banco conectado com sucesso!`. Se mostrar `DataSource java:comp/env/jdbc/LabReservaDB não encontrado`, o Eclipse não aplicou o `context.xml`: copie o elemento `<Resource>` para o `context.xml` do projeto *Servers* (pasta do servidor, em *Project Explorer*).

### 4. Deploy no Tomcat

1. No Eclipse, importe o projeto (*File > Import > General > Existing Projects into Workspace*).
2. Clique com o direito no projeto > *Run As > Run on Server* e escolha o Tomcat 10.1.
3. Acesse `http://localhost:8080/LabReserva/agenda`.

### 5. Importador de linha de comando

O importador (`br.edu.ifsp.labreserva.cli.ImportadorReservas`) roda **fora do Tomcat**. Ele autentica um administrador e cria
cada linha de um CSV pela mesma operação de serviço da web (`ReservaService.reservar` ou `reservarRecorrente`), informa o
resultado de cada linha e continua depois de um erro.

Formato do CSV (separador `;`, uma reserva por linha; veja `exemplos/reservas_semestre.csv`):

```
laboratorio;data;inicio;fim;participantes;semanas;finalidade
LAB01;2026-12-14;14:00;16:00;25;4;Aula de Banco de Dados
```

- `data`: `aaaa-mm-dd` ou `dd/mm/aaaa`. `semanas`: vazio ou 1 para reserva avulsa; de 2 a 8 para recorrente.
- As reservas entram em nome do administrador e seguem as mesmas regras da web (horário, 30 dias de antecedência, conflito, capacidade).
- Linhas vazias e linhas começadas por `#` são ignoradas.

**Pelo Eclipse:** *Run > Run Configurations > Java Application*, projeto `LabReserva`, classe
`br.edu.ifsp.labreserva.cli.ImportadorReservas`, aba *Arguments*:

**Pelo terminal** (na raiz do projeto, depois de compilar no Eclipse):

```bash
java -cp "build/classes;src/main/webapp/WEB-INF/lib/*" br.edu.ifsp.labreserva.cli.ImportadorReservas exemplos/reservas_semestre.csv --email admin@ifsp.edu.br --senha admin123 --db-senha SENHA_DO_SEU_MYSQL
```

Opções do banco (valores padrão: `jdbc:mysql://localhost:3306/labreserva`, usuário `root`): `--db-url`, `--db-user` e `--db-senha`.
As credenciais também podem vir das variáveis `LABRESERVA_ADMIN_EMAIL`, `LABRESERVA_ADMIN_SENHA`, `LABRESERVA_DB_URL`,
`LABRESERVA_DB_USER` e `LABRESERVA_DB_PASSWORD`. Código de saída: `0` tudo certo, `1` alguma linha falhou, `2` erro de uso ou de login.


### Service Layer e tratamento de erros

As operações de negócio ficam nos serviços (`AuthService`, `LaboratorioService`, `ReservaService` e `DashboardService`), cada um com contrato
(interface) e implementação (`*Impl`). A web, a API e o importador chamam os mesmos serviços. Os serviços não importam `jakarta.servlet` e
recebem o usuário autenticado como parâmetro; os Page Controllers e os Commands só traduzem entrada e saída.

As falhas chegam aos clientes como exceções da aplicação, mapeadas para o status HTTP da API:

| Exceção | Quando | Status |
|---|---|---|
| `DadosInvalidosException` | formato inválido (horário, finalidade, campos do laboratório, semanas) | 400 |
| `AcessoNegadoException` | perfil sem permissão ou reserva de outro usuário | 403 |
| `NaoEncontradoException` | laboratório ou reserva inexistente | 404 |
| `ConflitoHorarioException` | faixa já ocupada | 409 |
| `RegraNegocioException` | antecedência, duração, capacidade, limite de reservas, prazo de cancelamento | 422 |

### 6. Usuários de teste

Senhas **de teste**, criadas apenas para desenvolvimento:

| Perfil | Nome | E-mail | Senha |
|---|---|---|---|
| ADMIN | Ana Administradora | `admin@ifsp.edu.br` | `admin123` |
| PROFESSOR | Paulo Professor | `paulo@ifsp.edu.br` | `prof123` |
| PROFESSOR | Patricia Professora | `patricia@ifsp.edu.br` | `prof123` |
| ALUNO | Alice Aluna | `alice@aluno.ifsp.edu.br` | `aluno123` |
| ALUNO | Bruno Aluno | `bruno@aluno.ifsp.edu.br` | `aluno123` |
| ALUNO | Carla Aluna | `carla@aluno.ifsp.edu.br` | `aluno123` |

A Alice já está no limite de 2 reservas futuras ativas, o que permite testar essa regra.

## Arquitetura

### Camadas

```
src/main/java/br/edu/ifsp/labreserva/
├── model/      entidades (Usuario, Laboratorio, Reserva) e enums (Perfil, StatusReserva)
├── dao/        acesso ao banco com JDBC e PreparedStatement
├── validator/  validação de formato (devolve todas as mensagens de uma vez)
├── service/    regras de negócio, transações e exceções da aplicação
├── web/page/   Page Controllers (um servlet por página)
├── web/api/    Front Controller + Commands da API /api/*
├── filter/     filtros (entrega parcial)
├── listener/   listeners (entrega parcial)
└── cli/        importador de reservas (entrega final)
```

As JSPs ficam em `WEB-INF/jsp`, usam apenas EL e JSTL e não contêm SQL, regras nem scriptlets.

### Ordem dos filtros e justificativa (F05)

Os filtros da configuração no arquivo `web.xml` são executados na seguinte ordem:

1. **FiltroEncoding:** define a codificação UTF-8 das requisições e respostas, evitando problemas com caracteres especiais.

2. **FiltroAuditoria:** registra as informações das requisições, incluindo usuário, método HTTP, URI, status e tempo de execução. Fica antes dos filtros de segurança para registrar também os acessos bloqueados.

3. **FiltroAutenticacao:** verifica se o usuário está autenticado antes de permitir o acesso às rotas protegidas.

4. **FiltroAutorizacao:** verifica se o usuário possui permissão para acessar as rotas administrativas.

A autenticação se passa antes da autorização, pois primeiro precisa identificar o usuário para depois ver suas permissões.

### Onde ficam as transações

As transações ficam no `ReservaService`, que abre a conexão, desliga o autocommit e faz `commit` ou `rollback`. Os DAOs recebem a `Connection` no construtor e não decidem nada sobre transação.

- **Criar reserva (J05):** a transação começa travando a linha do laboratório (`SELECT ... FOR UPDATE`). Duas requisições para o mesmo laboratório ficam em fila, e a segunda só verifica o conflito depois do `commit` da primeira.
- **Reserva recorrente (J06):** todas as semanas são verificadas e gravadas na mesma transação. Se uma conflitar, nada é gravado e o erro informa as datas que falharam.
- **Aprovação (J07):** a reserva é relida com trava, os conflitos são verificados de novo e o status muda na mesma transação.

### Cookie × sessão (S05)

A sessão é utilizada para manter o usuário autenticado no sistema, armazenando apenas seu ID, nome e perfil.

A sessão é encerrada no logout ou após 30 minutos de inatividade.

O sistema utiliza dois cookies:

- `lembrarEmail`: armazena o e-mail do usuário quando a opção "Lembrar meu e-mail" é selecionada.
- `ultimoLaboratorio`: armazena o ID do último laboratório consultado na agenda.

Utilizamos cookies em vez de sessões para essas preferências, pois elas precisam continuar salvas mesmo após o usuário sair do sistema.

Os dois cookies possuem validade de 30 dias e proteção HttpOnly. Nenhuma senha é armazenada nos cookies.

### Conexão do importador de linha de comando (N02)

O importador (`cli.ImportadorReservas`) roda fora do Tomcat, onde não existe JNDI. Por isso ele monta o seu próprio `DataSource` simples, com `DriverManager` (permitido, pois esse código não roda no Tomcat), usando URL, usuário e senha recebidos por argumento ou variável de ambiente, e o registra com `ConnectionFactory.configurar(dataSource)` antes de chamar os serviços. Assim ele usa as mesmas operações de serviço da web, que continuam pedindo conexões à `ConnectionFactory`.
## API e Postman

### Testes automatizados (A04)

A coleção possui 24 testes automatizados, todos executados
com sucesso no Postman.

Antes da execução:

- Recriar o banco de dados de testes com o schema.sql.
- Iniciar o servidor Tomcat.
- Importar a coleção e o ambiente LabReserva Local.
- Configurar as variáveis e credenciais de teste.
- Selecionar uma iteração no Collection Runner.
- Configurar manualmente a ordem abaixo.

#### Ordem de execução

1. Login
2. Me
3. Listar laboratório
4. Cadastrar laboratório
5. Atualizar laboratório
6. Listar reservas
7. Criar reserva
8. Reserva recorrente
9. Cancelar reserva
10. Dashboard
11. Erro 400 - Dados invalidos
12. Erro 422 - Horario invalido
13. Logout
14. Erro 401 - Usuario nao autenticado
15. Login aluno
16. Erro 403 - Acesso negado
17. Criar reserva para aprovação
18. Criar reserva para recusa
19. Login ADMIN novamente
20. Aprovar reserva
21. Recusar reserva
22. Erro 409 - Conflito de reserva
23. Consultar agenda
24. Erro 404 - Laboratorio inexistente

#### Resultado obtido

- Total de testes: 24
- Aprovados: 24
- Falhas: 0
- Erros: 0
- Taxa de aprovação: 100%

## Telas

### /login

![Login](docs/Login.png)

### /agenda

![Agenda](docs/Agenda.png)

### /reservas/nova

![Nova reserva](docs/Nova%20reserva.png)

### /minhas-reservas

![Minhas reservas](docs/Minha%20reserva.png)

### /admin/pendentes

![Pendentes](docs/Pendentes.png)

### /admin/laboratorios

![Laboratorios](docs/Laboratorios.png)

### /admin/dashboard

![Dashboard](docs/Dashboard.png)

## Autores

| Nome completo | Prontuário | Temas |
|---|---|---|
| Guilherme Siguli Crespo | AQ3045811 | Entrega parcial - J01-07 e W01-W06 | Entrega Final - L01-05 e N01-N03
| Miguel Ferreira Prates Araujo | AQ3045803 | Entrega parcial - S01-05 e L01-L05 | Entrega Final - D01-04 e A01-04