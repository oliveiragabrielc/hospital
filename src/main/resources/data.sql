-- =============================
-- Tabela de papéis
-- =============================
CREATE TABLE IF NOT EXISTS papeis (
    id INT PRIMARY KEY,
    categoria VARCHAR(50) NOT NULL
);

-- =============================
-- Inserindo papéis
-- =============================
INSERT INTO papeis (id, categoria) VALUES (1, 'MEDICO');
INSERT INTO papeis (id, categoria) VALUES (2, 'ENFERMEIRO');
INSERT INTO papeis (id, categoria) VALUES (3, 'PACIENTE');

-- =============================
-- Tabela de usuários
-- =============================
CREATE TABLE IF NOT EXISTS usuario (
    id INT PRIMARY KEY,
    nome VARCHAR(50) NOT NULL UNIQUE,
    senha VARCHAR(100) NOT NULL,
    papel_id INT NOT NULL,
    CONSTRAINT fk_papel FOREIGN KEY (papel_id) REFERENCES papeis(id)
);

-- =============================
-- Inserindo usuários
-- Senhas codificadas com BCrypt
-- senha original: 123456
-- =============================
INSERT INTO usuario (id, nome, senha, papel_id) VALUES 
(1, 'gabriel', '$2a$10$KBVGOWIzcCPs/YZ/9h4ILO9.S8fqGQOzRg6LjzBwFy7PMMxLBaD6u', 2),
(2, 'ana',    '$2a$10$KBVGOWIzcCPs/YZ/9h4ILO9.S8fqGQOzRg6LjzBwFy7PMMxLBaD6u', 1),
(3, 'paulo',  '$2a$10$KBVGOWIzcCPs/YZ/9h4ILO9.S8fqGQOzRg6LjzBwFy7PMMxLBaD6u', 3);
