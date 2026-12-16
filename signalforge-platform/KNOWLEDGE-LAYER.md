# Knowledge layer

The platform stores knowledge in the `knowledge_items` table using the existing PostgreSQL/JPA configuration. The local H2 profile also works for development. Hibernate currently manages schema updates through the platform's existing `ddl-auto` setting.

## API

All routes are under `/api/v1/knowledge`.

| Method | Route | Purpose |
| --- | --- | --- |
| POST | `/` | Ingest a draft with `scope`, `title`, `content`, `sourceUri` and optional ISO-8601 `expiresAt`. Use the base path without the trailing slash. |
| GET | `/{id}?scope=team-a` | Read an item in its scope. |
| POST | `/{id}/validate?scope=team-a` | Validate a draft using a body such as `{"actor":"reviewer"}`. |
| POST | `/{id}/revoke?scope=team-a` | Revoke an item with the same actor body. |
| POST | `/search` | Retrieve ranked current, validated items. |
| POST | `/assess` | Return a reuse recommendation, matches and missing query terms. |

Search and assessment accept `{"scope":"team-a","query":"solar electricity","limit":10}`. Limit defaults to 10 and must be between 1 and 50.

## Behavior and limits

Items start as drafts. Validation records the reviewer and time. Revocation removes an item from retrieval. Expired items are excluded even if previously validated. Source URLs are recorded without fetching them. Content is immutable through the API; ingest a new item to revise it.

Retrieval uses case-insensitive word overlap in titles and content. Assessment recommends `REUSE` when the returned items collectively cover every meaningful query term, `PARTIAL_RESEARCH` when some terms match, and `FULL_RESEARCH` when none match. These are lexical suggestions and do not establish factual sufficiency or resolve contradictions. A reviewer or future evidence assessment should verify suitability before reuse. Search currently scans current items in the requested scope. Semantic search and pgvector can be added when needed.

Scope and actor are supplied by callers. The existing application does not authenticate these values here. Add authentication and authorization before exposing the API to untrusted clients.

Workflow routing, runtime calls and stage history are unchanged. These services are available for future workflow integration.