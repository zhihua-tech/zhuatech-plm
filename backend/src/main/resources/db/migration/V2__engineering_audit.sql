-- 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
ALTER TABLE plm_change_request
    ADD COLUMN revision BIGINT NOT NULL DEFAULT 0,
    ADD COLUMN created_by VARCHAR(40),
    ADD COLUMN submitted_by VARCHAR(40),
    ADD COLUMN approved_by VARCHAR(40),
    ADD COLUMN implemented_by VARCHAR(40),
    ADD COLUMN version_at_review VARCHAR(80);

CREATE TABLE plm_change_event (
    id BIGINT NOT NULL PRIMARY KEY AUTO_INCREMENT,
    change_id BIGINT NOT NULL,
    revision BIGINT NOT NULL,
    action VARCHAR(20) NOT NULL,
    previous_status VARCHAR(24) NOT NULL,
    new_status VARCHAR(24) NOT NULL,
    actor VARCHAR(40) NOT NULL,
    display_name VARCHAR(50) NOT NULL,
    role_name VARCHAR(24) NOT NULL,
    opinion VARCHAR(300) NOT NULL,
    evidence_ref VARCHAR(140),
    product_version VARCHAR(80),
    acted_at DATETIME(6) NOT NULL,
    title VARCHAR(140) NOT NULL,
    reason VARCHAR(300) NOT NULL,
    owner VARCHAR(40) NOT NULL,
    risk_level VARCHAR(16) NOT NULL,
    due_date DATE NOT NULL,
    change_type VARCHAR(20) NOT NULL,
    CONSTRAINT uk_plm_action_revision UNIQUE (change_id,revision),
    CONSTRAINT fk_plm_change_event FOREIGN KEY(change_id) REFERENCES plm_change_request(id)
);
CREATE INDEX idx_change_event_actor ON plm_change_event(actor,acted_at);
CREATE INDEX idx_change_status_due ON plm_change_request(status,due_date);
