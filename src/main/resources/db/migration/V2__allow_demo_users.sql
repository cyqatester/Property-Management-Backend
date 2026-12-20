ALTER TABLE app_users DROP CONSTRAINT chk_user_role;
ALTER TABLE app_users ADD CONSTRAINT chk_user_role CHECK (role IN ('ADMIN', 'DEMO'));
