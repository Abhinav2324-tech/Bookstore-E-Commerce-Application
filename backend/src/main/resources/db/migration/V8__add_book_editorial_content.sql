-- Add optional editorial content without changing existing inventory or customer references.
-- The cover stays in image_url to preserve compatibility with the storefront and admin clients.
-- Supplementary URLs use the same column limits as the original cover field.
-- Older rows remain valid and can be enriched by an administrator.
ALTER TABLE books ADD COLUMN description VARCHAR(6000);
ALTER TABLE books ADD COLUMN back_image_url VARCHAR(2048);
ALTER TABLE books ADD COLUMN preview_image_url VARCHAR(2048);
