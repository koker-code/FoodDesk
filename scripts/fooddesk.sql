
CREATE DATABASE IF NOT EXISTS fooddesk;


    USE fooddesk;

CREATE TABLE cliente (
                         rut             VARCHAR(12)  NOT NULL,
                         nombre_completo VARCHAR(100) NOT NULL,
                         telefono        VARCHAR(9)   NOT NULL,
                         correo          VARCHAR(100) NOT NULL,
                         CONSTRAINT pk_cliente PRIMARY KEY (rut)
);

CREATE TABLE producto (
                          id          INT           NOT NULL AUTO_INCREMENT,
                          nombre      VARCHAR(100)  NOT NULL,
                          descripcion VARCHAR(255),
                          precio      DECIMAL(10,2) NOT NULL,
                          CONSTRAINT pk_producto PRIMARY KEY (id),
                          CONSTRAINT ck_producto_precio CHECK (precio > 0)
);

CREATE TABLE pedido (
                        id             INT          NOT NULL AUTO_INCREMENT,
                        codigo         VARCHAR(7)   NOT NULL,
                        fecha_registro DATETIME     NOT NULL,
                        rut_cliente    VARCHAR(12)  NOT NULL,
                        estado         VARCHAR(30)  NOT NULL,
                        tipo_pedido    VARCHAR(20)  NOT NULL,
                        CONSTRAINT pk_pedido PRIMARY KEY (id),
                        CONSTRAINT uq_pedido_codigo UNIQUE (codigo),
                        CONSTRAINT fk_pedido_cliente FOREIGN KEY (rut_cliente)
                            REFERENCES cliente (rut),
                        CONSTRAINT ck_pedido_estado CHECK (
                            estado IN ('Recibido', 'En preparacion', 'Listo', 'Entregado')
                            ),
                        CONSTRAINT ck_pedido_tipo CHECK (
                            tipo_pedido IN ('Retiro', 'Despacho')
                            )
);

CREATE TABLE detalle_pedido (
                                id          INT NOT NULL AUTO_INCREMENT,
                                id_pedido   INT NOT NULL,
                                id_producto INT NOT NULL,
                                cantidad    INT NOT NULL,
                                CONSTRAINT pk_detalle_pedido PRIMARY KEY (id),
                                CONSTRAINT fk_detalle_pedido FOREIGN KEY (id_pedido)
                                    REFERENCES pedido (id),
                                CONSTRAINT fk_detalle_producto FOREIGN KEY (id_producto)
                                    REFERENCES producto (id),
                                CONSTRAINT ck_detalle_cantidad CHECK (cantidad > 0)
);

CREATE TABLE pedido_retiro (
                               id_pedido             INT          NOT NULL,
                               hora_retiro           DATETIME     NOT NULL,
                               nombre_persona_retira VARCHAR(100) NOT NULL,
                               CONSTRAINT pk_pedido_retiro PRIMARY KEY (id_pedido),
                               CONSTRAINT fk_retiro_pedido FOREIGN KEY (id_pedido)
                                   REFERENCES pedido (id)
);

CREATE TABLE pedido_despacho (
                                 id_pedido     INT          NOT NULL,
                                 direccion     VARCHAR(255) NOT NULL,
                                 distancia_km  DECIMAL(5,2) NOT NULL,
                                 CONSTRAINT pk_pedido_despacho PRIMARY KEY (id_pedido),
                                 CONSTRAINT fk_despacho_pedido FOREIGN KEY (id_pedido)
                                     REFERENCES pedido (id),
                                 CONSTRAINT ck_despacho_distancia CHECK (distancia_km BETWEEN 0.5 AND 20)
);
