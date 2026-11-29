INSERT INTO users (name, email, password) SELECT 'Phobos', 'phobos@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'phobos@gmail.com');
INSERT INTO employees (id, department) SELECT u.id, 'Sales' FROM users u WHERE u.email = 'phobos@gmail.com' AND NOT EXISTS (SELECT 1 FROM employees e WHERE e.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Moon', 'moon@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'moon@gmail.com');
INSERT INTO employees (id, department) SELECT u.id, 'Sales' FROM users u WHERE u.email = 'moon@gmail.com' AND NOT EXISTS (SELECT 1 FROM employees e WHERE e.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Deimos', 'deimos@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'deimos@gmail.com');
INSERT INTO employees (id, department) SELECT u.id, 'Security' FROM users u WHERE u.email = 'deimos@gmail.com' AND NOT EXISTS (SELECT 1 FROM employees e WHERE e.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Europa', 'europa@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'europa@gmail.com');
INSERT INTO employees (id, department) SELECT u.id, 'Security' FROM users u WHERE u.email = 'europa@gmail.com' AND NOT EXISTS (SELECT 1 FROM employees e WHERE e.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Io', 'io@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'io@gmail.com');
INSERT INTO employees (id, department) SELECT u.id, 'Support' FROM users u WHERE u.email = 'io@gmail.com' AND NOT EXISTS (SELECT 1 FROM employees e WHERE e.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Ganymede', 'ganymede@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'ganymede@gmail.com');
INSERT INTO employees (id, department) SELECT u.id, 'Logistics' FROM users u WHERE u.email = 'ganymede@gmail.com' AND NOT EXISTS (SELECT 1 FROM employees e WHERE e.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Callisto', 'callisto@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'callisto@gmail.com');
INSERT INTO employees (id, department) SELECT u.id, 'Logistics' FROM users u WHERE u.email = 'callisto@gmail.com' AND NOT EXISTS (SELECT 1 FROM employees e WHERE e.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Titan', 'titan@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'titan@gmail.com');
INSERT INTO employees (id, department) SELECT u.id, 'Management' FROM users u WHERE u.email = 'titan@gmail.com' AND NOT EXISTS (SELECT 1 FROM employees e WHERE e.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Enceladus', 'enceladus@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'enceladus@gmail.com');
INSERT INTO employees (id, department) SELECT u.id, 'Support' FROM users u WHERE u.email = 'enceladus@gmail.com' AND NOT EXISTS (SELECT 1 FROM employees e WHERE e.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Triton', 'triton@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'triton@gmail.com');
INSERT INTO employees (id, department) SELECT u.id, 'Sales' FROM users u WHERE u.email = 'triton@gmail.com' AND NOT EXISTS (SELECT 1 FROM employees e WHERE e.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Charon', 'charon@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'charon@gmail.com');
INSERT INTO employees (id, department) SELECT u.id, 'Warehouse' FROM users u WHERE u.email = 'charon@gmail.com' AND NOT EXISTS (SELECT 1 FROM employees e WHERE e.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Rhea', 'rhea@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'rhea@gmail.com');
INSERT INTO employees (id, department) SELECT u.id, 'Support' FROM users u WHERE u.email = 'rhea@gmail.com' AND NOT EXISTS (SELECT 1 FROM employees e WHERE e.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Dione', 'dione@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'dione@gmail.com');
INSERT INTO employees (id, department) SELECT u.id, 'Sales' FROM users u WHERE u.email = 'dione@gmail.com' AND NOT EXISTS (SELECT 1 FROM employees e WHERE e.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Tethys', 'tethys@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'tethys@gmail.com');
INSERT INTO employees (id, department) SELECT u.id, 'Warehouse' FROM users u WHERE u.email = 'tethys@gmail.com' AND NOT EXISTS (SELECT 1 FROM employees e WHERE e.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Miranda', 'miranda@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'miranda@gmail.com');
INSERT INTO employees (id, department) SELECT u.id, 'Management' FROM users u WHERE u.email = 'miranda@gmail.com' AND NOT EXISTS (SELECT 1 FROM employees e WHERE e.id = u.id);
