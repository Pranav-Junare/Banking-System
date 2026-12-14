-- Optional one-time migration for databases created by the earlier single-table version.
-- Start the updated app once so Hibernate creates user_accounts, admin_accounts, accounts,
-- then stop it and run this script. It copies records and leaves app_users untouched as backup.

INSERT INTO user_accounts (id, name, email, password, role)
SELECT old_user.id, old_user.name, old_user.email, old_user.password, 'USER'
FROM app_users old_user
WHERE old_user.role = 'USER'
  AND NOT EXISTS (SELECT 1 FROM user_accounts current_user WHERE current_user.id = old_user.id);

INSERT INTO admin_accounts (id, name, email, password, role)
SELECT old_admin.id, old_admin.name, old_admin.email, old_admin.password, 'ADMIN'
FROM app_users old_admin
WHERE old_admin.role = 'ADMIN'
  AND NOT EXISTS (SELECT 1 FROM admin_accounts current_admin WHERE current_admin.id = old_admin.id);

INSERT INTO accounts (account_number, balance, account_type, version, customer_id, created_at)
SELECT CONCAT('10', LPAD(CAST(customer.id AS CHAR), 10, '0')),
       COALESCE(old_user.balance, 1000.00), 'SAVINGS', 0, customer.id, CURRENT_TIMESTAMP
FROM user_accounts customer
JOIN app_users old_user ON old_user.id = customer.id AND old_user.role = 'USER'
WHERE NOT EXISTS (SELECT 1 FROM accounts a WHERE a.customer_id = customer.id);
