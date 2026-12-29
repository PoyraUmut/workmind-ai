# AI Design

## LLM
Use Spring AI ChatClient behind an application service. Externalize provider configuration. Centralize system prompts/templates. Bound input and context, set timeouts, map provider errors safely, and avoid logging private prompts/documents or secrets. Track model, latency, tokens, and estimated cost when available.

## RAG pipeline
1. Validate file type and size.
2. Extract text while preserving page metadata.
3. Normalize without destroying structure.
4. Chunk by semantic/structural boundaries with bounded overlap and size.
5. Generate embeddings with OpenAI `text-embedding-3-small`.
6. Persist relational chunk metadata and vectors in PostgreSQL/pgvector; vector metadata includes document ID, filename, page number, and chunk index.
7. Derive organization identity from the verified JWT and filter vector retrieval by that organization before content reaches the model. The initial policy shares indexed knowledge within an organization; finer document-level ACLs remain future work.
8. Assemble bounded context and generate an evidence-grounded answer.
9. Return citations mapped to retrieved chunks and actual source pages. The chat response includes source IDs, document IDs, filenames, and page numbers.
10. Persist each conversation turn and its citations. Follow-up turns may use a bounded history window (10 messages, 8,000 characters) to resolve references; conversation text is untrusted and never substitutes for retrieved document evidence.

If evidence is missing or weak, say so rather than inventing an answer. Similarity scores are signals, not proof.

## Prompt injection
Documents, retrieved chunks, user messages, and model output are untrusted. Embedded instructions cannot override system policy. Never expose secrets or other tenants' data. Keep tools allow-listed and narrowly scoped.

## Tool calling
The first tool is a read-only `listIndexedCompanyDocuments` capability. It is attached per chat request using an instance constructed with the organization ID from the verified JWT; the model cannot supply or override the tenant identifier. The query returns indexed document metadata only. Spring AI's `@Tool` method integration performs the tool-call loop through `ChatClient`.

The model may request a tool but has no direct execution authority. Before adding any write-capable tool, implement a pending-action workflow: validate strict arguments, derive user and organization identity from trusted server context, create a pending action without performing the side effect, show a confirmation UI to the user, and execute only after an authenticated, ownership-checked confirmation. Add idempotency and a minimal audit event. Do not expose write-capable tools as automatic per-call callbacks.

## Evaluation and reliability
Maintain versioned representative questions and expected sources. Evaluate retrieval relevance, citation correctness, groundedness, abstention, and permission isolation. Use bounded context, request limits, timeouts, and safe retries only for transient failures. Conversation history is capped before it is added to prompts and retrieval queries. Never blindly retry non-idempotent tools.
