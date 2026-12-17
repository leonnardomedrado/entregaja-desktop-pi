# Etapa 4 — Integração com banco de dados

## Camadas

- `infra.ConexaoMySQL`: centraliza URL, usuário, senha e abertura JDBC.
- `dao`: executa SQL parametrizado e converte ResultSet em objetos de domínio.
- `service.AppData`: fachada chamada pelas telas Swing; não guarda listas locais nem cria registros de demonstração.
- `model`: entidades Cliente, Produto, Entregador, Pedido, ItemPedido e Usuario.
- `security.SenhaUtil`: valida as senhas com PBKDF2-HMAC-SHA256 e salt por usuário.
- `ui`: reaproveita as telas e fluxos de navegação da Etapa 3.

## Persistência e integridade

Pedido e itens são gravados na mesma transação JDBC. Em caso de falha, a operação executa rollback. As consultas usam PreparedStatement com parâmetros, e as conexões/resultsets são liberados por try-with-resources.

## Testes manuais sugeridos

1. Login com usuário existente e senha incorreta.
2. Login correto dos três perfis.
3. Cadastro/edição/ativação de cliente e consulta no Workbench.
4. Cadastro/edição/ativação de produto e filtro por nome/categoria.
5. Cadastro de entregador e alteração de disponibilidade.
6. Criar pedido com mais de um item e confirmar que pedido e itens foram gravados.
7. Atualizar status do pedido e conferir a disponibilidade/total de entregas do entregador.
8. Encerrar e abrir novamente o aplicativo para confirmar persistência.
