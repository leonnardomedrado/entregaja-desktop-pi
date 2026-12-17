# Roteiro de testes — Etapa 4 (MySQL)

## Preparação
1. Execute `database/entregaja_etapa4.sql` no MySQL Workbench.
2. Ajuste `src/main/resources/db.properties` com usuário e senha do seu MySQL.
3. Confirme `USE entregaja_etapa4; SHOW TABLES;`.

## Login
- `admin` / `admin123`
- `atendente` / `atendente123`
- `entregador` / `entregador123`

## Fluxos de persistência
1. Cadastre um cliente; confira em `SELECT * FROM cliente`.
2. Edite o cliente e use Ativar/desativar; confira os campos e a coluna `ativo`.
3. Cadastre e edite um produto; confira em `SELECT * FROM produto`.
4. Cadastre um entregador e altere a disponibilidade; confira em `SELECT * FROM entregador`.
5. Crie pedido com mais de um produto; confira `pedido` e `item_pedido`.
6. Atualize status para `EM_ENTREGA` e depois `ENTREGUE`; confira `pedido.status`, `entregador.disponivel` e `entregador.total_entregas`.
7. Feche e reabra a aplicação; os registros devem continuar no banco.

## Resultado esperado
As operações de inclusão e atualização feitas pela interface devem permanecer disponíveis após reiniciar o aplicativo. O formulário de pedido grava o registro principal e seus itens em uma única transação JDBC.
