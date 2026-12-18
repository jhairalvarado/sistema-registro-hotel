PRAGMA foreign_keys = ON;

CREATE TABLE clientes (
    id_cliente     INTEGER PRIMARY KEY AUTOINCREMENT,
    tipo_documento TEXT,
    num_documento  TEXT NOT NULL UNIQUE,
    nombres        TEXT NOT NULL,
    fecha_nac      TEXT,
    ubicacion      TEXT,
    telefono       TEXT,
    bloqueado      INTEGER DEFAULT 0,
    fecha_creacion TEXT
);

CREATE TABLE usuarios (
    id_usuario     INTEGER PRIMARY KEY AUTOINCREMENT,
    username       TEXT NOT NULL UNIQUE,
    password       TEXT NOT NULL,
    nombres        TEXT,
    rol            TEXT,
    fecha_creacion TEXT,
    ultimo_acceso  TEXT,
    activo         INTEGER DEFAULT 1
);

CREATE TABLE habitaciones (
    id_habitacion INTEGER PRIMARY KEY AUTOINCREMENT,
    numero        TEXT NOT NULL UNIQUE,
    tipo          TEXT,
    precio        REAL,
    piso          INTEGER,
    estado        TEXT DEFAULT 'DISPONIBLE'
);

CREATE TABLE productos (
    id_producto INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo      TEXT UNIQUE,
    nombre      TEXT,
    precio_uni  REAL,
    stock       INTEGER,
    categoria   TEXT,
    activo      INTEGER DEFAULT 1
);

CREATE TABLE promociones (
    id_promocion INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo       TEXT,
    nombre       TEXT,
    descripcion  TEXT,
    tipo         TEXT,
    descuento    REAL,
    fecha_inicio TEXT,
    fecha_fin    TEXT,
    activo       INTEGER DEFAULT 1
);

CREATE TABLE estadias (
    id_estadia          INTEGER PRIMARY KEY AUTOINCREMENT,
    id_cliente          INTEGER NOT NULL,
    id_habitacion       INTEGER NOT NULL,
    id_usuario          INTEGER NOT NULL,
    check_in            TEXT    NOT NULL,
    check_out_previsto  TEXT,
    check_out           TEXT,
    duracion_contratada INTEGER,
    duracion_extendida  INTEGER DEFAULT 0,
    notas               TEXT,
    estado              TEXT    DEFAULT 'ACTIVA',
    cod_promocion       TEXT,

    FOREIGN KEY (id_cliente) REFERENCES clientes (id_cliente),
    FOREIGN KEY (id_habitacion) REFERENCES habitaciones (id_habitacion),
    FOREIGN KEY (id_usuario) REFERENCES usuarios (id_usuario)
);

CREATE TABLE cuentas_estadia (
    id_cuenta        INTEGER PRIMARY KEY AUTOINCREMENT,
    id_estadia       INTEGER NOT NULL UNIQUE,
    total_habitacion REAL DEFAULT 0.0,
    total_consumos   REAL DEFAULT 0.0,
    total_pagos      REAL DEFAULT 0.0,
    aumento          REAL DEFAULT 0.0,
    descuento        REAL DEFAULT 0.0,
    vuelto_entregado REAL DEFAULT 0.0,
    estado_pago      TEXT DEFAULT 'PENDIENTE',

    FOREIGN KEY (id_estadia) REFERENCES estadias (id_estadia)
);

CREATE TABLE consumos (
    id_consumo      INTEGER PRIMARY KEY AUTOINCREMENT,
    id_cuenta       INTEGER NOT NULL,
    id_producto     INTEGER NOT NULL,
    id_usuario      INTEGER NOT NULL,
    fecha_hora      TEXT    DEFAULT CURRENT_TIMESTAMP,
    cantidad        INTEGER NOT NULL,
    precio_unitario REAL,
    subtotal        REAL,
    entregado       INTEGER DEFAULT 0,

    FOREIGN KEY (id_cuenta) REFERENCES cuentas_estadia (id_cuenta),
    FOREIGN KEY (id_producto) REFERENCES productos (id_producto),
    FOREIGN KEY (id_usuario) REFERENCES usuarios (id_usuario)
);

CREATE TABLE transacciones_pagos (
    id_transaccion INTEGER PRIMARY KEY AUTOINCREMENT,
    id_cuenta      INTEGER NOT NULL,
    id_usuario     INTEGER NOT NULL,
    monto          REAL    NOT NULL,
    metodo_pago    TEXT,
    fecha_hora     TEXT DEFAULT CURRENT_TIMESTAMP,
    estado         TEXT DEFAULT 'ACTIVO',

    FOREIGN KEY (id_cuenta) REFERENCES cuentas_estadia (id_cuenta),
    FOREIGN KEY (id_usuario) REFERENCES usuarios (id_usuario)
);

CREATE TABLE entregas_vuelto (
    id_entrega     INTEGER PRIMARY KEY AUTOINCREMENT,
    id_cuenta      INTEGER NOT NULL,
    id_usuario     INTEGER NOT NULL,
    monto          REAL NOT NULL,
    fecha_hora     DATETIME DEFAULT CURRENT_TIMESTAMP,
    metodo_entrega TEXT NOT NULL,

    FOREIGN KEY (id_cuenta) REFERENCES cuentas_estadia (id_cuenta),
    FOREIGN KEY (id_usuario) REFERENCES usuarios (id_usuario)
);

CREATE TABLE cliente_promocion (
    id_cliprom       INTEGER PRIMARY KEY AUTOINCREMENT,
    id_cliente       INTEGER NOT NULL,
    id_promocion     INTEGER NOT NULL,
    fecha_asignacion TEXT,
    fecha_respuesta  TEXT,
    estado           TEXT CHECK (estado IN ('pendiente', 'aceptado', 'rechazado')) DEFAULT 'pendiente',

    FOREIGN KEY (id_cliente) REFERENCES clientes (id_cliente) ON DELETE CASCADE,
    FOREIGN KEY (id_promocion) REFERENCES promociones (id_promocion) ON DELETE CASCADE
);

CREATE TABLE apuesta_mundial (
    id_apuesta    INTEGER PRIMARY KEY AUTOINCREMENT,
    id_cliente    INTEGER NOT NULL,
    id_estadia    INTEGER NOT NULL,
    id_promocion  INTEGER NOT NULL,
    codigo_pais   VARCHAR(10) NOT NULL,
    fecha_apuesta DATETIME NOT NULL
);
