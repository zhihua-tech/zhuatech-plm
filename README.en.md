[简体中文](README.md) | **English**

## Preview and import a review ledger

Open /operations.html and expand the CSV panel after signing in. Columns in this project's template: id, netUsage, yieldPct, substitutePct, primaryUnitCost, substituteUnitCost, substituteApproved.

Download the empty template or the example. Save UTF-8 CSV with a header (reordering is supported). Keep identifiers and decimals as text; use YYYY-MM-DD dates and the listed option codes. Files are limited to 1 MiB and 100 items after merging. The output report is not the input template.

Append refuses existing IDs. Merge uses a case-insensitive ID to update rows or add new ones, preserving unmentioned records. Replace removes absent rows. Check the insert/update/unchanged/removal preview first. Any error blocks the entire import. Download the issue list and correct the source file before trying again.

Confirm destructive changes explicitly. Evaluation is separate; a pinned baseline survives import. Undo restores the previous rows only before further edits or a date change. Reloading or ending the session clears the preview and undo buffer. Files are parsed locally. Running calculations sends business fields to the authenticated service but never posts a transaction. Protect downloaded files. See [ledger-import.js](frontend/public/ledger-import.js).

## Engineering change approvals and evidence

After sign-in, open Engineering Changes to create and revise a draft. Choose a product, check its BOM and documents, and submit to freeze the product version. An independent reviewer approves or returns it. High-risk approval, implementation and verification require reference numbers. The engineer records implementation; the reviewer verifies or sends the change back for correction. A changed product revision requires a new review. Read the last 100 events and field snapshots in the detail drawer. Export includes all filtered pages.

Back up MySQL before Flyway V2__engineering_audit.sql. Existing rows start at revision zero with no fabricated signatures. Return legacy changes without prerequisite decisions for re-review. GET /api/plm/changes/{id} returns permitted actions. PUT with expectedRevision edits a draft. PATCH /api/plm/changes/{id}/advance requires action, opinion, expectedRevision and applicable reference. Refresh on 409. Bodyless advances are no longer supported. Remove sample users and replace the application secret before non-demo use.

## PLM · Period-to-period exception review

**Shared workstations:** Select **结束本次核算** to clear inputs, baseline, results and credentials from this tab. This does not log out of the main application. Access denial also clears the workspace. Remove any downloaded files separately.

On `/operations.html`, evaluate a batch, pin it, edit the current inputs and evaluate again. Compare by case-insensitive ID and export filtered metric changes as CSV. A missing row is not a resolution. Authenticated POST `/api/operations-review/movement` takes two evaluation inputs (baseline, current), re-evaluates both under the installed rules and never writes business data. Combined limit: 256 KiB, subject to parser limits. Baselines are held only in page memory.

**Input evidence.** Compare matched IDs by normalized input values independently of the decision and computed metrics. Each change includes `inputState` and `inputChanges`. Use ID, input status and decision movement together. CSV labels input vs output and uses current minus baseline for decimal differences. Dates are displayed separately. These are observations, not proof of causation.

## Update: business batch validation

An authenticated CSV preflight workspace now validates the project-specific contract, duplicate business keys and cross-field rules. It reports physical row numbers, supports templates, and escapes spreadsheet formulas on export. Decimal values remain strings. This is read-only: it does **not** import records, approve transactions or certify the complete application for production. See [the field contract and API guide](docs/BATCH-PREFLIGHT.md).

# ZhuaTech Product Lifecycle Management

> A source-available enterprise project by [ZhuaTech](https://www.zhuatech.cn/en.html) for manufacturing planning, execution, quality, and traceability.

ZhuaTech Product Lifecycle Management provides a practical, self-hosted foundation for manufacturing planning, execution, quality, and traceability. It is designed for manufacturing planners, production teams, quality teams, and plant managers, with clear business records, controlled workflows, operational visibility, and auditable actions.

This repository is intended for learning, technical evaluation, and non-commercial collaboration. The included implementation, tests, database resources, and container configuration provide a reproducible starting point for further enterprise adaptation.

**Search topics:** enterprise product lifecycle management, self-hosted product lifecycle management, Java Spring Boot enterprise software, digital transformation.


## Update: BOM yield and substitute cost

This release adds an authenticated, structured batch workspace at `/operations.html`, backed by project-specific deterministic calculations, explicit validation, explainable decisions, and CSV/JSON exports. Decimal values are preserved exactly; no external model call is made.

Results are **read-only decision support**, not approvals or posted transactions. The feature does not send payments, sign contracts, destroy records, or control devices, and does not certify the whole application for production. See [the calculation contract and API guide](docs/OPERATIONS-REVIEW.md).
## Product Scope

- **Primary users:** Manufacturing planners, production teams, quality teams, and plant managers.
- **Deployment model:** Self-hosted, with container-based local deployment where supported.
- **Governance baseline:** Role-aware operations, validation, approval boundaries, exception handling, and auditability.
- **Production boundary:** Review security, identity, backup, observability, capacity, and compliance controls before production use.

## Capability Map

- **User** — Manage user with ownership, validation, and explicit lifecycle states.
- **Product** — Coordinate product through controlled workflows and approval gates.
- **Part** — Track part metrics, exceptions, deadlines, and follow-up actions.
- **Bom Item** — Preserve bom item evidence in searchable, traceable operational history.
- **Change Request** — Expose change request in role-aware user and administration workspaces.
- **Technical Document** — Connect technical document to external systems through configurable integration boundaries.

## Technology Baseline

**Technology stack:** Java 21 · Spring Boot · Vue 3 · Vite · MySQL 8 · Docker Compose

### Repository Layout

- `backend/` — Java backend, domain services, APIs, validation, and automated tests
- `frontend/` — responsive user and administration interfaces
- `deploy/` — deployment and operations resources
- `docs/` — architecture, operations, screenshots, and supporting documentation
- `compose.yaml` — local multi-service orchestration

## Run Locally

```bash
docker compose up -d --build
```

- Review `compose.yaml` before changing published ports, storage paths, or production credentials.

## Verification

Run the checks supported by this repository before changing or deploying it:

```bash
cd backend && mvn test
cd frontend && npm ci && npm run build
```

## Interface Preview

### Plm Lifecycle Dashboard

![Plm Lifecycle Dashboard](docs/images/plm-lifecycle-dashboard.png)

### Plm Product Bom

![Plm Product Bom](docs/images/plm-product-bom.png)

### Plm Change Center

![Plm Change Center](docs/images/plm-change-center.png)

### Plm Engineer Workbench

![Plm Engineer Workbench](docs/images/plm-engineer-workbench.png)

## Security and Production Readiness

- Never commit real passwords, API keys, tokens, certificates, customer data, or production connection strings.
- Replace all local demonstration credentials and secrets before deployment.
- Apply least privilege, tenant isolation, backup and restore drills, monitoring, rate limiting, and vulnerability management.
- Please report security issues privately through the contact channels below instead of publishing sensitive details.

## Usage and Commercial Licensing

Copyright © 2026 Shanghai Rujing Zhihua Information Technology Co., Ltd.

This project is a publicly available source edition intended solely for personal learning, technical research, and non-commercial communication. Commercial use, paid delivery, resale, hosted commercial services, and commercial derivative distribution require prior written authorization from the copyright holder.

Third-party dependencies remain subject to their respective licenses. Review the repository `LICENSE` and `NOTICE` files before use.

## Commercial Licensing and Enterprise Services

For commercial licensing, private deployment, enterprise customization, software outsourcing, implementation services, FDE outsourcing, OPC technical support, or AI transformation consulting, contact ZhuaTech:

- Email: [han@zhuatech.cn](mailto:han@zhuatech.cn)
- Email: [jack@zhuatech.cn](mailto:jack@zhuatech.cn)
- [WhatsApp: +86 17521234993](https://wa.me/8617521234993)
- Website: [https://www.zhuatech.cn/en.html](https://www.zhuatech.cn/en.html)

## About ZhuaTech

[ZhuaTech](https://www.zhuatech.cn/en.html) is operated by Shanghai Rujing Zhihua Information Technology Co., Ltd. We support small and medium-sized enterprises with digital transformation, AI adoption, enterprise software implementation, custom development, software project outsourcing, FDE services, OPC integration, and long-term technical support.
