CREATE TABLE topicos (
     id BIGINT NOT NULL AUTO_INCREMENT,
     titulo VARCHAR(255),
     mensaje VARCHAR(255),
     fecha_creacion DATETIME,
     curso VARCHAR(255),
     usuario_id BIGINT,

     PRIMARY KEY (id),

     CONSTRAINT fk_topico_usuario
         FOREIGN KEY (usuario_id)
             REFERENCES usuarios(id)

);