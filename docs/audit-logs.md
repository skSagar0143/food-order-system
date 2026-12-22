# Audit log API

Super-admins can query authentication audit events using `GET /api/admin/audit-logs`. Optional filters: `userId`, `action`; pagination: `page` (zero-based) and `size` (1-100). Events are stored in MySQL `audit_logs`; passwords, access tokens and refresh tokens are never recorded.
