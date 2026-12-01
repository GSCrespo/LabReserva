# Sobre o projeto
## Tecnologias
## Como executar
## Arquitetura

### Ordem dos filtros

Os filtros da configuração no arquivo `web.xml` são executados na seguinte ordem:

1. **FiltroEncoding:** define a codificação UTF-8 das requisições e respostas, evitando problemas com caracteres especiais.

2. **FiltroAuditoria:** registra as informações das requisições, incluindo usuário, método HTTP, URI, status e tempo de execução. Fica antes dos filtros de segurança para registrar também os acessos bloqueados.

3. **FiltroAutenticacao:** verifica se o usuário está autenticado antes de permitir o acesso às rotas protegidas.

4. **FiltroAutorizacao:** verifica se o usuário possui permissão para acessar as rotas administrativas.

A autenticação se passa antes da autorização, pois primeiro precisa identificar o usuário para depois ver suas permissões.

### Sessões e Cookies

A sessão é utilizada para manter o usuário autenticado no sistema, armazenando apenas seu ID, nome e perfil.
A sessão é encerrada no logout ou após 30 minutos de inatividade.
O sistema utiliza dois cookies:

- `lembrarEmail`: armazena o e-mail do usuário quando
  a opção "Lembrar meu e-mail" é selecionada.
- `ultimoLaboratorio`: armazena o ID do último
  laboratório consultado na agenda.

Utilizamos cookies em vez de sessões para essas preferências, pois elas precisam continuar salvas mesmo após o usuário sair do sistema.
Os dois cookies possuem validade de 30 dias e proteção HttpOnly. Nenhuma senha é armazenada nos cookies.

## API e Postman
## Telas
## Autores
