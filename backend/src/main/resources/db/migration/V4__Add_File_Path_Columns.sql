-- Reconcile schema with JPA entities. Previously the runtime relied on
-- hibernate ddl-auto=update to paper over these gaps; with Flyway owning the
-- schema and Hibernate in validate mode, they must be captured explicitly.

-- 1. file_path columns for the file-upload feature (Assignment / Submission).
ALTER TABLE assignments ADD COLUMN file_path VARCHAR(255);
ALTER TABLE submissions ADD COLUMN file_path VARCHAR(255);

-- 2. Align column types with the entity mappings.
--    Alert.attendancePercentage is a Double  -> DOUBLE PRECISION (was DECIMAL).
--    RefreshToken.expiryDate is an Instant   -> TIMESTAMP WITH TIME ZONE (was TIMESTAMP).
--    "SET DATA TYPE" is accepted by both H2 (PostgreSQL mode) and PostgreSQL.
ALTER TABLE parent_alerts ALTER COLUMN attendance_percentage SET DATA TYPE DOUBLE PRECISION;
ALTER TABLE refresh_tokens ALTER COLUMN expiry_date SET DATA TYPE TIMESTAMP WITH TIME ZONE;
