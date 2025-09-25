INSERT INTO GARAGE (id, name, address, telephone, email, ville)
VALUES (1, 'Renault Casa Ghandi', 'Bd Ghandi, Casablanca', '+212600000000', 'casa.ghandi@renault.ma', 'Casablanca'),
       (2, 'Renault Rabat Agdal', 'Av. Fal Ould Oumeir, Rabat', '+212611111111', 'rabat.agdal@renault.ma', 'Rabat'),
       (3, 'Renault Tanger Centre', 'Bd Mohammed V, Tanger', '+212622222222', 'tanger.centre@renault.ma', 'Tanger'),
       (4, 'Renault Marrakech Guéliz', 'Guéliz, Marrakech', '+212633333333', 'marrakech.gueliz@renault.ma',
        'Marrakech');


INSERT INTO GARAGE_SUPPORTED_TYPES (garage_id, vehicule_type)
VALUES (1, 'SUV'),
       (1, 'CITADINE'),
       (2, 'CITADINE'),
       (2, 'MONOSPACE'),
       (3, 'FOURGON_MOYEN'),
       (3, 'FOURGON_GRAND'),
       (4, 'SUV'),
       (4, 'FOURGON_COMPACT');


INSERT INTO VEHICULE (id, brand, model, annee_fabrication, type_carburant, type_vehicule, garage_id)
VALUES (101, 'Renault', 'Clio', 2022, 'ESSENCE', 'CITADINE', 1),
       (102, 'Renault', 'Austral', 2023, 'HYBRIDE', 'SUV', 2),
       (103, 'Renault', 'Trafic', 2021, 'DIESEL', 'FOURGON_MOYEN', 3),
       (104, 'Renault', 'Master', 2024, 'ELECTRIQUE', 'FOURGON_GRAND', 4);