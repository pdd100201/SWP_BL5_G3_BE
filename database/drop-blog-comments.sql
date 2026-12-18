-- Permanently deletes Blog comments and likes. Back up first if needed.
-- Run in the application's MySQL database.
DROP TABLE IF EXISTS blog_comment_likes;
DROP TABLE IF EXISTS blog_comments;
