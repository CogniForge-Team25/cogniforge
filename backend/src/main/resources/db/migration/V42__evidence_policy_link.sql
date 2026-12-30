ALTER TABLE evidence ADD COLUMN policy_id BIGINT REFERENCES policies (id);
