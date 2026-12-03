USE sga;

DELIMITER $$

CREATE FUNCTION fn_calcular_media(p_n1 DECIMAL(4,2), p_n2 DECIMAL(4,2), p_exame DECIMAL(4,2))
RETURNS DECIMAL(4,2)
DETERMINISTIC
BEGIN
    IF p_exame IS NULL THEN
        RETURN (p_n1 + p_n2) / 2;
    ELSE
        RETURN ((p_n1 + p_n2) / 2 + p_exame) / 2;
    END IF;
END$$

CREATE FUNCTION fn_frequencia(p_id_matricula INT)
RETURNS DECIMAL(5,2)
READS SQL DATA
BEGIN
    DECLARE v_frequencia DECIMAL(5,2);

    SELECT (t.total_aulas - m.faltas) * 100 / t.total_aulas
      INTO v_frequencia
      FROM matricula m
      JOIN turma t ON t.id_turma = m.id_turma
     WHERE m.id_matricula = p_id_matricula;

    RETURN v_frequencia;
END$$

CREATE FUNCTION fn_situacao(p_id_matricula INT)
RETURNS VARCHAR(25)
READS SQL DATA
BEGIN
    DECLARE v_n1 DECIMAL(4,2);
    DECLARE v_n2 DECIMAL(4,2);
    DECLARE v_exame DECIMAL(4,2);
    DECLARE v_media DECIMAL(4,2);

    SELECT n1, n2, exame INTO v_n1, v_n2, v_exame
      FROM matricula
     WHERE id_matricula = p_id_matricula;

    SET v_media = fn_calcular_media(v_n1, v_n2, v_exame);

    IF v_n1 IS NULL OR v_n2 IS NULL THEN
        RETURN 'Cursando';
    ELSEIF fn_frequencia(p_id_matricula) < 75 THEN
        RETURN 'Reprovado por falta';
    ELSEIF v_exame IS NOT NULL AND v_media >= 5 THEN
        RETURN 'Aprovado';
    ELSEIF v_exame IS NOT NULL THEN
        RETURN 'Reprovado por nota';
    ELSEIF v_media >= 7 THEN
        RETURN 'Aprovado';
    ELSEIF v_media >= 4 THEN
        RETURN 'Em exame';
    ELSE
        RETURN 'Reprovado por nota';
    END IF;
END$$

DELIMITER ;

CREATE VIEW vw_boletim AS
SELECT a.id_aluno,
       a.nome AS aluno,
       a.ra,
       d.nome AS disciplina,
       t.semestre,
       m.n1,
       m.n2,
       m.exame,
       m.media_final,
       m.faltas,
       m.situacao
  FROM matricula m
  JOIN aluno a ON a.id_aluno = m.id_aluno
  JOIN turma t ON t.id_turma = m.id_turma
  JOIN disciplina d ON d.id_disciplina = t.id_disciplina;

CREATE VIEW vw_turmas_lotacao AS
SELECT t.id_turma AS turma,
       d.nome AS disciplina,
       p.nome AS professor,
       t.vagas,
       COUNT(m.id_matricula) AS matriculados,
       t.vagas - COUNT(m.id_matricula) AS vagas_restantes,
       ROUND(COUNT(m.id_matricula) * 100 / t.vagas, 2) AS percentual_ocupacao
  FROM turma t
  JOIN disciplina d ON d.id_disciplina = t.id_disciplina
  JOIN professor p ON p.id_professor = t.id_professor
  LEFT JOIN matricula m ON m.id_turma = t.id_turma
 GROUP BY t.id_turma, d.nome, p.nome, t.vagas;

CREATE VIEW vw_desempenho_turma AS
SELECT t.id_turma AS turma,
       d.nome AS disciplina,
       ROUND(AVG(m.media_final), 2) AS media_turma,
       MAX(m.media_final) AS maior_nota,
       MIN(m.media_final) AS menor_nota,
       ROUND(SUM(m.situacao = 'Aprovado') * 100 / COUNT(*), 2) AS perc_aprovados,
       ROUND(SUM(m.situacao LIKE 'Reprovado%') * 100 / COUNT(*), 2) AS perc_reprovados
  FROM turma t
  JOIN disciplina d ON d.id_disciplina = t.id_disciplina
  JOIN matricula m ON m.id_turma = t.id_turma
 GROUP BY t.id_turma, d.nome;

DELIMITER $$

CREATE TRIGGER trg_valida_vagas
BEFORE INSERT ON matricula
FOR EACH ROW
BEGIN
    DECLARE v_vagas INT;
    DECLARE v_matriculados INT;

    SELECT vagas INTO v_vagas FROM turma WHERE id_turma = NEW.id_turma;
    SELECT COUNT(*) INTO v_matriculados FROM matricula WHERE id_turma = NEW.id_turma;

    IF v_matriculados >= v_vagas THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Turma lotada.';
    END IF;
END$$

CREATE TRIGGER trg_atualiza_situacao
BEFORE UPDATE ON matricula
FOR EACH ROW
BEGIN
    DECLARE v_total_aulas INT;
    DECLARE v_frequencia DECIMAL(5,2);

    SELECT total_aulas INTO v_total_aulas FROM turma WHERE id_turma = NEW.id_turma;
    SET v_frequencia = (v_total_aulas - NEW.faltas) * 100 / v_total_aulas;

    SET NEW.media_final = fn_calcular_media(NEW.n1, NEW.n2, NEW.exame);

    IF NEW.n1 IS NULL OR NEW.n2 IS NULL THEN
        SET NEW.situacao = 'Cursando';
    ELSEIF v_frequencia < 75 THEN
        SET NEW.situacao = 'Reprovado por falta';
    ELSEIF NEW.exame IS NOT NULL AND NEW.media_final >= 5 THEN
        SET NEW.situacao = 'Aprovado';
    ELSEIF NEW.exame IS NOT NULL THEN
        SET NEW.situacao = 'Reprovado por nota';
    ELSEIF NEW.media_final >= 7 THEN
        SET NEW.situacao = 'Aprovado';
    ELSEIF NEW.media_final >= 4 THEN
        SET NEW.situacao = 'Em exame';
    ELSE
        SET NEW.situacao = 'Reprovado por nota';
    END IF;
END$$

CREATE TRIGGER trg_auditoria_nota
AFTER UPDATE ON matricula
FOR EACH ROW
BEGIN
    IF NOT (NEW.n1 <=> OLD.n1) THEN
        INSERT INTO log_nota (id_matricula, campo, valor_antigo, valor_novo, usuario)
        VALUES (NEW.id_matricula, 'n1', OLD.n1, NEW.n1, USER());
    END IF;

    IF NOT (NEW.n2 <=> OLD.n2) THEN
        INSERT INTO log_nota (id_matricula, campo, valor_antigo, valor_novo, usuario)
        VALUES (NEW.id_matricula, 'n2', OLD.n2, NEW.n2, USER());
    END IF;

    IF NOT (NEW.exame <=> OLD.exame) THEN
        INSERT INTO log_nota (id_matricula, campo, valor_antigo, valor_novo, usuario)
        VALUES (NEW.id_matricula, 'exame', OLD.exame, NEW.exame, USER());
    END IF;
END$$

CREATE PROCEDURE sp_matricular_aluno(p_id_aluno INT, p_id_turma INT)
BEGIN
    DECLARE v_status VARCHAR(10);
    DECLARE v_vagas INT;
    DECLARE v_matriculados INT;
    DECLARE v_disciplina INT;
    DECLARE v_pendentes INT;

    SELECT status INTO v_status FROM aluno WHERE id_aluno = p_id_aluno;

    IF v_status <> 'Ativo' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Aluno trancado ou formado não pode se matricular.';
    END IF;

    SELECT vagas, id_disciplina INTO v_vagas, v_disciplina FROM turma WHERE id_turma = p_id_turma;
    SELECT COUNT(*) INTO v_matriculados FROM matricula WHERE id_turma = p_id_turma;

    IF v_matriculados >= v_vagas THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Turma lotada.';
    END IF;

    SELECT COUNT(*) INTO v_pendentes
      FROM pre_requisito
     WHERE id_disciplina = v_disciplina
       AND id_disciplina_requisito NOT IN (
           SELECT t.id_disciplina
             FROM matricula m
             JOIN turma t ON t.id_turma = m.id_turma
            WHERE m.id_aluno = p_id_aluno
              AND m.situacao = 'Aprovado');

    IF v_pendentes > 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Aluno não foi aprovado nos pré-requisitos.';
    END IF;

    INSERT INTO matricula (id_aluno, id_turma, data_matricula)
    VALUES (p_id_aluno, p_id_turma, CURDATE());
END$$

CREATE PROCEDURE sp_lancar_notas(p_id_matricula INT, p_n1 DECIMAL(4,2), p_n2 DECIMAL(4,2), p_faltas INT)
BEGIN
    UPDATE matricula
       SET n1 = p_n1,
           n2 = p_n2,
           faltas = p_faltas
     WHERE id_matricula = p_id_matricula;
END$$

CREATE PROCEDURE sp_lancar_exame(p_id_matricula INT, p_exame DECIMAL(4,2))
BEGIN
    DECLARE v_situacao VARCHAR(25);

    SELECT situacao INTO v_situacao FROM matricula WHERE id_matricula = p_id_matricula;

    IF v_situacao <> 'Em exame' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Exame só pode ser lançado para aluno em exame.';
    END IF;

    UPDATE matricula
       SET exame = p_exame
     WHERE id_matricula = p_id_matricula;
END$$

CREATE PROCEDURE sp_historico_aluno(p_id_aluno INT)
BEGIN
    SELECT *
      FROM vw_boletim
     WHERE id_aluno = p_id_aluno
     ORDER BY semestre;
END$$

DELIMITER ;
