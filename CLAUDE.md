# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project context

"Engineering Intelligence Assistant" — a Spring Boot 3.5 / Java 21 learning project built day-by-day for the CCAR-F (Claude Certified Architect – Foundations) curriculum. `PLAN.md` is the curriculum/roadmap and `README.md` is the per-day completion log; update the README status log when a day's work is finished. (Note the package/artifact name is spelled `Iintelligence` — keep it consistent.)
### Development Rules

- Do not modify source files without explicit approval.
- Prefer minimal changes over architectural redesign.
- Never hardcode or print API keys, passwords, or tokens.
- Explain proposed changes before implementing them.

## Commands

Use the Maven wrapper (`./mvnw` in bash, `.\mvnw.cmd` in PowerShell):

- Build: `./mvnw clean package` (add `-DskipTests` to skip tests)
- Run: `./mvnw spring-boot:run` (port 8080)
- All tests: `./mvnw test`
- Single test: `./mvnw test -Dtest=ClassName#methodName`

Required environment variables: `ANTHROPIC_API_KEY`, `MCP_DEV_PASSWORD`.

**Startup depends on external services.** The app (and the `@SpringBootTest` context-load test) will fail unless the MCP server is reachable at `http://localhost:8081/mcp`: the Spring AI MCP client connects at startup, and `McpClientVerification` is a `CommandLineRunner` that lists resources/prompts, reads `architecture://authentication`, fetches the `security-review` prompt, and calls the `search_jira_issue` tool, throwing if it's missing. Sibling projects in the parent directory:
- `../engineering-mcp-server` — Spring Boot MCP server (port 8081, Basic auth, role-based tool authorization)
- `../engineering-agent` — Python Agent SDK service (`agent_api.py`, `POST /agent/review` on port 8000)

## Architecture

Two REST entry points:

1. **`POST /analyze`** (`AnalysisController` → `ClaudeService.analyzeCode`) — calls the Claude Messages API directly via `RestClient` (raw JSON maps, no Anthropic SDK; model is hardcoded in `ClaudeService`).
   - Prompt = role constant + task text per `AnalysisType` (SUMMARY, BUG_REVIEW, SECURITY_REVIEW, PERFORMANCE_REVIEW) + `previousFindings` from `ConversationContext` + code, built through `buildBasePrompt`.
   - For `SECURITY_REVIEW`, MCP context is prepended: the `architecture://authentication` resource and `security-review` prompt fetched from the (single, enforced) MCP client.
   - Structured output is enforced both by `output_config` JSON schema and by prompt text; the final text is stripped of code fences and deserialized into `CodeReviewResult` (`riskLevel`, `issues`, `recommendations`).
   - **Manual agentic tool loop** (max 5 rounds): on `stop_reason == tool_use`, tools are dispatched by name in a `switch`, results appended as `tool_result` blocks (with `is_error` on failure), and the full assistant content is replayed. Any other stop reason besides `end_turn` throws.
2. **`POST /agent/analyze`** (`AgentReviewController` → `PythonAgentService`) — forwards `{"prompt": ...}` to the Python agent service (`engineering.agent.url`) and returns `{"review": ...}`. Multi-agent orchestration lives in the Python service, not here.

### Tools: hybrid local + MCP

`ToolDefinitionService.getTools()` builds the tool list sent to Claude:
- `search_design_document` → local `DesignDocumentService`
- `search_code_repository` → local `CodeRepositoryService`
- `search_jira_issue` → **remote MCP tool**; its name/description/schema are pulled from `SyncMcpToolCallbackProvider` and execution goes through the MCP callback. `JiraSearchService` is a legacy local implementation no longer used for dispatch.

Adding a tool requires changes in both `ToolDefinitionService` (definition) and the dispatch `switch` in `ClaudeService`. Local tool services return mock data and signal bad input with `IllegalArgumentException`, which the dispatcher turns into an `is_error` tool result rather than failing the request.

### Config
- `McpClientSecurityConfig` adds a Basic `Authorization` header to MCP HTTP requests (`mcp.auth.username` / `mcp.auth.password`).
- MCP client is SYNC, streamable-HTTP, connection name `engineering-server` (see `application.properties`).

### Service Dependencies

- Engineering Intelligence Assistant: 8080
- Engineering MCP Server: 8081
- Python Agent Service: 8000
