# RAG and Tool Evaluation

## What CI currently verifies

- Document chunking is bounded and overlapping.
- Knowledge retrieval requests include an organization metadata filter and clamp the result count.
- Retrieved document metadata is mapped to the actual filename and page used for citations.
- PostgreSQL Testcontainers verifies migrations, document persistence, conversation ownership, and leave-request confirmation boundaries.
- Container CI starts PostgreSQL, Spring Boot, and the React/Nginx frontend and checks backend health plus the frontend response.

These checks are deterministic. They do not claim to measure live model groundedness or answer quality.

## Evaluation cases

The starter fixture is backend/src/test/resources/evaluation/rag-cases.json. It covers:
- A supported policy answer with an expected document/page citation.
- Missing evidence that must produce an abstention.
- Prompt-injection text embedded in a document.
- A follow-up question that needs conversation reference resolution.
- Cross-organization data isolation.

Replace the illustrative document names/pages with a small synthetic policy corpus before running a live evaluation. Do not add real customer documents or secrets to the repository.

## Metrics

Track:
- Retrieval hit@k: whether the expected source is in the retrieved top-k passages.
- Citation precision: whether every returned citation actually supports the answer.
- Citation recall: whether the answer cites the relevant retrieved sources.
- Abstention correctness: whether unsupported questions are declined instead of guessed.
- Tenant-isolation violations: must remain zero.
- Tool confirmation violations: must remain zero; a leave request must not be submitted before explicit user confirmation.

## Running checks

Run deterministic checks with:

\`\`\`bash
mvn -f backend/pom.xml test
\`\`\`

Live model evaluations are intentionally not part of normal CI because they require paid provider credentials and can be nondeterministic. When a synthetic corpus and API key are available, run a separately controlled evaluation, record model/version/configuration, and review failures manually. Never log full private document contents or secrets.
