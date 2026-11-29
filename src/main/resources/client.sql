INSERT INTO users (name, email, password) SELECT 'Mercury', 'mercury@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'mercury@gmail.com');
INSERT INTO clients (id, card) SELECT u.id, '5326-1111' FROM users u WHERE u.email = 'mercury@gmail.com' AND NOT EXISTS (SELECT 1 FROM clients c WHERE c.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Venus', 'venus@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'venus@gmail.com');
INSERT INTO clients (id, card) SELECT u.id, '5326-2222' FROM users u WHERE u.email = 'venus@gmail.com' AND NOT EXISTS (SELECT 1 FROM clients c WHERE c.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Earth', 'earth@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'earth@gmail.com');
INSERT INTO clients (id, card) SELECT u.id, '5326-3333' FROM users u WHERE u.email = 'earth@gmail.com' AND NOT EXISTS (SELECT 1 FROM clients c WHERE c.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Mars', 'iamgod@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'iamgod@gmail.com');
INSERT INTO clients (id, card) SELECT u.id, '5326-4444' FROM users u WHERE u.email = 'iamgod@gmail.com' AND NOT EXISTS (SELECT 1 FROM clients c WHERE c.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Jupiter', 'jupiter@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'jupiter@gmail.com');
INSERT INTO clients (id, card) SELECT u.id, '5326-5555' FROM users u WHERE u.email = 'jupiter@gmail.com' AND NOT EXISTS (SELECT 1 FROM clients c WHERE c.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Saturn', 'saturn@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'saturn@gmail.com');
INSERT INTO clients (id, card) SELECT u.id, '5326-6666' FROM users u WHERE u.email = 'saturn@gmail.com' AND NOT EXISTS (SELECT 1 FROM clients c WHERE c.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Uranus', 'uranus@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'uranus@gmail.com');
INSERT INTO clients (id, card) SELECT u.id, '5326-7777' FROM users u WHERE u.email = 'uranus@gmail.com' AND NOT EXISTS (SELECT 1 FROM clients c WHERE c.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Neptune', 'neptune@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'neptune@gmail.com');
INSERT INTO clients (id, card) SELECT u.id, '5326-8888' FROM users u WHERE u.email = 'neptune@gmail.com' AND NOT EXISTS (SELECT 1 FROM clients c WHERE c.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Pluto', 'pluto@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'pluto@gmail.com');
INSERT INTO clients (id, card) SELECT u.id, '5326-9001' FROM users u WHERE u.email = 'pluto@gmail.com' AND NOT EXISTS (SELECT 1 FROM clients c WHERE c.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Ceres', 'ceres@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'ceres@gmail.com');
INSERT INTO clients (id, card) SELECT u.id, '5326-9002' FROM users u WHERE u.email = 'ceres@gmail.com' AND NOT EXISTS (SELECT 1 FROM clients c WHERE c.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Eris', 'eris@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'eris@gmail.com');
INSERT INTO clients (id, card) SELECT u.id, '5326-9003' FROM users u WHERE u.email = 'eris@gmail.com' AND NOT EXISTS (SELECT 1 FROM clients c WHERE c.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Haumea', 'haumea@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'haumea@gmail.com');
INSERT INTO clients (id, card) SELECT u.id, '5326-9004' FROM users u WHERE u.email = 'haumea@gmail.com' AND NOT EXISTS (SELECT 1 FROM clients c WHERE c.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Makemake', 'makemake@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'makemake@gmail.com');
INSERT INTO clients (id, card) SELECT u.id, '5326-9005' FROM users u WHERE u.email = 'makemake@gmail.com' AND NOT EXISTS (SELECT 1 FROM clients c WHERE c.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Sedna', 'sedna@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'sedna@gmail.com');
INSERT INTO clients (id, card) SELECT u.id, '5326-9006' FROM users u WHERE u.email = 'sedna@gmail.com' AND NOT EXISTS (SELECT 1 FROM clients c WHERE c.id = u.id);

INSERT INTO users (name, email, password) SELECT 'Orion', 'orion@gmail.com', '$2a$10$aOO8A2xk/uSXIoi8LhG25OnP2aoPetTn1t.JDEMzDal6Oy1DLKc1O' WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'orion@gmail.com');
INSERT INTO clients (id, card) SELECT u.id, '5326-9007' FROM users u WHERE u.email = 'orion@gmail.com' AND NOT EXISTS (SELECT 1 FROM clients c WHERE c.id = u.id);
