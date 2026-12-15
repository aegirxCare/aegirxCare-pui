-- Données fictives de développement pour le schéma PUI (produit, entree, ligne_entree)

-- 1. Produits PUI
INSERT INTO produit (
    code_ucd, dci, libelle_tallman, forme_galenique, dosage, unite,
    seuil_min, est_stupefiant, est_lasa, est_haut_risque, alternative_therapeutique, created_by
) VALUES
    ('3400891420185', 'Paracétamol', 'Paracétamol', 'Comprimé', '1 g', 'boîtes',
     50, FALSE, FALSE, FALSE, NULL, 'Dr. Samira Haddad'),
    ('3400892651042', 'Vancomycine', 'Vancomycine', 'Poudre IV', '1 g', 'flacons',
     35, FALSE, FALSE, FALSE, 'Téicoplanine 400 mg IV', 'Dr. Samira Haddad'),
    ('3400893109821', 'Dobutamine', 'DOBUTamine', 'Solution injectable IV', '250 mg / 20 mL', 'ampoules',
     20, FALSE, TRUE, TRUE, NULL, 'Dr. Samira Haddad'),
    ('3400895518734', 'Morphine chlorhydrate', 'Morphine chlorhydrate', 'Ampoule injectable', '10 mg / 1 mL', 'ampoules',
     25, TRUE, FALSE, TRUE, NULL, 'Dr. Samira Haddad'),
    ('3400895521109', 'Fentanyl citrate', 'Fentanyl citrate', 'Ampoule injectable', '100 mcg / 2 mL', 'ampoules',
     20, TRUE, FALSE, TRUE, NULL, 'Dr. Samira Haddad'),
    ('3400896604120', 'Insuline asparte', 'Insuline asparte', 'Stylo prérempli', '100 UI / mL', 'stylos',
     15, FALSE, FALSE, TRUE, 'Insuline lispro 100 UI / mL', 'M. Julien Perez');

-- 2. Entrées de stock
INSERT INTO entree (
    numero_entree, date_entree, numero_bl, motif, commande_id, numero_commande,
    fournisseur, magasin, uf, transporteur, commentaire, statut, created_by
) VALUES
    (1001, TIMESTAMP '2026-12-13 08:40:00', 'BL-2026-8841', 'Livraison fournisseur', 101, 'CMD-2026-0041',
     'Sanofi Santé', 'PUI Centrale', 'UF-PHARM', 'Chronopost Santé', 'Réception complète conforme au BL', 'RECEPTIONNEE', 'Dr. Samira Haddad'),

    (1002, TIMESTAMP '2026-12-13 09:15:00', 'BL-STUP-0412', 'Réception coffre stupéfiants', 102, 'CMD-2026-0042',
     'Renaudin', 'Coffre Stupéfiants', 'UF-STUP', 'Transport Sécurisé Pharma', 'Double contrôle pharmacien effectué', 'RECEPTIONNEE', 'Dr. Samira Haddad'),

    (1003, TIMESTAMP '2026-12-12 16:20:00', 'BL-2026-8819', 'Livraison fournisseur', 103, 'CMD-2026-0045',
     'Aguettant', 'PUI Centrale', 'UF-REA', 'Eurotranspharma', 'Manque 10 ampoules sur la ligne 2 (reliquat attendu)', 'PARTIELLE', 'M. Julien Perez'),

    (1004, TIMESTAMP '2026-12-12 14:05:00', 'RET-CARD-209', 'Retour de service (non ouvert)', NULL, NULL,
     'Cardiologie · 3e étage', 'PUI Centrale', 'UF-CARD', NULL, 'Retour boîtes intactes suite sortie patient', 'RECEPTIONNEE', 'M. Julien Perez'),

    (1005, TIMESTAMP '2026-12-14 10:30:00', 'BL-2026-8902', 'Livraison fournisseur', 105, 'CMD-2026-0050',
     'Novo Nordisk', 'Chambre froide 2–8°C', 'UF-ENDO', 'Chronopost Froid', 'Sonde température à vérifier avant validation', 'BROUILLON', 'Dr. Claire Moreau'),

    (1006, TIMESTAMP '2026-12-10 11:00:00', 'BL-2026-8700', 'Livraison fournisseur', 106, 'CMD-2026-0038',
     'Fresenius Kabi', 'PUI Centrale', 'UF-PHARM', 'Eurotranspharma', 'Saisie en doublon — entrée annulée', 'ANNULEE', 'M. Julien Perez');

-- 3. Lignes d'entrée
INSERT INTO ligne_entree (
    entree_id, numero_ligne, produit_id, ligne_commande_id, numero_lot, date_peremption,
    quantite, code_uf, stockage, ind_gratuit, commentaire, statut, created_by
) VALUES
    -- Entrée 1001 : 2 lignes (Paracétamol + échantillon gratuit Vancomycine)
    ((SELECT id FROM entree WHERE numero_entree = 1001), 1,
     (SELECT id FROM produit WHERE code_ucd = '3400891420185'), 1001, 'LOT-26A14', DATE '2028-04-30',
     100, 'UF-PHARM', 'Rayon A · Étagère 02', FALSE, NULL, 'RECEPTIONNEE', 'Dr. Samira Haddad'),

    ((SELECT id FROM entree WHERE numero_entree = 1001), 2,
     (SELECT id FROM produit WHERE code_ucd = '3400892651042'), 1002, 'LOT-26C08', DATE '2027-08-15',
     10, 'UF-PHARM', 'Rayon B · Antibiotiques', TRUE, 'Unité gratuite marché', 'RECEPTIONNEE', 'Dr. Samira Haddad'),

    -- Entrée 1002 : 2 lignes stupéfiants (Morphine + Fentanyl)
    ((SELECT id FROM entree WHERE numero_entree = 1002), 1,
     (SELECT id FROM produit WHERE code_ucd = '3400895518734'), 1003, 'STUP-26-091', DATE '2028-01-31',
     30, 'UF-STUP', 'Coffre Stupéfiants · Casier 01', FALSE, 'Scellé intact', 'RECEPTIONNEE', 'Dr. Samira Haddad'),

    ((SELECT id FROM entree WHERE numero_entree = 1002), 2,
     (SELECT id FROM produit WHERE code_ucd = '3400895521109'), 1004, 'STUP-26-104', DATE '2027-06-30',
     15, 'UF-STUP', 'Coffre Stupéfiants · Casier 03', FALSE, 'Scellé intact', 'RECEPTIONNEE', 'Dr. Samira Haddad'),

    -- Entrée 1003 : réception partielle (1 ligne reçue + 1 ligne en attente)
    ((SELECT id FROM entree WHERE numero_entree = 1003), 1,
     (SELECT id FROM produit WHERE code_ucd = '3400893109821'), 1005, 'LOT-26B41', DATE '2027-11-30',
     20, 'UF-REA', 'Zone Haut Risque · Bac 04', FALSE, NULL, 'RECEPTIONNEE', 'M. Julien Perez'),

    ((SELECT id FROM entree WHERE numero_entree = 1003), 2,
     (SELECT id FROM produit WHERE code_ucd = '3400892651042'), 1006, 'LOT-26C19', DATE '2027-09-30',
     10, 'UF-REA', 'Rayon B · Antibiotiques', FALSE, 'En attente de livraison complémentaire', 'EN_ATTENTE', 'M. Julien Perez'),

    -- Entrée 1004 : retour de service hors commande
    ((SELECT id FROM entree WHERE numero_entree = 1004), 1,
     (SELECT id FROM produit WHERE code_ucd = '3400891420185'), NULL, 'LOT-26A14', DATE '2028-04-30',
     12, 'UF-CARD', 'Rayon A · Étagère 02', FALSE, 'Boîtes non ouvertes vérifiées', 'RECEPTIONNEE', 'M. Julien Perez'),

    -- Entrée 1005 : brouillon chaîne du froid (Insuline)
    ((SELECT id FROM entree WHERE numero_entree = 1005), 1,
     (SELECT id FROM produit WHERE code_ucd = '3400896604120'), 1007, 'FRIGO-25M19', DATE '2027-01-05',
     25, 'UF-ENDO', 'Chambre froide 2–8°C · Bac 02', FALSE, 'Contrôle chaîne du froid en cours', 'EN_ATTENTE', 'Dr. Claire Moreau'),

    -- Entrée 1006 : annulée
    ((SELECT id FROM entree WHERE numero_entree = 1006), 1,
     (SELECT id FROM produit WHERE code_ucd = '3400892651042'), 1008, 'LOT-26C01', DATE '2027-05-31',
     40, 'UF-PHARM', 'Rayon B · Antibiotiques', FALSE, 'Ligne annulée avec l''en-tête', 'ANNULEE', 'M. Julien Perez');
