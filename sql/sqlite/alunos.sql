CREATE TABLE IF NOT EXISTS alunos (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE,
    matricula TEXT NOT NULL UNIQUE,
    cep TEXT,
    logradouro TEXT,
    cidade TEXT,
    uf TEXT
);
