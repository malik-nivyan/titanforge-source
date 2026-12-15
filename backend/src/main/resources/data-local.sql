-- Optional public subscription catalogue for explicitly enabled local development.
INSERT IGNORE INTO subscription_plan (Plan_id, Name, Monthly_fee, Checkins_per_month, Description) VALUES
    (1, 'Basic',   3000, 8,  'Access to partner gyms with eight monthly check-ins.'),
    (2, 'Plus',    5500, 20, 'More monthly check-ins across partner gyms.'),
    (3, 'Unlimited', 9000, NULL, 'Unlimited check-ins across partner gyms.');
