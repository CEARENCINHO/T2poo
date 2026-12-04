USE sga;

INSERT INTO curso (id_curso, nome, carga_horaria_total, turno) VALUES
(1, 'Engenharia da Computação', 3600, 'Noturno'),
(2, 'Sistemas de Informação', 3000, 'Noturno'),
(3, 'Administração', 3000, 'Matutino');

INSERT INTO professor (id_professor, nome, cpf, email, titulacao, data_admissao) VALUES
(1, 'Jean Zahn', '10433218100', 'jean.zahn@fastech.edu.br', 'Doutor', '2015-02-01'),
(2, 'João Ricardo', '96001338914', 'joao.ricardo@fastech.edu.br', 'Mestre', '2018-03-12'),
(3, 'Ramilton', '08386379499', 'ramilton@fastech.edu.br', 'Mestre', '2019-08-05'),
(4, 'Américo', '02654235114', 'americo@fastech.edu.br', 'Doutor', '2016-07-20'),
(5, 'Wellington', '16155940789', 'wellington@fastech.edu.br', 'Especialista', '2021-02-15');

INSERT INTO disciplina (id_disciplina, id_curso, nome, carga_horaria, periodo) VALUES
(1, 1, 'Algoritmos', 80, 1),
(2, 1, 'Programação Orientada a Objetos', 80, 2),
(3, 1, 'Banco de Dados', 80, 3),
(4, 1, 'Estrutura de Dados', 80, 3),
(5, 2, 'Lógica de Programação', 60, 1),
(6, 2, 'Engenharia de Software', 60, 2),
(7, 3, 'Introdução à Administração', 60, 1);

INSERT INTO pre_requisito (id_disciplina, id_disciplina_requisito) VALUES
(2, 1),
(3, 1),
(4, 2),
(6, 5);

INSERT INTO aluno (id_aluno, ra, nome, cpf, email, data_nascimento, id_curso, status) VALUES
(1, '20260001', 'Kaio Richartz Amaral', '81618495950', 'kaio.amaral@aluno.fastech.edu.br', '2005-03-14', 1, 'Ativo'),
(2, '20260002', 'Otávio Ribeiro Pereira', '31034131656', 'otavio.pereira@aluno.fastech.edu.br', '2004-11-02', 1, 'Ativo'),
(3, '20260003', 'John Marley', '47525534144', 'john.marley@aluno.fastech.edu.br', '2005-07-21', 1, 'Ativo'),
(4, '20260004', 'João Hellman', '92832764851', 'joao.hellman@aluno.fastech.edu.br', '2003-09-30', 1, 'Ativo'),
(5, '20260005', 'Elias', '35030564160', 'elias@aluno.fastech.edu.br', '2005-01-08', 1, 'Ativo'),
(6, '20260006', 'José', '39537672409', 'jose@aluno.fastech.edu.br', '2004-05-17', 1, 'Ativo'),
(7, '20260007', 'Ângelo', '23884969692', 'angelo@aluno.fastech.edu.br', '2005-12-03', 1, 'Ativo'),
(8, '20260008', 'Felipe Bianchini', '53287101269', 'felipe.bianchini@aluno.fastech.edu.br', '2004-02-25', 1, 'Ativo'),
(9, '20260009', 'Nathan', '26916697857', 'nathan@aluno.fastech.edu.br', '2003-08-11', 1, 'Trancado'),
(10, '20260010', 'Lucas Pereira', '48018451427', 'lucas.pereira@aluno.fastech.edu.br', '2001-04-19', 1, 'Formado'),
(11, '20260011', 'Lucas Gonzato', '62704828105', 'lucas.gonzato@aluno.fastech.edu.br', '2005-06-09', 2, 'Ativo'),
(12, '20260012', 'Cristiano Ronaldo', '48932528870', 'cristiano.ronaldo@aluno.fastech.edu.br', '2004-10-27', 2, 'Ativo'),
(13, '20260013', 'Lionel Messi', '09570154373', 'lionel.messi@aluno.fastech.edu.br', '2005-02-13', 2, 'Ativo'),
(14, '20260014', 'Neymar Junior', '03911718284', 'neymar.junior@aluno.fastech.edu.br', '2004-12-22', 2, 'Ativo'),
(15, '20260015', 'Ronaldinho Gaúcho', '27824896315', 'ronaldinho.gaucho@aluno.fastech.edu.br', '2003-03-05', 2, 'Ativo'),
(16, '20260016', 'Benzema', '83465787170', 'benzema@aluno.fastech.edu.br', '2005-09-16', 2, 'Ativo'),
(17, '20260017', 'Harry Kane', '33150983959', 'harry.kane@aluno.fastech.edu.br', '2004-07-07', 3, 'Ativo'),
(18, '20260018', 'Vinícius Jr', '30103105107', 'vinicius.jr@aluno.fastech.edu.br', '2005-04-28', 3, 'Ativo'),
(19, '20260019', 'Cafu', '83473829994', 'cafu@aluno.fastech.edu.br', '2004-01-31', 3, 'Ativo'),
(20, '20260020', 'Roberto Carlos', '73763116532', 'roberto.carlos@aluno.fastech.edu.br', '2005-10-10', 3, 'Ativo');

INSERT INTO turma (id_turma, id_disciplina, id_professor, semestre, vagas, total_aulas) VALUES
(1, 1, 1, '2026.1', 40, 40),
(2, 5, 4, '2026.1', 40, 30),
(3, 2, 2, '2026.2', 40, 40),
(4, 3, 3, '2026.2', 40, 40),
(5, 6, 5, '2026.2', 30, 30),
(6, 7, 5, '2026.2', 4, 30);

INSERT INTO matricula (id_matricula, id_aluno, id_turma, data_matricula,
                       n1, n2, exame, faltas, media_final, situacao) VALUES
(1, 1, 1, '2026-02-10', 8.0, 9.0, NULL, 2, 8.50, 'Aprovado'),
(2, 2, 1, '2026-02-10', 7.0, 7.5, NULL, 4, 7.25, 'Aprovado'),
(3, 3, 1, '2026-02-10', 6.0, 5.0, 6.0, 3, 5.75, 'Aprovado'),
(4, 4, 1, '2026-02-10', 9.5, 9.0, NULL, 0, 9.25, 'Aprovado'),
(5, 5, 1, '2026-02-10', 5.0, 6.0, 7.0, 5, 6.25, 'Aprovado'),
(6, 6, 1, '2026-02-10', 7.0, 8.0, NULL, 6, 7.50, 'Aprovado'),
(7, 7, 1, '2026-02-10', 6.5, 7.5, NULL, 2, 7.00, 'Aprovado'),
(8, 8, 1, '2026-02-10', 3.0, 4.0, NULL, 4, 3.50, 'Reprovado por nota'),
(9, 9, 1, '2026-02-10', 8.0, 7.0, NULL, 1, 7.50, 'Aprovado'),
(10, 11, 2, '2026-02-10', 8.0, 8.0, NULL, 2, 8.00, 'Aprovado'),
(11, 12, 2, '2026-02-10', 6.0, 7.0, 5.0, 3, 5.75, 'Aprovado'),
(12, 13, 2, '2026-02-10', 5.0, 4.0, 4.0, 6, 4.25, 'Reprovado por nota'),
(13, 14, 2, '2026-02-10', 9.0, 8.0, NULL, 0, 8.50, 'Aprovado'),
(14, 15, 2, '2026-02-10', 7.0, 7.0, NULL, 4, 7.00, 'Aprovado'),
(15, 16, 2, '2026-02-10', 9.0, 8.0, NULL, 10, 8.50, 'Reprovado por falta'),
(16, 1, 3, '2026-08-05', 9.0, 8.5, NULL, 2, 8.75, 'Aprovado'),
(17, 2, 3, '2026-08-05', 6.0, 6.0, NULL, 4, 6.00, 'Em exame'),
(18, 3, 3, '2026-08-05', 7.0, 8.0, NULL, 1, 7.50, 'Aprovado'),
(19, 4, 3, '2026-08-05', 10.0, 9.5, NULL, 0, 9.75, 'Aprovado'),
(20, 5, 3, '2026-08-05', 4.0, 5.0, NULL, 6, 4.50, 'Em exame'),
(21, 6, 3, '2026-08-05', 2.0, 3.0, NULL, 8, 2.50, 'Reprovado por nota'),
(22, 7, 3, '2026-08-05', 8.0, NULL, NULL, 3, NULL, 'Cursando'),
(23, 1, 4, '2026-08-05', 7.0, 8.0, NULL, 4, 7.50, 'Aprovado'),
(24, 2, 4, '2026-08-05', 5.0, 6.0, NULL, 2, 5.50, 'Em exame'),
(25, 3, 4, '2026-08-05', 8.0, 7.0, NULL, 3, 7.50, 'Aprovado'),
(26, 4, 4, '2026-08-05', 9.0, 9.0, NULL, 14, 9.00, 'Reprovado por falta'),
(27, 5, 4, '2026-08-05', 3.0, 2.0, NULL, 1, 2.50, 'Reprovado por nota'),
(28, 6, 4, '2026-08-05', 6.0, 8.0, NULL, 0, 7.00, 'Aprovado'),
(29, 11, 5, '2026-08-05', 8.0, 7.0, NULL, 2, 7.50, 'Aprovado'),
(30, 12, 5, '2026-08-05', 5.0, 5.0, NULL, 3, 5.00, 'Em exame'),
(31, 14, 5, '2026-08-05', 9.0, 10.0, NULL, 0, 9.50, 'Aprovado'),
(32, 15, 5, '2026-08-05', 3.5, 4.0, NULL, 5, 3.75, 'Reprovado por nota'),
(33, 17, 6, '2026-08-05', 7.0, 7.0, NULL, 1, 7.00, 'Aprovado'),
(34, 18, 6, '2026-08-05', NULL, NULL, NULL, 2, NULL, 'Cursando'),
(35, 19, 6, '2026-08-05', 5.0, 6.0, NULL, 4, 5.50, 'Em exame'),
(36, 20, 6, '2026-08-05', 8.0, 9.0, NULL, 0, 8.50, 'Aprovado');
