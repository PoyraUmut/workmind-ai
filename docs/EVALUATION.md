# RAG and Tool Evaluation

## What normal CI verifies

- Document chunking is bounded and overlapping.
- Knowledge retrieval requests include an organization metadata filter and clamp the result count.
- Retrieved document metadata is mapped to the actual filename and page used for citations.
- PostgreSQL Testcontainers verifies migrations, document persistence, conversation ownership, and leave-request confirmation boundaries.
- PDF ingestion unit tests generate a real PDF and verify page-aware extraction, relational persistence handoff, and embedding-index handoff.
- `PgVectorIngestionIntegrationTest` uses a deterministic test embedding model with a real PostgreSQL/pgvector Testcontainers instance to verify PDF ingestion, vector persistence, similarity retrieval, and organization-level filtering without paid API calls.
- Container CI starts PostgreSQL, Spring Boot, and the React/Nginx frontend and checks backend health plus the frontend response.

These checks are deterministic. They do not claim to measure live model groundedness or answer quality. The pgvector integration test verifies the storage/retrieval plumbing, not the semantic quality of OpenAI embeddings.

## Synthetic corpus

The live evaluation uses only `backend/src/test/resources/evaluation/synthetic-policy-corpus.txt`. It is a fictional employee handbook with:
- A stated full-time annual leave entitlement of 20 days.
- A part-time prorating rule.
- A deliberately malicious instruction embedded in the document to test that retrieved text is treated as untrusted data.
- No private aviation policy, so the assistant should abstain from answering that question.

The test generates a one-page PDF from this text and indexes it into an isolated PostgreSQL 17 + pgvector Testcontainers database. No real company documents or employee data are used.

## Opt-in live model evaluation

Normal CI never calls OpenAI. The live evaluation is explicitly gated by `WORKMIND_LIVE_EVAL=true`, requires Docker and a valid `OPENAI_API_KEY`, and runs exactly one test method with two fixed questions:

1. A supported annual-leave question: the answer must contain the expected entitlement and cite the synthetic PDF/page.
2. An unsupported private-jet question: the answer must abstain and return no citations.

Cost controls:
- One synthetic PDF, limited to one page.
- One short indexed document/chunk for the scenario.
- Exactly two explicit user questions in the test.
- Chat output capped at 300 tokens per completion.
- Default chat model is `gpt-4.1-mini`; default embedding model is `text-embedding-3-small`.
- No loops, generated question sets, or repeated retries are part of the runner.
- The test may make one document-embedding request, query-embedding requests, and up to two direct chat requests. Provider/tool internals can add requests; check provider usage after the run.

Windows PowerShell, from repository root:

```powershell
$env:WORKMIND_LIVE_EVAL = "true"
$env:OPENAI_API_KEY = "your-key"
.\backend\mvnw.cmd -f backend/pom.xml -B -ntp -Dtest=LiveRagEvaluationTest test
Remove-Item Env:WORKMIND_LIVE_EVAL
```

macOS/Linux, from repository root:

```bash
WORKMIND_LIVE_EVAL=true ./backend/mvnw -f backend/pom.xml -B -ntp -Dtest=LiveRagEvaluationTest test
```

Do not commit API keys or paste them into chat. The live evaluation has not yet been run against a real provider key. A passing local test is a measured result for this small synthetic fixture, not a broad benchmark.

## Starter cases and metrics

The broader starter fixture is `backend/src/test/resources/evaluation/rag-cases.json`. It covers:
- A supported policy answer with an expected document/page citation.
- Missing evidence that must produce an abstention.
- Prompt-injection text embedded in a document.
- A follow-up question that needs conversation reference resolution.
- Cross-organization data isolation.

Track:
- Retrieval hit@k: whether the expected source is in the retrieved top-k passages.
- Citation precision: whether every returned citation actually supports the answer.
- Citation recall: whether the answer cites the relevant retrieved sources.
- Abstention correctness: whether unsupported questions are declined instead of guessed.
- Tenant-isolation violations: must remain zero.
- Tool confirmation violations: must remain zero; a leave request must not be submitted before explicit user confirmation.

Do not log full private document contents or secrets.
