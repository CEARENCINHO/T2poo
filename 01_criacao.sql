DROP DATABASE IF EXISTS sga;
CREATE DATABASE sga;
USE sga;

CREATE TABLE curso (
    id_curso INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    carga_horaria_total INT NOT NULL,
    turno VARCHAR(20) NOT NULL,
    CHECK (turno IN ('Matutino', 'Vespertino', 'Noturno'))
);

CREATE TABLE professor (
    id_professor INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cpf CHAR(11) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    titulacao VARCHAR(20) NOT NULL,
    data_admissao DATE NOT NULL
);

CREATE TABLE disciplina (
    id_disciplina INT AUTO_INCREMENT PRIMARY KEY,
    id_curso INT NOT NULL,
    nome VARCHAR(100) NOT NULL,
    carga_horaria INT NOT NULL,
    periodo INT NOT NULL,
    FOREIGN KEY (id_curso) REFERENCES curso (id_curso)
);

CREATE TABLE pre_requisito (
    id_disciplina INT NOT NULL,
    id_disciplina_requisito INT NOT NULL,
    PRIMARY KEY (id_disciplina, id_disciplina_requisito),
    FOREIGN KEY (id_disciplina) REFERENCES disciplina (id_disciplina),
    FOREIGN KEY (id_disciplina_requisito) REFERENCES disciplina (id_disciplina)
);

CREATE TABLE aluno (
    id_aluno INT AUTO_INCREMENT PRIMARY KEY,
    ra VARCHAR(20) NOT NULL UNIQUE,
    nome VARCHAR(100) NOT NULL,
    cpf CHAR(11) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    data_nascimento DATE NOT NULL,
    id_curso INT NOT NULL,
    status VARCHAR(10) NOT NULL DEFAULT 'Ativo',
    FOREIGN KEY (id_curso) REFERENCES curso (id_curso)
);

CREATE TABLE turma (
    id_turma INT AUTO_INCREMENT PRIMARY KEY,
    id_disciplina INT NOT NULL,
    id_professor INT NOT NULL,
    semestre CHAR(6) NOT NULL,
    vagas INT NOT NULL,
    total_aulas INT NOT NULL,
    FOREIGN KEY (id_disciplina) REFERENCES disciplina (id_disciplina),
    FOREIGN KEY (id_professor) REFERENCES professor (id_professor)
);

CREATE TABLE matricula (
    id_matricula INT AUTO_INCREMENT PRIMARY KEY,
    id_aluno INT NOT NULL,
    id_turma INT NOT NULL,
    data_matricula DATE NOT NULL,
    n1 DECIMAL(4,2),
    n2 DECIMAL(4,2),
    exame DECIMAL(4,2),
    faltas INT NOT NULL DEFAULT 0,
    media_final DECIMAL(4,2),
    situacao VARCHAR(25) NOT NULL DEFAULT 'Cursando',
    UNIQUE (id_aluno, id_turma),
    CHECK (n1 BETWEEN 0 AND 10),
    CHECK (n2 BETWEEN 0 AND 10),
    CHECK (exame BETWEEN 0 AND 10),
    FOREIGN KEY (id_aluno) REFERENCES aluno (id_aluno),
    FOREIGN KEY (id_turma) REFERENCES turma (id_turma)
);

CREATE TABLE log_nota (
    id_log INT AUTO_INCREMENT PRIMARY KEY,
    id_matricula INT NOT NULL,
    campo VARCHAR(10) NOT NULL,
    valor_antigo DECIMAL(4,2),
    valor_novo DECIMAL(4,2),
    usuario VARCHAR(100) NOT NULL,
    data_alteracao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_matricula) REFERENCES matricula (id_matricula)
);

CREATE INDEX idx_aluno_nome ON aluno (nome);
CREATE INDEX idx_turma_semestre ON turma (semestre);
