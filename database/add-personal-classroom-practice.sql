-- Run on the project database before using personal classroom practice tests.
-- Existing learner documents are preserved.
CREATE TABLE IF NOT EXISTS learner_documents (
  owner_name VARCHAR(254) NOT NULL,
  document_type VARCHAR(40) NOT NULL,
  code VARCHAR(80) NOT NULL,
  payload JSON NOT NULL,
  updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (owner_name, document_type, code)
) CHARACTER SET utf8mb4;
