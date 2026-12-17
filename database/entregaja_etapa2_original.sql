CREATE DATABASE IF NOT EXISTS entregaja;
USE entregaja;

CREATE TABLE usuario (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    login VARCHAR(50) UNIQUE NOT NULL,
    senha VARCHAR(100) NOT NULL,
    tipo ENUM('administrador', 'atendente', 'entregador') NOT NULL);

CREATE TABLE cliente (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    telefone VARCHAR(20) NOT NULL,
    endereco VARCHAR(200) NOT NULL);

CREATE TABLE produto (
    id_produto INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    preco DECIMAL(10,2) NOT NULL,
    descricao TEXT);

CREATE TABLE entregador (
    id_entregador INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    telefone VARCHAR(20) NOT NULL,
    id_usuario INT UNIQUE,

    CONSTRAINT fk_entregador_usuario
        FOREIGN KEY (id_usuario)
        REFERENCES usuario(id_usuario)
        ON DELETE SET NULL
        ON UPDATE CASCADE);

CREATE TABLE pedido (
    id_pedido INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente INT NOT NULL,
    id_entregador INT,
    data_pedido DATETIME DEFAULT CURRENT_TIMESTAMP,
    status ENUM('pendente', 'em_entrega', 'entregue') DEFAULT 'pendente',

    CONSTRAINT fk_pedido_cliente
        FOREIGN KEY (id_cliente)
        REFERENCES cliente(id_cliente)
        ON DELETE CASCADE
        ON UPDATE CASCADE,

    CONSTRAINT fk_pedido_entregador
        FOREIGN KEY (id_entregador)
        REFERENCES entregador(id_entregador)
        ON DELETE SET NULL
        ON UPDATE CASCADE);

CREATE TABLE item_pedido (
    id_item INT AUTO_INCREMENT PRIMARY KEY,
    id_pedido INT NOT NULL,
    id_produto INT NOT NULL,
    quantidade INT NOT NULL,
    preco_unitario DECIMAL(10,2) NOT NULL,

    CONSTRAINT fk_item_pedido
        FOREIGN KEY (id_pedido)
        REFERENCES pedido(id_pedido)
        ON DELETE CASCADE
        ON UPDATE CASCADE,

    CONSTRAINT fk_item_produto
        FOREIGN KEY (id_produto)
        REFERENCES produto(id_produto)
        ON DELETE CASCADE
        ON UPDATE CASCADE);

INSERT INTO usuario (nome, login, senha, tipo) VALUES
('Admin Sistema', 'admin', '123', 'administrador'),
('Carlos Login', 'carlos', '123', 'entregador'),
('Ana Login', 'ana', '123', 'entregador');

INSERT INTO cliente (nome, telefone, endereco) VALUES
('João Silva', '63999999999', 'Rua A, Centro'),
('Maria Souza', '63988888888', 'Rua B, Centro');

INSERT INTO produto (nome, preco, descricao) VALUES
('Hamburguer', 15.00, 'Hamburguer artesanal'),
('Pizza', 40.00, 'Pizza grande'),
('Refrigerante', 6.00, 'Lata 350ml');

INSERT INTO entregador (nome, telefone, id_usuario) VALUES
('Carlos Motoboy', '63977777777', 2),
('Ana Delivery', '63966666666', 3);

INSERT INTO pedido (id_cliente, id_entregador, status) VALUES
(1, 1, 'pendente');

INSERT INTO item_pedido (id_pedido, id_produto, quantidade, preco_unitario) VALUES
(1, 1, 2, 15.00),
(1, 3, 1, 6.00);