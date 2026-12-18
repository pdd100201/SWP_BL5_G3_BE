CREATE TABLE blog_comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    slug VARCHAR(160) NOT NULL,
    author_email VARCHAR(254) NOT NULL,
    content VARCHAR(1000) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_blog_comments_slug_created (slug, created_at),
    CONSTRAINT fk_blog_comments_article FOREIGN KEY (slug) REFERENCES blog_articles(slug) ON DELETE CASCADE
) CHARACTER SET utf8mb4;

CREATE TABLE blog_comment_likes (
    comment_id BIGINT NOT NULL,
    learner_email VARCHAR(254) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (comment_id, learner_email),
    CONSTRAINT fk_blog_comment_likes_comment FOREIGN KEY (comment_id) REFERENCES blog_comments(id) ON DELETE CASCADE
) CHARACTER SET utf8mb4;
