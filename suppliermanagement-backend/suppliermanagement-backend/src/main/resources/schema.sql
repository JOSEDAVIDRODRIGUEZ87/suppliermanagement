CREATE TABLE suppliers (
    id SERIAL PRIMARY KEY, -- O UUID si prefieres
    nit_company VARCHAR(50) UNIQUE NOT NULL,
    name_company VARCHAR(255) NOT NULL,
    country VARCHAR(100) NOT NULL,
    load_type VARCHAR(20) CHECK (load_type IN ('MANUAL', 'AUTOMATIC')) NOT NULL,
    registration_status VARCHAR(20) CHECK (registration_status IN ('ACTIVE', 'IDLE')) NOT NULL,
    registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);


CREATE TABLE upload_files (
    id SERIAL PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL, -- Sincronizado con tu modelo de Java (filePath)
    file_state VARCHAR(50) NOT NULL CHECK (file_state IN ('LOADED', 'PROCESSING', 'COMPLETED')), -- ¡'COMPLETED' agregado!
    upload_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);