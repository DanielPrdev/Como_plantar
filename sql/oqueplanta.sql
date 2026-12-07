DROP DATABASE IF EXISTS oqueplanta;

CREATE DATABASE oqueplanta
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE oqueplanta;

CREATE TABLE usuarios (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nome VARCHAR(150) NOT NULL,
  email VARCHAR(255) NOT NULL UNIQUE,
  senha_hash VARCHAR(255) NOT NULL,
  localizacao VARCHAR(255),
  latitude DECIMAL(10,8),
  longitude DECIMAL(11,8),
  regiao_id BIGINT NULL,
  criado_em DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE plantas (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nome_comum VARCHAR(200) NOT NULL,
  nome_cientifico VARCHAR(250),
  descricao TEXT,
  rega VARCHAR(100),
  luz_solar VARCHAR(100),
  tipo_solo VARCHAR(150),
  tipo_vaso VARCHAR(100),
  dificuldade VARCHAR(50),
  imagem_url TEXT,
  comestivel BOOLEAN DEFAULT FALSE,
  toxica BOOLEAN DEFAULT FALSE,
  ativo BOOLEAN DEFAULT TRUE,
  temp_min_ideal DECIMAL(4,1),
  temp_max_ideal DECIMAL(4,1),
  necessidade_agua ENUM('BAIXA','MEDIA','ALTA'),
  necessidade_sol ENUM('PLENO','MEIA_SOMBRA','DIFUSA'),
  ph_min DECIMAL(3,1),
  ph_max DECIMAL(3,1),
  drenagem ENUM('BOA','UMIDA'),
  fertilidade_exigida ENUM('BAIXA','MEDIA','ALTA'),
  criado_em DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE regioes (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  cidade VARCHAR(150) NOT NULL,
  uf CHAR(2) NOT NULL,
  codigo_ibge VARCHAR(7) UNIQUE,
  latitude DECIMAL(10,8),
  longitude DECIMAL(11,8),
  bioma VARCHAR(60),
  koppen VARCHAR(5),
  solo_classe VARCHAR(100),
  solo_ph_min DECIMAL(3,1),
  solo_ph_max DECIMAL(3,1),
  solo_fertilidade ENUM('BAIXA','MEDIA','ALTA'),
  solo_drenagem ENUM('BOA','UMIDA'),
  solo_textura VARCHAR(60),
  fonte TEXT
);

ALTER TABLE usuarios
  ADD FOREIGN KEY (regiao_id) REFERENCES regioes(id);

CREATE TABLE regioes_clima_mensal (
  regiao_id BIGINT NOT NULL,
  mes TINYINT NOT NULL,
  tmin DECIMAL(4,1),
  tmax DECIMAL(4,1),
  chuva_mm DECIMAL(6,1),
  horas_sol DECIMAL(3,1),
  PRIMARY KEY (regiao_id, mes),
  FOREIGN KEY (regiao_id) REFERENCES regioes(id) ON DELETE CASCADE
);

CREATE TABLE plantas_ambientes (
  planta_id BIGINT NOT NULL,
  ambiente ENUM('VASO','VARANDA','QUINTAL','JARDIM') NOT NULL,
  PRIMARY KEY (planta_id, ambiente),
  FOREIGN KEY (planta_id) REFERENCES plantas(id) ON DELETE CASCADE
);

CREATE TABLE plantios (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  usuario_id BIGINT NOT NULL,
  planta_id BIGINT NOT NULL,
  local ENUM('VASO','VARANDA','QUINTAL','JARDIM') NOT NULL,
  data_plantio DATE NOT NULL,
  quantidade INT NOT NULL,
  observacoes TEXT,
  criado_em DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
  FOREIGN KEY (planta_id) REFERENCES plantas(id)
);


CREATE TABLE faq_plantas (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  planta_id BIGINT NOT NULL,
  pergunta TEXT NOT NULL,
  resposta TEXT NOT NULL,
  FOREIGN KEY (planta_id) REFERENCES plantas(id) ON DELETE CASCADE
);

CREATE TABLE cache_meteorologico (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  usuario_id BIGINT NOT NULL,
  temperatura DECIMAL(5,2),
  precipitacao DECIMAL(5,2),
  umidade DECIMAL(5,2),
  condicao_tempo VARCHAR(100),
  consultado_em DATETIME DEFAULT CURRENT_TIMESTAMP,
  expira_em DATETIME NOT NULL,
  FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
);
