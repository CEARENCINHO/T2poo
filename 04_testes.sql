USE sga;

CALL sp_matricular_aluno(16, 6);

CALL sp_matricular_aluno(8, 3);

CALL sp_matricular_aluno(9, 4);

CALL sp_lancar_notas(16, 11, 8, 0);

CALL sp_matricular_aluno(7, 4);
SELECT * FROM matricula WHERE id_aluno = 7 AND id_turma = 4;

CALL sp_lancar_notas(37, 5, 6, 2);
SELECT n1, n2, media_final, situacao FROM matricula WHERE id_matricula = 37;

CALL sp_lancar_exame(37, 6);
SELECT n1, n2, exame, media_final, situacao FROM matricula WHERE id_matricula = 37;

CALL sp_lancar_notas(31, 9, 9, 9);
SELECT n1, n2, faltas, fn_frequencia(31) AS frequencia, situacao FROM matricula WHERE id_matricula = 31;

UPDATE matricula SET n2 = 8 WHERE id_matricula = 17;
SELECT * FROM log_nota;

SELECT * FROM vw_boletim;
SELECT * FROM vw_turmas_lotacao;
SELECT * FROM vw_desempenho_turma;

CALL sp_historico_aluno(1);
