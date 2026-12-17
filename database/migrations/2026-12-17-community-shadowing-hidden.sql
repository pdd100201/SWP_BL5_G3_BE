USE korean_learning_v2;

ALTER TABLE community_shadowing_submissions
    MODIFY COLUMN status ENUM('PENDING_REVIEW','PUBLISHED','HIDDEN','REJECTED')
    NOT NULL DEFAULT 'PENDING_REVIEW';
