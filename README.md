# EntregaJá — Projeto Integrador (Etapa 4)

Aplicação desktop Java Swing integrada ao MySQL por JDBC. Esta versão substitui os dados simulados em memória da Etapa 3 por persistência real.

## Requisitos

- JDK 17 ou superior;
- Apache NetBeans 13 ou compatível com projetos Maven;
- MySQL Server 8.0+ e MySQL Workbench;
- Acesso à internet na primeira abertura Maven para obter o MySQL Connector/J 8.4.0.

## 1. Criar e popular o banco

1. Abra o MySQL Workbench e conecte-se ao seu servidor local.
2. Abra `database/entregaja_etapa4.sql`.
3. Execute todo o script.
4. O banco criado é `entregaja_etapa4`. Ele foi separado do banco `entregaja` das etapas anteriores para preservar os dados já existentes.
5. Ao final, o script mostra as tabelas e os registros iniciais para conferência.

Tabelas: `usuario`, `cliente`, `produto`, `entregador`, `pedido` e `item_pedido`.

## 2. Configurar a conexão

Abra `src/main/resources/db.properties` e ajuste as propriedades conforme seu MySQL:

```properties
db.url=jdbc:mysql://localhost:3306/entregaja_etapa4?useSSL=false&serverTimezone=America/Sao_Paulo&allowPublicKeyRetrieval=true&useUnicode=true&characterEncoding=UTF-8
db.user=root
db.password=SUA_SENHA_DO_MYSQL
```

Se a conta root não tiver senha, deixe `db.password` vazio. Também é possível usar as variáveis de ambiente `ENTREGAJA_DB_URL`, `ENTREGAJA_DB_USER` e `ENTREGAJA_DB_PASSWORD`.

## 3. Abrir no NetBeans 13

1. Extraia o ZIP em uma pasta.
2. No NetBeans, escolha **File > Open Project**.
3. Selecione a pasta `EntregaJa_PI_Etapa4_NetBeans`, que contém o `pom.xml`.
4. Aguarde o Maven carregar as dependências.
5. Execute `src/main/java/br/com/entregaja/App.java` com **Run File** ou use **Run Project**.

Classe principal: `br.com.entregaja.App`.

## 4. Contas iniciais

| Perfil | Login | Senha |
|---|---|---|
| Administrador | `admin` | `admin123` |
| Atendente | `atendente` | `atendente123` |
| Entregador | `entregador` | `entregador123` |

As senhas de demonstração são armazenadas como hashes PBKDF2-HMAC-SHA256 com salt individual (120.000 iterações). Não são gravadas em texto puro.

## 5. Funcionalidades integradas ao banco

- Login validado pela tabela `usuario`;
- Clientes: cadastro, listagem, pesquisa, edição e ativação/desativação;
- Produtos: cadastro, consulta, edição, filtro por nome/categoria e ativação/desativação;
- Entregadores: cadastro, consulta e atualização de disponibilidade;
- Pedidos: criação com cliente, entregador, pagamento, observações e múltiplos itens;
- Itens de pedido: gravação transacional junto com o pedido;
- Acompanhamento: consulta de pedido e atualização de status;
- Indicadores e relatórios calculados a partir dos dados persistidos.

As consultas e alterações usam `PreparedStatement`. Operações de criação de pedido e itens usam transação JDBC; as conexões e resultados são fechados com try-with-resources.

## 6. Teste sugerido

1. Faça login como `admin` / `admin123`.
2. Cadastre um cliente e confira-o no menu Clientes.
3. Cadastre um produto e confira-o em Produtos.
4. Cadastre um entregador e confira a disponibilidade.
5. Crie um pedido, adicione dois produtos e salve.
6. Abra Pedidos, dê duplo clique no pedido e mude o status para Em entrega e depois Entregue.
7. No Workbench, execute:

```sql
USE entregaja_etapa4;
SELECT * FROM cliente ORDER BY id_cliente DESC;
SELECT * FROM produto ORDER BY id_produto DESC;
SELECT * FROM entregador ORDER BY id_entregador DESC;
SELECT * FROM pedido ORDER BY id_pedido DESC;
SELECT * FROM item_pedido ORDER BY id_item DESC;
```

## Estrutura principal

```text
src/main/java/br/com/entregaja
├── App.java
├── dao/       # UsuarioDAO, ClienteDAO, ProdutoDAO, EntregadorDAO, PedidoDAO
├── infra/     # ConexaoMySQL e ErroDeDados
├── model/     # entidades e enums
├── security/  # SenhaUtil (PBKDF2)
├── service/   # AppData (fachada de persistencia)
└── ui/        # telas e componentes Swing
```

## Observação de validação

Os fontes Java foram compilados com `javac --release 17`. O ambiente de construção não possui um servidor MySQL local nem Maven instalado; portanto, a conexão real deve ser validada após executar o SQL e configurar `db.properties` no computador de destino. O projeto inclui a dependência Maven do MySQL Connector/J, que o NetBeans resolve na primeira carga.
