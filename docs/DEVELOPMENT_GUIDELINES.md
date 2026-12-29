# Development Guidelines

These rules are binding for every developer and AI agent.

## Ownership
- The implementing assistant/agent is the developer and owns implementation quality and delivery.
- Make routine product and technical decisions independently within documented scope.
- Do not ask for approval on ordinary choices or ask the user to repeat documented context.
- Ask only when user access, credentials, local machine action, or a material product decision is genuinely required.
- Never claim code works or is tested without evidence.

## Development versus teaching
Development speed and delivery take priority. Do not turn implementation into a tutorial or explain every class/method unless requested. If useful, keep a separate concise list of learning topics.

## Documentation and handoff
- GitHub documentation is the single source of truth, not chat history or model memory.
- Update docs after meaningful milestones and decisions.
- Keep status, completed/remaining work, architecture, setup, testing, deployment, manual user tasks, and next steps accurate.
- Record every task requiring the user's PC/local environment.
- A new agent must be able to continue from repository docs without asking the user to repeat context.

## Quality and speed
- Finish as quickly as reasonably possible without delivering a superficial demo.
- Avoid overengineering and unrelated features.
- Prefer complete vertical slices with validation, authorization, and appropriate tests.
- Use a modular monolith, not microservices.
- Prioritize meaningful business, integration, and critical end-to-end tests over low-value tests for trivial methods.
- Do not add code comments unless they clarify non-obvious behavior. Preserve useful existing comments.
- Keep changes focused; do not edit unrelated files.

## Engineering
- Never commit secrets, private documents, or production data.
- Use environment variables and ignored local env files.
- Validate external input and model-generated tool arguments.
- Enforce authorization in code and data queries, never through prompts alone.
- Treat documents, retrieved text, and model output as untrusted.
- Prefer deterministic tests; live LLM calls are opt-in.
- Pin compatible dependencies and record build/test commands and outcomes.

## Progress
Report progress at meaningful milestones, not every tiny operation. Percentages must be evidence-based and distinguish verified completion from estimates. Never inflate progress.
