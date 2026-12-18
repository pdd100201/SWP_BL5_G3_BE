-- Run once in the application's MySQL database to enable certificate uploads.
ALTER TABLE tutor_applications
  ADD COLUMN certificate_name VARCHAR(255) NULL,
  ADD COLUMN certificate_type VARCHAR(40) NULL,
  ADD COLUMN certificate_image MEDIUMBLOB NULL;
