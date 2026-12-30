-- Données supplémentaires de développement pour tester la pagination sur les sorties (25 sorties -> 30 au total)

INSERT INTO sortie (
    numero_sortie, date_sortie, fournisseur, motif, magasin, uf, commentaire, created_by
) VALUES
    (2006, TIMESTAMP '2026-12-16 09:10:00', 'Urgences adultes', 'Dispensation service',
     'PUI Centrale', 'UF-URG', 'Dotation garde week-end urgences', 'Dr. Samira Haddad'),

    (2007, TIMESTAMP '2026-12-15 17:40:00', 'Chirurgie viscérale', 'Dispensation service',
     'PUI Centrale', 'UF-CHIR', 'Réassort post-opératoire', 'M. Julien Perez'),

    (2008, TIMESTAMP '2026-12-15 14:15:00', 'Bloc opératoire central', 'Délivrance stupéfiants',
     'Coffre Stupéfiants', 'UF-BLOC', 'Dotation anesthésie programme opératoire', 'Dr. Samira Haddad'),

    (2009, TIMESTAMP '2026-12-15 11:30:00', 'Pédiatrie · 1er étage', 'Dispensation nominative',
     'PUI Centrale', 'UF-PED', 'Validation pharmaceutique ordonnance pédiatrique', 'Dr. Claire Moreau'),

    (2010, TIMESTAMP '2026-12-14 16:50:00', 'Oncologie · Hôpital de jour', 'Dispensation nominative',
     'Chambre froide 2–8°C', 'UF-ONCO', 'Protocole suivi glycémique patient', 'Dr. Claire Moreau'),

    (2011, TIMESTAMP '2026-12-14 14:20:00', 'Service Cardiologie · 3e étage', 'Urgence vitale',
     'PUI Centrale', 'UF-CARD', 'Décompensation cardiaque USIC', 'M. Julien Perez'),

    (2012, TIMESTAMP '2026-12-14 08:05:00', 'Gériatrie · Bâtiment B', 'Dispensation service',
     'PUI Centrale', 'UF-GER', 'Dotation hebdomadaire antalgiques palier 1', 'M. Julien Perez'),

    (2013, TIMESTAMP '2026-12-13 18:10:00', 'Réanimation polyvalente', 'Délivrance stupéfiants',
     'Coffre Stupéfiants', 'UF-REA', 'Relais analgésie sédation nuit', 'Dr. Samira Haddad'),

    (2014, TIMESTAMP '2026-12-13 15:00:00', 'Pneumologie · 4e étage', 'Dispensation service',
     'PUI Centrale', 'UF-PNEU', 'Antibiothérapie probabiliste', 'M. Julien Perez'),

    (2015, TIMESTAMP '2026-12-13 10:45:00', 'Endocrinologie · 2e étage', 'Dispensation service',
     'Chambre froide 2–8°C', 'UF-ENDO', 'Réassort stylos insuline rapide', 'Dr. Claire Moreau'),

    (2016, TIMESTAMP '2026-12-12 17:25:00', 'Urgences adultes', 'Urgence vitale',
     'PUI Centrale', 'UF-URG', 'Déchocage — dotation d’urgence', 'Dr. Samira Haddad'),

    (2017, TIMESTAMP '2026-12-12 13:50:00', 'Neurologie · 3e étage', 'Dispensation service',
     'PUI Centrale', 'UF-NEURO', 'Dotation standard de service', 'M. Julien Perez'),

    (2018, TIMESTAMP '2026-12-12 09:20:00', 'Bloc opératoire central', 'Délivrance stupéfiants',
     'Coffre Stupéfiants', 'UF-BLOC', 'Double signature cadre de bloc', 'Dr. Samira Haddad'),

    (2019, TIMESTAMP '2026-12-11 16:35:00', 'Chirurgie orthopédique', 'Dispensation service',
     'PUI Centrale', 'UF-ORTHO', 'Antibioprophylaxie et antalgiques', 'M. Julien Perez'),

    (2020, TIMESTAMP '2026-12-11 11:55:00', 'Maternité · Salle de naissance', 'Dispensation nominative',
     'PUI Centrale', 'UF-MAT', 'Délivrance nominative post-partum', 'Dr. Claire Moreau'),

    (2021, TIMESTAMP '2026-12-11 08:30:00', 'Service Cardiologie · 3e étage', 'Dispensation service',
     'PUI Centrale', 'UF-CARD', 'Réassort armoire sécurisée', 'M. Julien Perez'),

    (2022, TIMESTAMP '2026-12-10 15:40:00', 'Destruction DASRI Pharma', 'Péremption / Destruction',
     'Coffre Stupéfiants', 'UF-STUP', 'Ampoules périmées détruites avec PV', 'Dr. Samira Haddad'),

    (2023, TIMESTAMP '2026-12-10 12:15:00', 'Néphrologie · Dialyse', 'Dispensation service',
     'PUI Centrale', 'UF-NEPH', 'Dotation séance hémodialyse', 'Dr. Claire Moreau'),

    (2024, TIMESTAMP '2026-12-10 09:05:00', 'Médecine interne · 2e étage', 'Dispensation service',
     'PUI Centrale', 'UF-MED', 'Commande hebdomadaire médecine interne', 'M. Julien Perez'),

    (2025, TIMESTAMP '2026-12-09 17:00:00', 'Réanimation polyvalente', 'Urgence vitale',
     'PUI Centrale', 'UF-REA', 'Renfort amines vasoactives', 'Dr. Samira Haddad'),

    (2026, TIMESTAMP '2026-12-09 14:10:00', 'Endocrinologie · 2e étage', 'Dispensation nominative',
     'Chambre froide 2–8°C', 'UF-ENDO', 'Traitement initiation patient diabétique', 'Dr. Claire Moreau'),

    (2027, TIMESTAMP '2026-12-09 10:25:00', 'Urgences adultes', 'Délivrance stupéfiants',
     'Coffre Stupéfiants', 'UF-URG', 'Réassort coffre SAU après inventaire', 'Dr. Samira Haddad'),

    (2028, TIMESTAMP '2026-12-08 16:45:00', 'Chirurgie viscérale', 'Dispensation service',
     'PUI Centrale', 'UF-CHIR', 'Dotation semaine 50', 'M. Julien Perez'),

    (2029, TIMESTAMP '2026-12-08 11:20:00', 'Gériatrie · Bâtiment B', 'Dispensation nominative',
     'PUI Centrale', 'UF-GER', 'Adaptation posologique validée', 'Dr. Claire Moreau'),

    (2030, TIMESTAMP '2026-12-08 08:15:00', 'Destruction DASRI Pharma', 'Péremption / Destruction',
     'Chambre froide 2–8°C', 'UF-PHARM', 'Excursion température isolée — mise en quarantaine', 'M. Julien Perez');

INSERT INTO ligne_sortie (
    sortie_id, numero_ligne, produit_id, quantite, stockage, code_uf
) VALUES
    ((SELECT id FROM sortie WHERE numero_sortie = 2006), 1, (SELECT id FROM produit WHERE code_ucd = '3400891420185'), 30, 'Rayon A · Étagère 02', 'UF-URG'),
    ((SELECT id FROM sortie WHERE numero_sortie = 2007), 1, (SELECT id FROM produit WHERE code_ucd = '3400892651042'), 12, 'Rayon B · Antibiotiques', 'UF-CHIR'),
    ((SELECT id FROM sortie WHERE numero_sortie = 2008), 1, (SELECT id FROM produit WHERE code_ucd = '3400895521109'), 10, 'Coffre Stupéfiants · Casier 03', 'UF-BLOC'),
    ((SELECT id FROM sortie WHERE numero_sortie = 2009), 1, (SELECT id FROM produit WHERE code_ucd = '3400891420185'), 8, 'Rayon A · Étagère 02', 'UF-PED'),
    ((SELECT id FROM sortie WHERE numero_sortie = 2010), 1, (SELECT id FROM produit WHERE code_ucd = '3400896604120'), 4, 'Chambre froide 2–8°C · Bac 02', 'UF-ONCO'),
    ((SELECT id FROM sortie WHERE numero_sortie = 2011), 1, (SELECT id FROM produit WHERE code_ucd = '3400893109821'), 6, 'Zone Haut Risque · Bac 04', 'UF-CARD'),
    ((SELECT id FROM sortie WHERE numero_sortie = 2012), 1, (SELECT id FROM produit WHERE code_ucd = '3400891420185'), 25, 'Rayon A · Étagère 02', 'UF-GER'),
    ((SELECT id FROM sortie WHERE numero_sortie = 2013), 1, (SELECT id FROM produit WHERE code_ucd = '3400895518734'), 12, 'Coffre Stupéfiants · Casier 01', 'UF-REA'),
    ((SELECT id FROM sortie WHERE numero_sortie = 2014), 1, (SELECT id FROM produit WHERE code_ucd = '3400892651042'), 15, 'Rayon B · Antibiotiques', 'UF-PNEU'),
    ((SELECT id FROM sortie WHERE numero_sortie = 2015), 1, (SELECT id FROM produit WHERE code_ucd = '3400896604120'), 10, 'Chambre froide 2–8°C · Bac 02', 'UF-ENDO'),
    ((SELECT id FROM sortie WHERE numero_sortie = 2016), 1, (SELECT id FROM produit WHERE code_ucd = '3400893109821'), 5, 'Zone Haut Risque · Bac 04', 'UF-URG'),
    ((SELECT id FROM sortie WHERE numero_sortie = 2017), 1, (SELECT id FROM produit WHERE code_ucd = '3400891420185'), 16, 'Rayon A · Étagère 02', 'UF-NEURO'),
    ((SELECT id FROM sortie WHERE numero_sortie = 2018), 1, (SELECT id FROM produit WHERE code_ucd = '3400895518734'), 8, 'Coffre Stupéfiants · Casier 01', 'UF-BLOC'),
    ((SELECT id FROM sortie WHERE numero_sortie = 2019), 1, (SELECT id FROM produit WHERE code_ucd = '3400892651042'), 9, 'Rayon B · Antibiotiques', 'UF-ORTHO'),
    ((SELECT id FROM sortie WHERE numero_sortie = 2020), 1, (SELECT id FROM produit WHERE code_ucd = '3400891420185'), 10, 'Rayon A · Étagère 02', 'UF-MAT'),
    ((SELECT id FROM sortie WHERE numero_sortie = 2021), 1, (SELECT id FROM produit WHERE code_ucd = '3400893109821'), 4, 'Zone Haut Risque · Bac 04', 'UF-CARD'),
    ((SELECT id FROM sortie WHERE numero_sortie = 2022), 1, (SELECT id FROM produit WHERE code_ucd = '3400895521109'), 3, 'Coffre Stupéfiants · Casier 03', 'UF-STUP'),
    ((SELECT id FROM sortie WHERE numero_sortie = 2023), 1, (SELECT id FROM produit WHERE code_ucd = '3400892651042'), 7, 'Rayon B · Antibiotiques', 'UF-NEPH'),
    ((SELECT id FROM sortie WHERE numero_sortie = 2024), 1, (SELECT id FROM produit WHERE code_ucd = '3400891420185'), 18, 'Rayon A · Étagère 02', 'UF-MED'),
    ((SELECT id FROM sortie WHERE numero_sortie = 2025), 1, (SELECT id FROM produit WHERE code_ucd = '3400893109821'), 12, 'Zone Haut Risque · Bac 04', 'UF-REA'),
    ((SELECT id FROM sortie WHERE numero_sortie = 2026), 1, (SELECT id FROM produit WHERE code_ucd = '3400896604120'), 5, 'Chambre froide 2–8°C · Bac 02', 'UF-ENDO'),
    ((SELECT id FROM sortie WHERE numero_sortie = 2027), 1, (SELECT id FROM produit WHERE code_ucd = '3400895518734'), 6, 'Coffre Stupéfiants · Casier 01', 'UF-URG'),
    ((SELECT id FROM sortie WHERE numero_sortie = 2028), 1, (SELECT id FROM produit WHERE code_ucd = '3400891420185'), 22, 'Rayon A · Étagère 02', 'UF-CHIR'),
    ((SELECT id FROM sortie WHERE numero_sortie = 2029), 1, (SELECT id FROM produit WHERE code_ucd = '3400892651042'), 4, 'Rayon B · Antibiotiques', 'UF-GER'),
    ((SELECT id FROM sortie WHERE numero_sortie = 2030), 1, (SELECT id FROM produit WHERE code_ucd = '3400896604120'), 2, 'Chambre froide 2–8°C · Bac 02', 'UF-PHARM');
