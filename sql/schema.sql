CREATE TABLE IF NOT EXISTS products (
    id          BIGSERIAL PRIMARY KEY,
    name        TEXT NOT NULL,
    category    TEXT,
    price       NUMERIC(10, 2) NOT NULL DEFAULT 0,
    quantity    INTEGER NOT NULL DEFAULT 0,
    unit        TEXT DEFAULT 'шт'
);

CREATE TABLE IF NOT EXISTS clients (
    id          BIGSERIAL PRIMARY KEY,
    full_name   TEXT NOT NULL,
    phone       TEXT,
    email       TEXT,
    address     TEXT
);

CREATE TABLE IF NOT EXISTS sales (
    id          BIGSERIAL PRIMARY KEY,
    client_id   BIGINT REFERENCES clients(id) ON DELETE SET NULL,
    sale_date   TIMESTAMP NOT NULL DEFAULT now(),
    total       NUMERIC(10, 2) NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS sale_items (
    id          BIGSERIAL PRIMARY KEY,
    sale_id     BIGINT NOT NULL REFERENCES sales(id) ON DELETE CASCADE,
    product_id  BIGINT REFERENCES products(id) ON DELETE SET NULL,
    quantity    INTEGER NOT NULL DEFAULT 1,
    price       NUMERIC(10, 2) NOT NULL DEFAULT 0
);

ALTER TABLE products ENABLE ROW LEVEL SECURITY;
ALTER TABLE clients ENABLE ROW LEVEL SECURITY;
ALTER TABLE sales ENABLE ROW LEVEL SECURITY;
ALTER TABLE sale_items ENABLE ROW LEVEL SECURITY;

CREATE POLICY "allow all products" ON products FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "allow all clients" ON clients FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "allow all sales" ON sales FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "allow all sale_items" ON sale_items FOR ALL USING (true) WITH CHECK (true);
