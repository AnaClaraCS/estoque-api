CREATE TABLE Produtos (
    id UUID PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    preco DECIMAL(10, 2) NULL,
    quantidade INT NULL,
    fornecedor_id UUID NOT NULL,
    FOREIGN KEY (fornecedor_id) REFERENCES fornecedores(id)
);