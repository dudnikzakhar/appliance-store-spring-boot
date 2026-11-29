INSERT INTO appliances (name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    SELECT 'Claw', 'BIG', 'CL-600', m.id, 'ACCUMULATOR', 'Compact cordless unit', 'High-efficiency battery appliance', 600, 101.00
    FROM manufacturers m WHERE m.name = 'Samsung' AND NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'Claw');

INSERT INTO appliances (name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    SELECT 'Bane', 'SMALL', 'BN-2200', m.id, 'AC110', 'Fast heating element', 'Compact kitchen appliance', 2200, 201.50
    FROM manufacturers m WHERE m.name = 'HP' AND NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'Bane');

INSERT INTO appliances (name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    SELECT 'Ecu', 'SMALL', 'EC-800', m.id, 'ACCUMULATOR', 'Lightweight body', 'Portable rechargeable appliance', 800, 301.00
    FROM manufacturers m WHERE m.name = 'Dell' AND NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'Ecu');

INSERT INTO appliances (name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    SELECT 'Kang Dae', 'BIG', 'KD-3600', m.id, 'AC220', 'Heavy-duty inverter motor', 'Full-size household appliance', 3600, 401.99
    FROM manufacturers m WHERE m.name = 'Apple' AND NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'Kang Dae');

INSERT INTO appliances (name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    SELECT 'Gust', 'BIG', 'GT-650', m.id, 'ACCUMULATOR', 'Low noise airflow', 'Cordless smart appliance', 650, 501.00
    FROM manufacturers m WHERE m.name = 'Lenovo' AND NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'Gust');

INSERT INTO appliances (name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    SELECT 'Ancile', 'SMALL', 'AN-230', m.id, 'AC220', 'Energy class A++', 'Everyday small home appliance', 230, 601.00
    FROM manufacturers m WHERE m.name = 'Acer' AND NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'Ancile');

INSERT INTO appliances (name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    SELECT 'Halo', 'BIG', 'HL-300', m.id, 'ACCUMULATOR', 'Smart sensor control', 'Next-gen battery home appliance', 300, 701.00
    FROM manufacturers m WHERE m.name = 'AMD' AND NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'Halo');

INSERT INTO appliances (name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    SELECT 'EcoWash Pro', 'BIG', 'EW-2000', m.id, 'AC220', '8kg front load drum', 'Quiet brushless washing machine', 2000, 549.99
    FROM manufacturers m WHERE m.name = 'Bosch' AND NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'EcoWash Pro');

INSERT INTO appliances (name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    SELECT 'FrostGuard Duo', 'BIG', 'FG-450', m.id, 'AC220', 'No-Frost dual cooling', 'Stainless steel fridge-freezer', 450, 899.00
    FROM manufacturers m WHERE m.name = 'LG' AND NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'FrostGuard Duo');

INSERT INTO appliances (name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    SELECT 'AirCrisp Mini', 'SMALL', 'AC-1400', m.id, 'AC220', 'Rapid hot-air circulation', 'Digital compact air fryer', 1400, 129.99
    FROM manufacturers m WHERE m.name = 'Philips' AND NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'AirCrisp Mini');

INSERT INTO appliances (name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    SELECT 'SoundBrew', 'SMALL', 'SB-1100', m.id, 'AC110', '15-bar espresso pump', 'Automatic countertop espresso maker', 1100, 349.50
    FROM manufacturers m WHERE m.name = 'Sony' AND NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'SoundBrew');

INSERT INTO appliances (name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    SELECT 'SteamDry 900', 'BIG', 'SD-2400', m.id, 'AC220', 'Heat pump dryer 9kg', 'Gentle steam tumble dryer', 2400, 679.00
    FROM manufacturers m WHERE m.name = 'Whirlpool' AND NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'SteamDry 900');

INSERT INTO appliances (name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    SELECT 'PureVac Air', 'SMALL', 'PV-400', m.id, 'ACCUMULATOR', 'HEPA H13 filtration', 'Cordless stick vacuum cleaner', 400, 279.00
    FROM manufacturers m WHERE m.name = 'Electrolux' AND NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'PureVac Air');

INSERT INTO appliances (name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    SELECT 'DishMaster X', 'BIG', 'DM-1900', m.id, 'AC220', '14 place settings', 'Built-in silent dishwasher', 1900, 799.99
    FROM manufacturers m WHERE m.name = 'Miele' AND NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'DishMaster X');

INSERT INTO appliances (name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    SELECT 'MicroChef Inverter', 'SMALL', 'MC-1000', m.id, 'AC110', 'Inverter sensor grill', 'Compact microwave oven 25L', 1000, 189.00
    FROM manufacturers m WHERE m.name = 'Panasonic' AND NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'MicroChef Inverter');
