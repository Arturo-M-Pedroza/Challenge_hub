CREATE TABLE usuarios (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          nombre VARCHAR(255) NOT NULL,
                          login VARCHAR(255) NOT NULL UNIQUE,
                          clave VARCHAR(255) NOT NULL
);