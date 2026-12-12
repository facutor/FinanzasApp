-- =====================================================================
-- V1: esquema inicial (H2). IDs con SECUENCIAS (allocationSize = 1).
-- Ubicación: src/main/resources/db/migration/V1__crear_tablas.sql
-- No editar una vez que haya datos reales: los cambios van en V2, V3...
-- =====================================================================

create sequence categoria_gasto_seq start with 1 increment by 1;
create sequence compra_usd_seq      start with 1 increment by 1;
create sequence gasto_seq           start with 1 increment by 1;
create sequence ingreso_seq         start with 1 increment by 1;
create sequence inversion_seq       start with 1 increment by 1;
create sequence configuracion_seq   start with 1 increment by 1;

-- ---------------------------------------------------------------------
create table configuracion (
                               id                          bigint         not null,
                               dolar_referencia            numeric(19, 4) not null,
                               objetivo_ahorro_mensual_usd numeric(19, 2) not null,
                               primer_mes_resumen          date           not null,
                               meses_proyeccion            integer        not null,
                               constraint pk_configuracion primary key (id),
                               constraint ck_configuracion_fila_unica check (id = 1),
                               constraint ck_configuracion_dolar check (dolar_referencia > 0),
                               constraint ck_configuracion_objetivo check (objetivo_ahorro_mensual_usd >= 0),
                               constraint ck_configuracion_meses check (meses_proyeccion >= 1)
);

insert into configuracion (id, dolar_referencia, objetivo_ahorro_mensual_usd, primer_mes_resumen, meses_proyeccion)
values (1, 1450.0000, 500.00, cast(date_trunc('MONTH', current_date) as date), 12);

-- ---------------------------------------------------------------------
create table categoria_gasto (
                                 id     bigint       not null,
                                 nombre varchar(100) not null,
                                 activa boolean      default true not null,
                                 constraint pk_categoria_gasto primary key (id),
                                 constraint uk_categoria_gasto_nombre unique (nombre)
);

insert into categoria_gasto (id, nombre, activa) values (next value for categoria_gasto_seq, 'Vivienda', true);
insert into categoria_gasto (id, nombre, activa) values (next value for categoria_gasto_seq, 'Servicios', true);
insert into categoria_gasto (id, nombre, activa) values (next value for categoria_gasto_seq, 'Supermercado', true);
insert into categoria_gasto (id, nombre, activa) values (next value for categoria_gasto_seq, 'Transporte', true);
insert into categoria_gasto (id, nombre, activa) values (next value for categoria_gasto_seq, 'Salud', true);
insert into categoria_gasto (id, nombre, activa) values (next value for categoria_gasto_seq, 'Ocio', true);
insert into categoria_gasto (id, nombre, activa) values (next value for categoria_gasto_seq, 'Suscripciones', true);
insert into categoria_gasto (id, nombre, activa) values (next value for categoria_gasto_seq, 'Educación', true);
insert into categoria_gasto (id, nombre, activa) values (next value for categoria_gasto_seq, 'Ropa', true);
insert into categoria_gasto (id, nombre, activa) values (next value for categoria_gasto_seq, 'Impuestos', true);
insert into categoria_gasto (id, nombre, activa) values (next value for categoria_gasto_seq, 'Otros', true);

-- ---------------------------------------------------------------------
create table ingreso (
                         id       bigint         not null,
                         fecha    date           not null,
                         concepto varchar(200)   not null,
                         monto    numeric(19, 2) not null,
                         constraint pk_ingreso primary key (id),
                         constraint ck_ingreso_monto check (monto > 0)
);
create index ix_ingreso_fecha on ingreso (fecha);

-- ---------------------------------------------------------------------
create table gasto (
                       id           bigint         not null,
                       fecha        date           not null,
                       categoria_id bigint         not null,
                       concepto     varchar(200)   not null,
                       monto        numeric(19, 2) not null,
                       constraint pk_gasto primary key (id),
                       constraint fk_gasto_categoria foreign key (categoria_id) references categoria_gasto (id),
                       constraint ck_gasto_monto check (monto > 0)
);
create index ix_gasto_fecha on gasto (fecha);
create index ix_gasto_categoria on gasto (categoria_id);

-- ---------------------------------------------------------------------
-- Activa = fecha_rescate is null (o futura)
create table inversion (
                           id                bigint         not null,
                           nombre            varchar(200)   not null,
                           tipo              varchar(30)    not null,
                           moneda            varchar(3)     not null,
                           capital_invertido numeric(19, 2) not null,
                           fecha_inicio      date           not null,
                           tna               numeric(7, 4)  not null,
                           plazo_dias        integer,
                           fecha_rescate     date,
                           constraint pk_inversion primary key (id),
                           constraint ck_inversion_tipo check (tipo in
                                                               ('FONDO_COMUN', 'PLAZO_FIJO', 'CUENTA_REMUNERADA', 'BONO_CEDEAR', 'CRIPTO', 'EFECTIVO_OTROS')),
                           constraint ck_inversion_moneda check (moneda in ('ARS', 'USD')),
                           constraint ck_inversion_capital check (capital_invertido > 0),
                           constraint ck_inversion_tna check (tna >= 0),
                           constraint ck_inversion_plazo check (plazo_dias is null or plazo_dias > 0),
                           constraint ck_inversion_rescate check (fecha_rescate is null or fecha_rescate >= fecha_inicio)
);
create index ix_inversion_rescate on inversion (fecha_rescate);

-- ---------------------------------------------------------------------
create table compra_usd (
                            id                bigint         not null,
                            fecha             date           not null,
                            usd_comprados     numeric(19, 2) not null,
                            cotizacion_compra numeric(19, 4) not null,
                            inversion_id      bigint,
                            constraint pk_compra_usd primary key (id),
                            constraint fk_compra_usd_inversion foreign key (inversion_id)
                                references inversion (id) on delete set null,
                            constraint ck_compra_usd_cantidad check (usd_comprados > 0),
                            constraint ck_compra_usd_cotizacion check (cotizacion_compra > 0)
);
create index ix_compra_usd_fecha on compra_usd (fecha);
create index ix_compra_usd_inversion on compra_usd (inversion_id);
