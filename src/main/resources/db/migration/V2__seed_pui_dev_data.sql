-- Données fictives de développement V1 pour le schéma PUI (produit, entree, ligne_entree, sortie, ligne_sortie)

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

-- 2. Entrées de stock
INSERT INTO entree (
    numero_entree, date_entree, fournisseur, motif, magasin, uf, commentaire, statut, created_by
) VALUES
    (1001, TIMESTAMP '2026-12-13 08:40:00', 'Sanofi Santé', 'Livraison fournisseur',
     'PUI Centrale', 'UF-PHARM', 'Réception complète conforme', 'RECEPTIONNEE', 'Dr. Samira Haddad'),

    (1002, TIMESTAMP '2026-12-13 09:15:00', 'Renaudin', 'Réception coffre stupéfiants',
     'Coffre Stupéfiants', 'UF-STUP', 'Double contrôle pharmacien effectué', 'RECEPTIONNEE', 'Dr. Samira Haddad'),

    (1003, TIMESTAMP '2026-12-12 16:20:00', 'Aguettant', 'Livraison fournisseur',
     'PUI Centrale', 'UF-REA', 'Manque 10 ampoules sur la ligne 2 (reliquat attendu)', 'PARTIELLE', 'M. Julien Perez'),

    (1004, TIMESTAMP '2026-12-12 14:05:00', 'Cardiologie · 3e étage', 'Retour de service (non ouvert)',
     'PUI Centrale', 'UF-CARD', 'Retour boîtes intactes suite sortie patient', 'RECEPTIONNEE', 'M. Julien Perez'),

    (1005, TIMESTAMP '2026-12-14 10:30:00', 'Novo Nordisk', 'Livraison fournisseur',
     'Chambre froide 2–8°C', 'UF-ENDO', 'Sonde température à vérifier avant validation', 'BROUILLON', 'Dr. Claire Moreau'),

    (1006, TIMESTAMP '2026-12-10 11:00:00', 'Fresenius Kabi', 'Livraison fournisseur',
     'PUI Centrale', 'UF-PHARM', 'Saisie en doublon — entrée annulée', 'ANNULEE', 'M. Julien Perez');

-- 3. Lignes d'entrée
INSERT INTO ligne_entree (
    entree_id, numero_ligne, produit_id, quantite, stockage, code_uf
) VALUES
    -- Entrée 1001 : 2 lignes (Paracétamol + Vancomycine)
    ((SELECT id FROM entree WHERE numero_entree = 1001), 1,
     (SELECT id FROM produit WHERE code_ucd = '3400891420185'), 100, 'Rayon A · Étagère 02', 'UF-PHARM'),

    ((SELECT id FROM entree WHERE numero_entree = 1001), 2,
     (SELECT id FROM produit WHERE code_ucd = '3400892651042'), 10, 'Rayon B · Antibiotiques', 'UF-PHARM'),

    -- Entrée 1002 : 2 lignes stupéfiants (Morphine + Fentanyl)
    ((SELECT id FROM entree WHERE numero_entree = 1002), 1,
     (SELECT id FROM produit WHERE code_ucd = '3400895518734'), 30, 'Coffre Stupéfiants · Casier 01', 'UF-STUP'),

    ((SELECT id FROM entree WHERE numero_entree = 1002), 2,
     (SELECT id FROM produit WHERE code_ucd = '3400895521109'), 15, 'Coffre Stupéfiants · Casier 03', 'UF-STUP'),

    -- Entrée 1003 : réception partielle (Dobutamine + Vancomycine)
    ((SELECT id FROM entree WHERE numero_entree = 1003), 1,
     (SELECT id FROM produit WHERE code_ucd = '3400893109821'), 20, 'Zone Haut Risque · Bac 04', 'UF-REA'),

    ((SELECT id FROM entree WHERE numero_entree = 1003), 2,
     (SELECT id FROM produit WHERE code_ucd = '3400892651042'), 10, 'Rayon B · Antibiotiques', 'UF-REA'),

    -- Entrée 1004 : retour de service
    ((SELECT id FROM entree WHERE numero_entree = 1004), 1,
     (SELECT id FROM produit WHERE code_ucd = '3400891420185'), 12, 'Rayon A · Étagère 02', 'UF-CARD'),

    -- Entrée 1005 : brouillon chaîne du froid (Insuline)
    ((SELECT id FROM entree WHERE numero_entree = 1005), 1,
     (SELECT id FROM produit WHERE code_ucd = '3400896604120'), 25, 'Chambre froide 2–8°C · Bac 02', 'UF-ENDO'),

    -- Entrée 1006 : annulée
    ((SELECT id FROM entree WHERE numero_entree = 1006), 1,
     (SELECT id FROM produit WHERE code_ucd = '3400892651042'), 40, 'Rayon B · Antibiotiques', 'UF-PHARM');

-- 4. Sorties de stock
INSERT INTO sortie (
    numero_sortie, date_sortie, fournisseur, motif, magasin, uf, commentaire, created_by
) VALUES
    (2001, TIMESTAMP '2026-12-14 09:30:00', 'Service Cardiologie · 3e étage', 'Dispensation service',
     'PUI Centrale', 'UF-CARD', 'Dotation hebdomadaire cardiologie', 'Dr. Samira Haddad'),

    (2002, TIMESTAMP '2026-12-14 11:10:00', 'Réanimation polyvalente', 'Délivrance stupéfiants',
     'Coffre Stupéfiants', 'UF-STUP', 'Double contrôle infirmier / pharmacien', 'Dr. Samira Haddad'),

    (2003, TIMESTAMP '2026-12-15 08:45:00', 'Réanimation polyvalente', 'Urgence vitale',
     'PUI Centrale', 'UF-REA', 'Commande urgente bloc + réanimation', 'M. Julien Perez'),

    (2004, TIMESTAMP '2026-12-15 15:20:00', 'Endocrinologie · 2e étage', 'Dispensation nominative',
     'Chambre froide 2–8°C', 'UF-ENDO', 'Transport en glacière validée 2–8°C', 'Dr. Claire Moreau'),

    (2005, TIMESTAMP '2026-12-16 10:05:00', 'Destruction DASRI Pharma', 'Péremption / Destruction',
     'PUI Centrale', 'UF-PHARM', 'Lots proches péremption retirés du stock', 'M. Julien Perez');

-- 5. Lignes de sortie
INSERT INTO ligne_sortie (
    sortie_id, numero_ligne, produit_id, quantite, stockage, code_uf
) VALUES
    -- Sortie 2001 : Cardiologie (Paracétamol + Vancomycine)
    ((SELECT id FROM sortie WHERE numero_sortie = 2001), 1,
     (SELECT id FROM produit WHERE code_ucd = '3400891420185'), 20, 'Rayon A · Étagère 02', 'UF-CARD'),

    ((SELECT id FROM sortie WHERE numero_sortie = 2001), 2,
     (SELECT id FROM produit WHERE code_ucd = '3400892651042'), 5, 'Rayon B · Antibiotiques', 'UF-CARD'),

    -- Sortie 2002 : Stupéfiants (Morphine + Fentanyl)
    ((SELECT id FROM sortie WHERE numero_sortie = 2002), 1,
     (SELECT id FROM produit WHERE code_ucd = '3400895518734'), 10, 'Coffre Stupéfiants · Casier 01', 'UF-STUP'),

    ((SELECT id FROM sortie WHERE numero_sortie = 2002), 2,
     (SELECT id FROM produit WHERE code_ucd = '3400895521109'), 5, 'Coffre Stupéfiants · Casier 03', 'UF-STUP'),

    -- Sortie 2003 : Urgence réanimation (Dobutamine)
    ((SELECT id FROM sortie WHERE numero_sortie = 2003), 1,
     (SELECT id FROM produit WHERE code_ucd = '3400893109821'), 8, 'Zone Haut Risque · Bac 04', 'UF-REA'),

    -- Sortie 2004 : Endocrinologie chaîne du froid (Insuline)
    ((SELECT id FROM sortie WHERE numero_sortie = 2004), 1,
     (SELECT id FROM produit WHERE code_ucd = '3400896604120'), 6, 'Chambre froide 2–8°C · Bac 02', 'UF-ENDO'),

    -- Sortie 2005 : Destruction péremption (Paracétamol)
    ((SELECT id FROM sortie WHERE numero_sortie = 2005), 1,
     (SELECT id FROM produit WHERE code_ucd = '3400891420185'), 4, 'Rayon A · Étagère 02', 'UF-PHARM');
