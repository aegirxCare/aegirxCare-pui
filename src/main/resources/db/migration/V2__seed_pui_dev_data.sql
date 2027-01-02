-- Données fictives de développement V1 pour le schéma PUI (produit, entree, ligne_entree)

-- 1. Produits PUI
INSERT INTO produit (
    code_ucd, dci, libelle_tallman, unite, est_stupefiant
) VALUES
    ('3400891420185', 'Paracétamol', 'Paracétamol', 'boîtes', FALSE),
    ('3400892651042', 'Vancomycine', 'Vancomycine', 'flacons', FALSE),
    ('3400893109821', 'Dobutamine', 'DOBUTamine', 'ampoules', FALSE),
    ('3400895518734', 'Morphine chlorhydrate', 'Morphine chlorhydrate', 'ampoules', TRUE),
    ('3400895521109', 'Fentanyl citrate', 'Fentanyl citrate', 'ampoules', TRUE),
    ('3400896604120', 'Insuline asparte', 'Insuline asparte', 'stylos', FALSE);

-- 2. Magasins PUI
INSERT INTO magasin (
    numero_magasin, libelle_magasin
) VALUES
    ('MAG-001', 'PUI Centrale'),
    ('MAG-002', 'Coffre Stupéfiants'),
    ('MAG-003', 'Chambre froide 2–8°C'),
    ('MAG-004', 'Zone Haut Risque'),
    ('MAG-005', 'Pharmacie Urgences'),
    ('MAG-006', 'Réserve Bloc Opératoire');

-- 3. Fournisseurs PUI
INSERT INTO fournisseur (
    numero_fournisseur, libelle_fournisseur
) VALUES
    ('FRN-001', 'Sanofi Santé'),
    ('FRN-002', 'Renaudin'),
    ('FRN-003', 'Aguettant'),
    ('FRN-004', 'Novo Nordisk'),
    ('FRN-005', 'Fresenius Kabi'),
    ('FRN-006', 'Baxter France'),
    ('FRN-007', 'Pfizer Hôpital'),
    ('FRN-008', 'Biogaran Hôpital');

-- 4. Stocks PUI (par numéro de magasin et code UCD produit)
INSERT INTO stocks (
    quantite, numero_magasin, code_ucd
) VALUES
    (145, 'MAG-001', '3400891420185'), -- PUI Centrale · Paracétamol
    (38,  'MAG-001', '3400892651042'), -- PUI Centrale · Vancomycine
    (42,  'MAG-002', '3400895518734'), -- Coffre Stupéfiants · Morphine chlorhydrate
    (19,  'MAG-002', '3400895521109'), -- Coffre Stupéfiants · Fentanyl citrate
    (32,  'MAG-003', '3400896604120'), -- Chambre froide 2–8°C · Insuline asparte
    (18,  'MAG-004', '3400893109821'), -- Zone Haut Risque · Dobutamine
    (24,  'MAG-005', '3400891420185'), -- Pharmacie Urgences · Paracétamol
    (4,   'MAG-005', '3400893109821'), -- Pharmacie Urgences · Dobutamine (stock faible)
    (0,   'MAG-005', '3400892651042'), -- Pharmacie Urgences · Vancomycine (rupture)
    (8,   'MAG-006', '3400895518734'), -- Réserve Bloc Opératoire · Morphine chlorhydrate
    (6,   'MAG-006', '3400892651042'); -- Réserve Bloc Opératoire · Vancomycine
