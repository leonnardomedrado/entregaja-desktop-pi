-- EntregaJá | Etapa 4 - Banco persistente com MySQL 8.0+
-- IMPORTANTE: este script cria um banco novo chamado entregaja_etapa4.
-- Ele nao apaga nem modifica o banco entregaja usado nas etapas anteriores.
-- Execute todo o arquivo no MySQL Workbench (raio/Execute).

CREATE DATABASE IF NOT EXISTS entregaja_etapa4
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE entregaja_etapa4;

CREATE TABLE IF NOT EXISTS usuario (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    login VARCHAR(50) NOT NULL UNIQUE,
    senha_hash CHAR(64) NOT NULL,
    salt VARCHAR(32) NOT NULL,
    iteracoes_hash INT NOT NULL DEFAULT 120000,
    tipo ENUM('administrador','atendente','entregador') NOT NULL,
    ativo TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS cliente (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    telefone VARCHAR(20) NOT NULL,
    endereco VARCHAR(200) NOT NULL,
    email VARCHAR(120) NULL,
    bairro VARCHAR(80) NOT NULL DEFAULT '',
    cidade VARCHAR(80) NOT NULL DEFAULT 'Palmas',
    cep VARCHAR(10) NULL,
    ativo TINYINT(1) NOT NULL DEFAULT 1,
    KEY idx_cliente_nome (nome),
    KEY idx_cliente_telefone (telefone)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS produto (
    id_produto INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    preco DECIMAL(10,2) NOT NULL,
    descricao VARCHAR(500) NULL,
    categoria VARCHAR(60) NOT NULL DEFAULT 'Geral',
    ativo TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT chk_produto_preco CHECK (preco >= 0),
    KEY idx_produto_nome (nome),
    KEY idx_produto_categoria (categoria)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS entregador (
    id_entregador INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    telefone VARCHAR(20) NOT NULL,
    id_usuario INT NULL UNIQUE,
    disponivel TINYINT(1) NOT NULL DEFAULT 1,
    total_entregas INT NOT NULL DEFAULT 0,
    ativo TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT fk_entregador_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario(id_usuario) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pedido (
    id_pedido INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente INT NOT NULL,
    id_entregador INT NULL,
    data_pedido DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status ENUM('PENDENTE','EM_ENTREGA','ENTREGUE','CANCELADO') NOT NULL DEFAULT 'PENDENTE',
    forma_pagamento VARCHAR(40) NOT NULL DEFAULT 'Dinheiro',
    observacoes VARCHAR(500) NULL,
    taxa_entrega DECIMAL(10,2) NOT NULL DEFAULT 5.00,
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (id_cliente)
        REFERENCES cliente(id_cliente) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_pedido_entregador FOREIGN KEY (id_entregador)
        REFERENCES entregador(id_entregador) ON DELETE SET NULL ON UPDATE CASCADE,
    KEY idx_pedido_status (status),
    KEY idx_pedido_data (data_pedido)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS item_pedido (
    id_item INT AUTO_INCREMENT PRIMARY KEY,
    id_pedido INT NOT NULL,
    id_produto INT NOT NULL,
    quantidade INT NOT NULL,
    preco_unitario DECIMAL(10,2) NOT NULL,
    CONSTRAINT chk_item_quantidade CHECK (quantidade > 0),
    CONSTRAINT chk_item_preco CHECK (preco_unitario >= 0),
    CONSTRAINT fk_item_pedido FOREIGN KEY (id_pedido)
        REFERENCES pedido(id_pedido) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_item_produto FOREIGN KEY (id_produto)
        REFERENCES produto(id_produto) ON DELETE RESTRICT ON UPDATE CASCADE,
    KEY idx_item_pedido (id_pedido)
) ENGINE=InnoDB;

-- Usuarios iniciais (senhas armazenadas com PBKDF2-HMAC-SHA256; iteracoes 120000).
INSERT INTO usuario (nome, login, senha_hash, salt, iteracoes_hash, tipo, ativo) VALUES
('Administrador EntregaJá', 'admin', 'ff87117d0e9157803d18aca159c785c974359374499ef6c2d985e3505a970bc4', 'JlNpGBFEAWGYSm6njqJbqw==', 120000, 'administrador', 1),
('Mariana Atendente', 'atendente', 'b561ed174f231be50ce0c77754dc751abe5beca7ff979c8edb16c0e28dde2d7e', 'bGT6zoJviK8kxqVu2o6r5A==', 120000, 'atendente', 1),
('Carlos Entregador', 'entregador', '59231424c61f41934dcbb4f5d43f538bc50ed3986ca0c3f5fd90f2ab457bafda', '72qlp7v2/u9IcGoA9KNxGg==', 120000, 'entregador', 1)
ON DUPLICATE KEY UPDATE nome=VALUES(nome), tipo=VALUES(tipo), ativo=1;

INSERT INTO cliente (nome, telefone, endereco, email, bairro, cidade, cep, ativo)
SELECT 'João Silva', '(63) 99999-1111', 'Rua das Flores, 120', 'joao@email.com', 'Centro', 'Palmas', '77000-100', 1
WHERE NOT EXISTS (SELECT 1 FROM cliente WHERE nome='João Silva' AND telefone='(63) 99999-1111');
INSERT INTO cliente (nome, telefone, endereco, email, bairro, cidade, cep, ativo)
SELECT 'Maria Souza', '(63) 98888-2222', 'Avenida Palmas Brasil, 45', 'maria@email.com', 'Plano Diretor', 'Palmas', '77001-200', 1
WHERE NOT EXISTS (SELECT 1 FROM cliente WHERE nome='Maria Souza' AND telefone='(63) 98888-2222');
INSERT INTO cliente (nome, telefone, endereco, email, bairro, cidade, cep, ativo)
SELECT 'Ana Oliveira', '(63) 97777-3333', 'Quadra 204 Sul, Alameda 8', 'ana@email.com', 'Plano Diretor Sul', 'Palmas', '77020-300', 1
WHERE NOT EXISTS (SELECT 1 FROM cliente WHERE nome='Ana Oliveira' AND telefone='(63) 97777-3333');
INSERT INTO cliente (nome, telefone, endereco, email, bairro, cidade, cep, ativo)
SELECT 'Mercado Central', '(63) 3666-4444', 'Avenida JK, 500', 'compras@mercadocentral.com', 'Centro', 'Palmas', '77001-010', 1
WHERE NOT EXISTS (SELECT 1 FROM cliente WHERE nome='Mercado Central' AND telefone='(63) 3666-4444');

INSERT INTO produto (nome, preco, descricao, categoria, ativo)
SELECT 'Hambúrguer artesanal', 25.00, 'Pão brioche, carne e queijo', 'Lanches', 1
WHERE NOT EXISTS (SELECT 1 FROM produto WHERE nome='Hambúrguer artesanal');
INSERT INTO produto (nome, preco, descricao, categoria, ativo)
SELECT 'Pizza grande', 45.00, 'Pizza de muçarela', 'Pizzas', 1
WHERE NOT EXISTS (SELECT 1 FROM produto WHERE nome='Pizza grande');
INSERT INTO produto (nome, preco, descricao, categoria, ativo)
SELECT 'Refrigerante 350 ml', 7.50, 'Lata gelada', 'Bebidas', 1
WHERE NOT EXISTS (SELECT 1 FROM produto WHERE nome='Refrigerante 350 ml');
INSERT INTO produto (nome, preco, descricao, categoria, ativo)
SELECT 'Batata frita', 18.00, 'Porção média', 'Acompanhamentos', 1
WHERE NOT EXISTS (SELECT 1 FROM produto WHERE nome='Batata frita');
INSERT INTO produto (nome, preco, descricao, categoria, ativo)
SELECT 'Suco natural', 9.00, 'Copo 300 ml', 'Bebidas', 1
WHERE NOT EXISTS (SELECT 1 FROM produto WHERE nome='Suco natural');

INSERT INTO entregador (nome, telefone, id_usuario, disponivel, total_entregas, ativo)
SELECT 'Carlos Entregador', '(63) 99901-0001', id_usuario, 1, 8, 1 FROM usuario WHERE login='entregador'
AND NOT EXISTS (SELECT 1 FROM entregador WHERE nome='Carlos Entregador');
INSERT INTO entregador (nome, telefone, disponivel, total_entregas, ativo)
SELECT 'Paulo Alves', '(63) 99902-0002', 1, 4, 1 WHERE NOT EXISTS (SELECT 1 FROM entregador WHERE nome='Paulo Alves');
INSERT INTO entregador (nome, telefone, disponivel, total_entregas, ativo)
SELECT 'Rita Melo', '(63) 99903-0003', 1, 3, 1 WHERE NOT EXISTS (SELECT 1 FROM entregador WHERE nome='Rita Melo');

-- Pedidos e itens iniciais: inseridos somente na primeira execucao do script.
INSERT INTO pedido (id_cliente, id_entregador, status, forma_pagamento, observacoes, taxa_entrega)
SELECT c.id_cliente, e.id_entregador, 'EM_ENTREGA', 'Cartão', 'Pedido inicial para demonstracao', 5.00
FROM cliente c CROSS JOIN entregador e WHERE c.nome='João Silva' AND e.nome='Carlos Entregador'
AND NOT EXISTS (SELECT 1 FROM pedido WHERE observacoes='Pedido inicial para demonstracao');
INSERT INTO item_pedido (id_pedido, id_produto, quantidade, preco_unitario)
SELECT p.id_pedido, pr.id_produto, 2, pr.preco FROM pedido p JOIN produto pr ON pr.nome='Hambúrguer artesanal'
WHERE p.observacoes='Pedido inicial para demonstracao'
AND NOT EXISTS (SELECT 1 FROM item_pedido i WHERE i.id_pedido=p.id_pedido);
INSERT INTO item_pedido (id_pedido, id_produto, quantidade, preco_unitario)
SELECT p.id_pedido, pr.id_produto, 1, pr.preco FROM pedido p JOIN produto pr ON pr.nome='Refrigerante 350 ml'
WHERE p.observacoes='Pedido inicial para demonstracao'
AND NOT EXISTS (SELECT 1 FROM item_pedido i WHERE i.id_pedido=p.id_pedido AND i.id_produto=pr.id_produto);

-- Conferencia apos a carga inicial.
SHOW TABLES;
SELECT id_usuario, nome, login, tipo FROM usuario ORDER BY id_usuario;
SELECT id_cliente, nome, telefone, cidade FROM cliente ORDER BY id_cliente;
SELECT id_produto, nome, categoria, preco FROM produto ORDER BY id_produto;
SELECT id_entregador, nome, disponivel, total_entregas FROM entregador ORDER BY id_entregador;
SELECT id_pedido, id_cliente, status, data_pedido FROM pedido ORDER BY id_pedido;
SELECT * FROM item_pedido ORDER BY id_item;
