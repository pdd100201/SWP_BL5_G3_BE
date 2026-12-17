-- Preserve rejected applications while allowing one active application per account.
ALTER TABLE tutor_applications
  DROP INDEX uq_tutor_application_pending,
  ADD COLUMN active_applicant_id BIGINT UNSIGNED
    GENERATED ALWAYS AS (CASE WHEN status IN ('PENDING', 'APPROVED') THEN applicant_id ELSE NULL END) STORED,
  ADD UNIQUE KEY uq_tutor_application_active (active_applicant_id),
  ADD KEY ix_tutor_application_applicant_created (applicant_id, created_at DESC);
