INSERT INTO customers(email, name) VALUES ('ada@codivora.dev', 'Ada Lovelace');
INSERT INTO customers(email, name) VALUES ('alan@codivora.dev', 'Alan Turing');

INSERT INTO orders(customer_id, status, total) VALUES (1, 'PAID', 1999.00);
INSERT INTO orders(customer_id, status, total) VALUES (1, 'PAID', 799.00);
INSERT INTO orders(customer_id, status, total) VALUES (2, 'NEW', 4999.00);

INSERT INTO order_lines(order_id, sku, qty, price) VALUES (1, 'KB-01', 1, 1999.00);
INSERT INTO order_lines(order_id, sku, qty, price) VALUES (1, 'MS-02', 1, 799.00);
INSERT INTO order_lines(order_id, sku, qty, price) VALUES (3, 'MON-27', 1, 4999.00);
