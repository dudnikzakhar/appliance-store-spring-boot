INSERT INTO orders (client_id, employee_id, approved)
    SELECT c.id, e.id, TRUE FROM clients c JOIN users uc ON c.id = uc.id JOIN employees e ON e.id = (SELECT id FROM users WHERE email = 'phobos@gmail.com')
    WHERE uc.email = 'mercury@gmail.com' AND NOT EXISTS (SELECT 1 FROM orders o WHERE o.client_id = c.id);
INSERT INTO order_rows (order_id, appliance_id, number, amount)
    SELECT o.id, a.id, 2, a.price * 2 FROM orders o JOIN users u ON o.client_id = u.id JOIN appliances a ON a.name = 'Claw'
    WHERE u.email = 'mercury@gmail.com' AND NOT EXISTS (SELECT 1 FROM order_rows r WHERE r.order_id = o.id AND r.appliance_id = a.id);

INSERT INTO orders (client_id, employee_id, approved)
    SELECT c.id, e.id, FALSE FROM clients c JOIN users uc ON c.id = uc.id JOIN employees e ON e.id = (SELECT id FROM users WHERE email = 'moon@gmail.com')
    WHERE uc.email = 'venus@gmail.com' AND NOT EXISTS (SELECT 1 FROM orders o WHERE o.client_id = c.id);
INSERT INTO order_rows (order_id, appliance_id, number, amount)
    SELECT o.id, a.id, 1, a.price * 1 FROM orders o JOIN users u ON o.client_id = u.id JOIN appliances a ON a.name = 'Bane'
    WHERE u.email = 'venus@gmail.com' AND NOT EXISTS (SELECT 1 FROM order_rows r WHERE r.order_id = o.id AND r.appliance_id = a.id);

INSERT INTO orders (client_id, employee_id, approved)
    SELECT c.id, e.id, TRUE FROM clients c JOIN users uc ON c.id = uc.id JOIN employees e ON e.id = (SELECT id FROM users WHERE email = 'deimos@gmail.com')
    WHERE uc.email = 'earth@gmail.com' AND NOT EXISTS (SELECT 1 FROM orders o WHERE o.client_id = c.id);
INSERT INTO order_rows (order_id, appliance_id, number, amount)
    SELECT o.id, a.id, 3, a.price * 3 FROM orders o JOIN users u ON o.client_id = u.id JOIN appliances a ON a.name = 'Ecu'
    WHERE u.email = 'earth@gmail.com' AND NOT EXISTS (SELECT 1 FROM order_rows r WHERE r.order_id = o.id AND r.appliance_id = a.id);

INSERT INTO orders (client_id, employee_id, approved)
    SELECT c.id, e.id, FALSE FROM clients c JOIN users uc ON c.id = uc.id JOIN employees e ON e.id = (SELECT id FROM users WHERE email = 'europa@gmail.com')
    WHERE uc.email = 'iamgod@gmail.com' AND NOT EXISTS (SELECT 1 FROM orders o WHERE o.client_id = c.id);
INSERT INTO order_rows (order_id, appliance_id, number, amount)
    SELECT o.id, a.id, 1, a.price * 1 FROM orders o JOIN users u ON o.client_id = u.id JOIN appliances a ON a.name = 'Kang Dae'
    WHERE u.email = 'iamgod@gmail.com' AND NOT EXISTS (SELECT 1 FROM order_rows r WHERE r.order_id = o.id AND r.appliance_id = a.id);

INSERT INTO orders (client_id, employee_id, approved)
    SELECT c.id, e.id, TRUE FROM clients c JOIN users uc ON c.id = uc.id JOIN employees e ON e.id = (SELECT id FROM users WHERE email = 'io@gmail.com')
    WHERE uc.email = 'jupiter@gmail.com' AND NOT EXISTS (SELECT 1 FROM orders o WHERE o.client_id = c.id);
INSERT INTO order_rows (order_id, appliance_id, number, amount)
    SELECT o.id, a.id, 2, a.price * 2 FROM orders o JOIN users u ON o.client_id = u.id JOIN appliances a ON a.name = 'Gust'
    WHERE u.email = 'jupiter@gmail.com' AND NOT EXISTS (SELECT 1 FROM order_rows r WHERE r.order_id = o.id AND r.appliance_id = a.id);

INSERT INTO orders (client_id, employee_id, approved)
    SELECT c.id, e.id, FALSE FROM clients c JOIN users uc ON c.id = uc.id JOIN employees e ON e.id = (SELECT id FROM users WHERE email = 'ganymede@gmail.com')
    WHERE uc.email = 'saturn@gmail.com' AND NOT EXISTS (SELECT 1 FROM orders o WHERE o.client_id = c.id);
INSERT INTO order_rows (order_id, appliance_id, number, amount)
    SELECT o.id, a.id, 1, a.price * 1 FROM orders o JOIN users u ON o.client_id = u.id JOIN appliances a ON a.name = 'Ancile'
    WHERE u.email = 'saturn@gmail.com' AND NOT EXISTS (SELECT 1 FROM order_rows r WHERE r.order_id = o.id AND r.appliance_id = a.id);

INSERT INTO orders (client_id, employee_id, approved)
    SELECT c.id, e.id, TRUE FROM clients c JOIN users uc ON c.id = uc.id JOIN employees e ON e.id = (SELECT id FROM users WHERE email = 'callisto@gmail.com')
    WHERE uc.email = 'uranus@gmail.com' AND NOT EXISTS (SELECT 1 FROM orders o WHERE o.client_id = c.id);
INSERT INTO order_rows (order_id, appliance_id, number, amount)
    SELECT o.id, a.id, 1, a.price * 1 FROM orders o JOIN users u ON o.client_id = u.id JOIN appliances a ON a.name = 'Halo'
    WHERE u.email = 'uranus@gmail.com' AND NOT EXISTS (SELECT 1 FROM order_rows r WHERE r.order_id = o.id AND r.appliance_id = a.id);

INSERT INTO orders (client_id, employee_id, approved)
    SELECT c.id, e.id, FALSE FROM clients c JOIN users uc ON c.id = uc.id JOIN employees e ON e.id = (SELECT id FROM users WHERE email = 'titan@gmail.com')
    WHERE uc.email = 'neptune@gmail.com' AND NOT EXISTS (SELECT 1 FROM orders o WHERE o.client_id = c.id);
INSERT INTO order_rows (order_id, appliance_id, number, amount)
    SELECT o.id, a.id, 2, a.price * 2 FROM orders o JOIN users u ON o.client_id = u.id JOIN appliances a ON a.name = 'EcoWash Pro'
    WHERE u.email = 'neptune@gmail.com' AND NOT EXISTS (SELECT 1 FROM order_rows r WHERE r.order_id = o.id AND r.appliance_id = a.id);

INSERT INTO orders (client_id, employee_id, approved)
    SELECT c.id, e.id, TRUE FROM clients c JOIN users uc ON c.id = uc.id JOIN employees e ON e.id = (SELECT id FROM users WHERE email = 'enceladus@gmail.com')
    WHERE uc.email = 'pluto@gmail.com' AND NOT EXISTS (SELECT 1 FROM orders o WHERE o.client_id = c.id);
INSERT INTO order_rows (order_id, appliance_id, number, amount)
    SELECT o.id, a.id, 1, a.price * 1 FROM orders o JOIN users u ON o.client_id = u.id JOIN appliances a ON a.name = 'FrostGuard Duo'
    WHERE u.email = 'pluto@gmail.com' AND NOT EXISTS (SELECT 1 FROM order_rows r WHERE r.order_id = o.id AND r.appliance_id = a.id);

INSERT INTO orders (client_id, employee_id, approved)
    SELECT c.id, e.id, FALSE FROM clients c JOIN users uc ON c.id = uc.id JOIN employees e ON e.id = (SELECT id FROM users WHERE email = 'triton@gmail.com')
    WHERE uc.email = 'ceres@gmail.com' AND NOT EXISTS (SELECT 1 FROM orders o WHERE o.client_id = c.id);
INSERT INTO order_rows (order_id, appliance_id, number, amount)
    SELECT o.id, a.id, 2, a.price * 2 FROM orders o JOIN users u ON o.client_id = u.id JOIN appliances a ON a.name = 'AirCrisp Mini'
    WHERE u.email = 'ceres@gmail.com' AND NOT EXISTS (SELECT 1 FROM order_rows r WHERE r.order_id = o.id AND r.appliance_id = a.id);

INSERT INTO orders (client_id, employee_id, approved)
    SELECT c.id, e.id, TRUE FROM clients c JOIN users uc ON c.id = uc.id JOIN employees e ON e.id = (SELECT id FROM users WHERE email = 'charon@gmail.com')
    WHERE uc.email = 'eris@gmail.com' AND NOT EXISTS (SELECT 1 FROM orders o WHERE o.client_id = c.id);
INSERT INTO order_rows (order_id, appliance_id, number, amount)
    SELECT o.id, a.id, 1, a.price * 1 FROM orders o JOIN users u ON o.client_id = u.id JOIN appliances a ON a.name = 'SoundBrew'
    WHERE u.email = 'eris@gmail.com' AND NOT EXISTS (SELECT 1 FROM order_rows r WHERE r.order_id = o.id AND r.appliance_id = a.id);

INSERT INTO orders (client_id, employee_id, approved)
    SELECT c.id, e.id, FALSE FROM clients c JOIN users uc ON c.id = uc.id JOIN employees e ON e.id = (SELECT id FROM users WHERE email = 'rhea@gmail.com')
    WHERE uc.email = 'haumea@gmail.com' AND NOT EXISTS (SELECT 1 FROM orders o WHERE o.client_id = c.id);
INSERT INTO order_rows (order_id, appliance_id, number, amount)
    SELECT o.id, a.id, 1, a.price * 1 FROM orders o JOIN users u ON o.client_id = u.id JOIN appliances a ON a.name = 'SteamDry 900'
    WHERE u.email = 'haumea@gmail.com' AND NOT EXISTS (SELECT 1 FROM order_rows r WHERE r.order_id = o.id AND r.appliance_id = a.id);

INSERT INTO orders (client_id, employee_id, approved)
    SELECT c.id, e.id, TRUE FROM clients c JOIN users uc ON c.id = uc.id JOIN employees e ON e.id = (SELECT id FROM users WHERE email = 'dione@gmail.com')
    WHERE uc.email = 'makemake@gmail.com' AND NOT EXISTS (SELECT 1 FROM orders o WHERE o.client_id = c.id);
INSERT INTO order_rows (order_id, appliance_id, number, amount)
    SELECT o.id, a.id, 2, a.price * 2 FROM orders o JOIN users u ON o.client_id = u.id JOIN appliances a ON a.name = 'PureVac Air'
    WHERE u.email = 'makemake@gmail.com' AND NOT EXISTS (SELECT 1 FROM order_rows r WHERE r.order_id = o.id AND r.appliance_id = a.id);

INSERT INTO orders (client_id, employee_id, approved)
    SELECT c.id, e.id, FALSE FROM clients c JOIN users uc ON c.id = uc.id JOIN employees e ON e.id = (SELECT id FROM users WHERE email = 'tethys@gmail.com')
    WHERE uc.email = 'sedna@gmail.com' AND NOT EXISTS (SELECT 1 FROM orders o WHERE o.client_id = c.id);
INSERT INTO order_rows (order_id, appliance_id, number, amount)
    SELECT o.id, a.id, 1, a.price * 1 FROM orders o JOIN users u ON o.client_id = u.id JOIN appliances a ON a.name = 'DishMaster X'
    WHERE u.email = 'sedna@gmail.com' AND NOT EXISTS (SELECT 1 FROM order_rows r WHERE r.order_id = o.id AND r.appliance_id = a.id);

INSERT INTO orders (client_id, employee_id, approved)
    SELECT c.id, e.id, TRUE FROM clients c JOIN users uc ON c.id = uc.id JOIN employees e ON e.id = (SELECT id FROM users WHERE email = 'miranda@gmail.com')
    WHERE uc.email = 'orion@gmail.com' AND NOT EXISTS (SELECT 1 FROM orders o WHERE o.client_id = c.id);
INSERT INTO order_rows (order_id, appliance_id, number, amount)
    SELECT o.id, a.id, 2, a.price * 2 FROM orders o JOIN users u ON o.client_id = u.id JOIN appliances a ON a.name = 'MicroChef Inverter'
    WHERE u.email = 'orion@gmail.com' AND NOT EXISTS (SELECT 1 FROM order_rows r WHERE r.order_id = o.id AND r.appliance_id = a.id);
