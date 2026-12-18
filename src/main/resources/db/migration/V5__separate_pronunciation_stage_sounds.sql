-- Stage sounds continue to use the existing SOUND enum value. They are
-- separated from the standalone vocabulary catalog by their code prefix in
-- the repository queries; introducing a new enum value would break existing
-- databases whose item_type column is intentionally constrained.
SELECT 1;
