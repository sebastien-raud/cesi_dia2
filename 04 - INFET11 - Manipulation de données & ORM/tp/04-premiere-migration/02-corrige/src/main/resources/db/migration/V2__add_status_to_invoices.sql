-- Statut d'une facture : les factures déjà enregistrées reçoivent la valeur par défaut DRAFT
ALTER TABLE invoices ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'DRAFT';
