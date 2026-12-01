# Sobre o projeto
## Tecnologias
## Como executar
## Arquitetura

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
