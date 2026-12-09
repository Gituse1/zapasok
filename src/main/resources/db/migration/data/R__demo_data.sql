INSERT INTO suppliers (id, name, phone, delivery_days, delivery_note, archived)
SELECT s.id, s.name, s.phone, s.delivery_days, s.delivery_note, s.archived
FROM (VALUES
    (1, 'Ферма «Лан»', '+380 67 123 45 67', 1, 'Доставка до 09:00, вул. Січових Стрільців, 12', FALSE),
    (2, 'Обсмажка «Темна»', '+380 50 765 43 21', 3, CAST(NULL AS VARCHAR(255)), FALSE),
    (3, 'ПакСервіс', '+380 93 222 11 00', 2, 'Доставка у вівторок та п''ятницю', FALSE),
    (4, 'Пекарня «Хліб & Круасан»', '+380 63 444 55 66', 1, 'Свіжа випічка щодня до 07:30', FALSE)
) AS s(id, name, phone, delivery_days, delivery_note, archived)
WHERE NOT EXISTS (SELECT 1 FROM suppliers t WHERE t.id = s.id);

INSERT INTO products (id, name, category, unit, supplier_id, default_shelf_life_days, package_size, daily_consumption, archived)
SELECT s.id, s.name, s.category, s.unit, s.supplier_id, s.default_shelf_life_days, s.package_size, s.daily_consumption, s.archived
FROM (VALUES
    (1, 'Молоко 3,2 %', 'DAIRY', 'L', 1, 5, 1.000, 6.000, FALSE),
    (2, 'Кавове зерно', 'COFFEE', 'KG', 2, 180, 1.000, 1.200, FALSE),
    (3, 'Стаканчики 350 мл', 'PACKAGING', 'PCS', 3, CAST(NULL AS INTEGER), 50.000, 64.000, FALSE),
    (4, 'Вершки 33 %', 'DAIRY', 'L', 1, 5, 0.500, 0.400, FALSE),
    (5, 'Круасани (заготовка)', 'BAKERY', 'PCS', 4, 3, 12.000, 4.000, FALSE),
    (6, 'Сироп ванільний', 'SYRUPS', 'L', 2, 180, 0.700, 0.200, FALSE),
    (7, 'Сир маскарпоне', 'DAIRY', 'KG', 1, 7, 0.500, 0.100, FALSE),
    (8, 'Молоко вівсяне', 'DAIRY', 'L', 1, 14, 1.000, 1.500, FALSE),
    (9, 'Кришки 350 мл', 'PACKAGING', 'PCS', 3, CAST(NULL AS INTEGER), 100.000, 64.000, FALSE),
    (10, 'Цукор порційний', 'GROCERY', 'PCS', 3, 365, 200.000, 70.000, FALSE)
) AS s(id, name, category, unit, supplier_id, default_shelf_life_days, package_size, daily_consumption, archived)
WHERE NOT EXISTS (SELECT 1 FROM products t WHERE t.id = s.id);

INSERT INTO batches (id, product_id, received_date, expiry_date, initial_quantity, remaining_quantity)
SELECT s.id, s.product_id, s.received_date, s.expiry_date, s.initial_quantity, s.remaining_quantity
FROM (VALUES
    (101, 1, CURRENT_DATE, CURRENT_DATE, 12.000, 8.000),
    (102, 1, CURRENT_DATE, DATE '2027-01-15', 12.000, 12.000),
    (103, 2, CURRENT_DATE, DATE '2027-06-01', 10.000, 3.000),
    (104, 3, CURRENT_DATE, CAST(NULL AS DATE), 500.000, 260.000),
    (105, 4, CURRENT_DATE, DATE '2026-12-01', 2.000, 0.500),
    (106, 4, CURRENT_DATE, DATE '2027-01-10', 1.000, 1.000),
    (107, 5, CURRENT_DATE, DATE '2026-12-11', 24.000, 12.000),
    (108, 6, CURRENT_DATE, DATE '2027-04-01', 2.100, 1.800),
    (109, 7, CURRENT_DATE, DATE '2026-12-12', 1.000, 0.800),
    (110, 8, CURRENT_DATE, DATE '2027-01-20', 10.000, 9.000),
    (111, 9, CURRENT_DATE, CAST(NULL AS DATE), 700.000, 640.000),
    (112, 10, CURRENT_DATE, DATE '2027-11-01', 1000.000, 900.000)
) AS s(id, product_id, received_date, expiry_date, initial_quantity, remaining_quantity)
WHERE NOT EXISTS (SELECT 1 FROM batches t WHERE t.id = s.id);

INSERT INTO stock_movements (id, product_id, batch_id, type, quantity, created_at, performed_by)
SELECT s.id, s.product_id, s.batch_id, s.type, s.quantity, s.created_at, s.performed_by
FROM (VALUES
    (500, 1, 102, 'RECEIVED', 12.000, CURRENT_TIMESTAMP, 'Олег'),
    (501, 1, 101, 'USED', 4.000, CURRENT_TIMESTAMP, 'Ірина'),
    (502, 4, 105, 'SPOILED', 0.500, CURRENT_TIMESTAMP, 'Ірина'),
    (503, 5, 107, 'USED', 8.000, CURRENT_TIMESTAMP, 'Олег'),
    (504, 6, 108, 'USED', 0.300, CURRENT_TIMESTAMP, 'Ірина'),
    (505, 8, 110, 'RECEIVED', 10.000, CURRENT_TIMESTAMP, 'Олег')
) AS s(id, product_id, batch_id, type, quantity, created_at, performed_by)
WHERE NOT EXISTS (SELECT 1 FROM stock_movements t WHERE t.id = s.id);

INSERT INTO app_users (id, username, canonical_username, display_name, email, password_hash, role)
SELECT s.id, s.username, s.canonical_username, s.display_name, s.email, s.password_hash, s.role
FROM (VALUES
    (1, 'irina', 'irina', 'Ірина', 'irina.bondar@gmail.com', '{bcrypt}$2a$10$qf/8V59b1ZxBNLypfLK9xu7FQCRYb.l5m4ItZgTShmMI1hg7sW.tm', 'EMPLOYEE'),
    (2, 'olena', 'olena', 'Олена Коваль', 'olena.koval@gmail.com', '{bcrypt}$2a$10$ne1p0/r2kZZ3MQ/Rg0yLMe5wcTUrX5lHllSbDtwZSRc3oS0hjzHli', 'OWNER')
) AS s(id, username, canonical_username, display_name, email, password_hash, role)
WHERE NOT EXISTS (SELECT 1 FROM app_users t WHERE t.id = s.id);

ALTER TABLE suppliers ALTER COLUMN id RESTART WITH 5;
ALTER TABLE products ALTER COLUMN id RESTART WITH 11;
ALTER TABLE batches ALTER COLUMN id RESTART WITH 113;
ALTER TABLE stock_movements ALTER COLUMN id RESTART WITH 506;
ALTER TABLE app_users ALTER COLUMN id RESTART WITH 3;
