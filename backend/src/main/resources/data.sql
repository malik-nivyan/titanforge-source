-- Safe local starter rows for the legacy staff membership catalogue.
-- Demo login seeding was removed; existing login and member records are preserved.
INSERT IGNORE INTO membership (Membership_id, Name, Duration_months, Fee) VALUES
    (1, 'Basic Monthly', 1, 3000),
    (2, 'Quarterly',     3, 8000),
    (3, 'Annual Gold',   12, 28000);
