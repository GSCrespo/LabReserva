-- =====================================================================
-- LabReserva - schema.sql (MySQL 8)
-- Pode ser executado quantas vezes quiser: recria as tabelas do zero.
-- =====================================================================
CREATE DATABASE IF NOT EXISTS labreserva
  CHARACTER SET utf8mb4;
USE labreserva;

DROP TABLE IF EXISTS reservas;
DROP TABLE IF EXISTS laboratorios;
DROP TABLE IF EXISTS usuarios;

-- ---------------------------------------------------------------------
-- Tabelas
-- ---------------------------------------------------------------------
CREATE TABLE usuarios (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  nome       VARCHAR(100) NOT NULL,
  email      VARCHAR(150) NOT NULL,
  -- formato: pbkdf2$iteracoes$salt(base64)$hash(base64)  (PBKDF2-HMAC-SHA256)
  senha_hash VARCHAR(255) NOT NULL,
  perfil     ENUM('ALUNO','PROFESSOR','ADMIN') NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uk_usuarios_email UNIQUE (email)
) ENGINE=InnoDB;

CREATE TABLE laboratorios (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  codigo     VARCHAR(20)  NOT NULL,
  nome       VARCHAR(100) NOT NULL,
  capacidade INT          NOT NULL,
  recursos   VARCHAR(255),
  ativo      BOOLEAN      NOT NULL DEFAULT TRUE,
  PRIMARY KEY (id),
  CONSTRAINT uk_laboratorios_codigo UNIQUE (codigo),
  CONSTRAINT ck_laboratorios_capacidade CHECK (capacidade > 0)
) ENGINE=InnoDB;

CREATE TABLE reservas (
  id                 BIGINT       NOT NULL AUTO_INCREMENT,
  laboratorio_id     BIGINT       NOT NULL,
  usuario_id         BIGINT       NOT NULL,
  data               DATE         NOT NULL,
  hora_inicio        TIME         NOT NULL,
  hora_fim           TIME         NOT NULL,
  participantes      INT          NOT NULL,
  finalidade         VARCHAR(200) NOT NULL,
  status             ENUM('PENDENTE','CONFIRMADA','RECUSADA','CANCELADA') NOT NULL,
  criada_em          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  grupo_recorrencia  CHAR(36)     NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_reservas_laboratorio FOREIGN KEY (laboratorio_id) REFERENCES laboratorios (id),
  CONSTRAINT fk_reservas_usuario     FOREIGN KEY (usuario_id)     REFERENCES usuarios (id),
  CONSTRAINT ck_reservas_horario       CHECK (hora_fim > hora_inicio),
  CONSTRAINT ck_reservas_participantes CHECK (participantes > 0),
  INDEX idx_reservas_agenda  (laboratorio_id, data),
  INDEX idx_reservas_usuario (usuario_id),
  INDEX idx_reservas_status  (status),
  INDEX idx_reservas_grupo   (grupo_recorrencia)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Dados de teste
-- Senhas de teste (NAO sao senhas reais): admin123, prof123, aluno123
-- ---------------------------------------------------------------------
INSERT INTO usuarios (id, nome, email, senha_hash, perfil) VALUES
 (1, 'Ana Administradora', 'admin@ifsp.edu.br',  'pbkdf2$120000$bGFicmVzZXJ2YS1hZG1pbjAx$ZAv9ps/sy3dS0Wa/JSj3eiPX1ddyiQEFBJegow1WxPw=', 'ADMIN'),
 (2, 'Paulo Professor',    'paulo@ifsp.edu.br',  'pbkdf2$120000$bGFicmVzZXJ2YS1wcm9mMDE=$+GnGA87n3xsiP4tRH5lWAb7xudyCon/bonZ1JGskgRs=',   'PROFESSOR'),
 (3, 'Patricia Professora','patricia@ifsp.edu.br','pbkdf2$120000$bGFicmVzZXJ2YS1wcm9mMDI=$2IV6GjQJk/ZG7JWW9u+JJKt7auvr3hqphZO7fG6WdhI=', 'PROFESSOR'),
 (4, 'Alice Aluna',        'alice@aluno.ifsp.edu.br', 'pbkdf2$120000$bGFicmVzZXJ2YS1hbHVubzAx$kiPZza51Mv2eGSCg+QrwpP3q58+rfgeoYQjjRO0L33c=', 'ALUNO'),
 (5, 'Bruno Aluno',        'bruno@aluno.ifsp.edu.br', 'pbkdf2$120000$bGFicmVzZXJ2YS1hbHVubzAy$zC3D68rPkuHT479ZP70GlayDsSh8AViOFCOsOIrFb1A=', 'ALUNO'),
 (6, 'Carla Aluna',        'carla@aluno.ifsp.edu.br', 'pbkdf2$120000$bGFicmVzZXJ2YS1hbHVubzAz$NPYlY0PxFOegMxJtBB7R39FbfYcNmmX8psb8Wg90+g8=', 'ALUNO');

INSERT INTO laboratorios (id, codigo, nome, capacidade, recursos, ativo) VALUES
 (1, 'LAB01', 'Laboratório de Informática 1', 30, '30 computadores, projetor', TRUE),
 (2, 'LAB02', 'Laboratório de Informática 2', 25, '25 computadores, lousa digital', TRUE),
 (3, 'LAB03', 'Laboratório de Redes',          20, 'Switches, roteadores e bancadas', TRUE),
 (4, 'LAB04', 'Laboratório de Hardware',      40, 'Bancadas e ferramentas (em reforma)', FALSE);

-- Datas relativas a hoje, sempre em dias úteis:
--   @ant_seg  = segunda-feira da semana passada (passado)
--   @prox_seg = próxima segunda-feira (futuro, dentro de 30 dias)
SET @ant_seg  = DATE_SUB(CURDATE(), INTERVAL (WEEKDAY(CURDATE()) + 7) DAY);
SET @prox_seg = DATE_ADD(CURDATE(), INTERVAL (7 - WEEKDAY(CURDATE())) DAY);

INSERT INTO reservas
 (laboratorio_id, usuario_id, data, hora_inicio, hora_fim, participantes, finalidade, status, criada_em, grupo_recorrencia) VALUES
 -- Passadas, em todos os status
 (1, 2, @ant_seg,                          '08:00', '10:00', 25, 'Aula de Banco de Dados',              'CONFIRMADA', NOW(), NULL),
 (2, 4, DATE_ADD(@ant_seg, INTERVAL 1 DAY), '14:00', '16:00', 10, 'Estudo em grupo de Algoritmos',       'CONFIRMADA', NOW(), NULL),
 (2, 5, DATE_ADD(@ant_seg, INTERVAL 1 DAY), '10:00', '12:00',  5, 'Reunião do grupo de pesquisa',        'PENDENTE',   NOW(), NULL),
 (1, 5, DATE_ADD(@ant_seg, INTERVAL 2 DAY), '10:00', '12:00',  8, 'Projeto de Desenvolvimento Web',      'RECUSADA',   NOW(), NULL),
 (3, 6, DATE_ADD(@ant_seg, INTERVAL 3 DAY), '19:00', '21:00', 12, 'Revisão para a prova de Redes',       'CANCELADA',  NOW(), NULL),
 (3, 3, DATE_ADD(@ant_seg, INTERVAL 4 DAY), '09:00', '12:00', 18, 'Aula prática de Redes',               'CONFIRMADA', NOW(), NULL),
 -- Futuras: recorrência semanal de 3 semanas (mesmo grupo)
 (1, 2, @prox_seg,                          '08:00', '10:00', 28, 'Aula de Banco de Dados',              'CONFIRMADA', NOW(), '11111111-2222-3333-4444-555555555555'),
 (1, 2, DATE_ADD(@prox_seg, INTERVAL 7 DAY),  '08:00', '10:00', 28, 'Aula de Banco de Dados',            'CONFIRMADA', NOW(), '11111111-2222-3333-4444-555555555555'),
 (1, 2, DATE_ADD(@prox_seg, INTERVAL 14 DAY), '08:00', '10:00', 28, 'Aula de Banco de Dados',            'CONFIRMADA', NOW(), '11111111-2222-3333-4444-555555555555'),
 -- Futuras avulsas (Alice já está no limite de 2 reservas futuras ativas)
 (2, 4, DATE_ADD(@prox_seg, INTERVAL 1 DAY), '14:00', '16:00', 10, 'Estudo em grupo de Algoritmos',      'PENDENTE',   NOW(), NULL),
 (2, 4, DATE_ADD(@prox_seg, INTERVAL 2 DAY), '16:00', '18:00',  6, 'Monitoria de Estrutura de Dados',    'CONFIRMADA', NOW(), NULL),
 (3, 5, DATE_ADD(@prox_seg, INTERVAL 1 DAY), '19:00', '21:00', 15, 'Ensaio de apresentação do TCC',      'PENDENTE',   NOW(), NULL),
 (1, 6, DATE_ADD(@prox_seg, INTERVAL 3 DAY), '10:00', '12:00', 10, 'Oficina de Git',                     'RECUSADA',   NOW(), NULL),
 (3, 3, DATE_ADD(@prox_seg, INTERVAL 2 DAY), '13:00', '15:00', 20, 'Aula de Redes de Computadores',      'CANCELADA',  NOW(), NULL),
 (1, 1, DATE_ADD(@prox_seg, INTERVAL 4 DAY), '18:00', '20:00', 15, 'Reunião da coordenação',             'CONFIRMADA', NOW(), NULL);
