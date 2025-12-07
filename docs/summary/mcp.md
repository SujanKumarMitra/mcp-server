# MCP Documentation Summary

## Table of Contents

### 1. Documentation
- [1.1 Getting Started](#11-getting-started)
  - [1.1.1 What is MCP?](#111-what-is-mcp)
- [1.2 About MCP](#12-about-mcp)
  - [1.2.1 Architecture](#121-architecture)
  - [1.2.2 Servers](#122-servers)
  - [1.2.3 Clients](#123-clients)
  - [1.2.4 Versioning](#124-versioning)
- [1.3 Develop with MCP](#13-develop-with-mcp)
  - [1.3.1 Connect to Local MCP Servers](#131-connect-to-local-mcp-servers)
  - [1.3.2 Connect to Remote MCP Servers](#132-connect-to-remote-mcp-servers)
  - [1.3.3 Build MCP Server](#133-build-mcp-server)
  - [1.3.4 Build MCP Client](#134-build-mcp-client)
  - [1.3.5 SDKs](#135-sdks)
  - [1.3.6 MCP Authentication](#136-mcp-authentication)

### 2. Specification
- [2.1 Introduction](#21-introduction)
- [2.2 Architecture](#22-architecture)
- [2.3 Base Protocol](#23-base-protocol)
  - [2.3.1 Overview](#231-overview)
  - [2.3.2 Lifecycle](#232-lifecycle)
  - [2.3.3 Transports](#233-transports)
  - [2.3.4 Authorization](#234-authorization)
  - [2.3.5 Security Best Practices](#235-security-best-practices)
  - [2.3.6 Utilities: Cancellation](#236-utilities-cancellation)
  - [2.3.7 Utilities: Ping](#237-utilities-ping)
  - [2.3.8 Utilities: Progress](#238-utilities-progress)
  - [2.3.9 Utilities: Tasks](#239-utilities-tasks)
- [2.4 Client Features](#24-client-features)
  - [2.4.1 Roots](#241-roots)
  - [2.4.2 Sampling](#242-sampling)
  - [2.4.3 Elicitation](#243-elicitation)
- [2.5 Server Features](#25-server-features)
  - [2.5.1 Overview](#251-overview)
  - [2.5.2 Prompts](#252-prompts)
  - [2.5.3 Resources](#253-resources)
  - [2.5.4 Tools](#254-tools)
  - [2.5.5 Utilities: Completion](#255-utilities-completion)
  - [2.5.6 Utilities: Logging](#256-utilities-logging)
  - [2.5.7 Utilities: Pagination](#257-utilities-pagination)
  - [2.5.8 Schema Reference](#258-schema-reference)

---

## 1. Documentation

### 1.1 Getting Started

#### 1.1.1 What is MCP?

**Reference:** https://modelcontextprotocol.io/docs/getting-started/intro.md

MCP (Model Context Protocol) is an open-source standard that enables AI applications to connect with external systems. It provides a standardized interface for AI applications like Claude or ChatGPT to access data sources (files, databases), tools (search engines, calculators), and workflows (specialized prompts).

**Key Analogy:** MCP functions like a USB-C port for AI—providing a universal connection standard between AI applications and external systems.

**Use Cases:**
- Personal AI assistants accessing Google Calendar and Notion
- Code generation tools using Figma designs to create web apps
- Enterprise chatbots querying multiple organizational databases
- AI models creating 3D designs in Blender and controlling 3D printers

**Benefits by Stakeholder:**
- **Developers:** Reduced development time and complexity for AI integrations
- **AI Applications:** Access to ecosystem of data sources, tools, and enhanced capabilities
- **End-users:** More capable AI applications that can access data and perform actions

---

### 1.2 About MCP

#### 1.2.1 Architecture

**Reference:** https://modelcontextprotocol.io/docs/learn/architecture.md

MCP follows a client-server architecture with two main layers: data layer and transport layer.

**Participants:**
- **MCP Host:** AI application (e.g., Claude Desktop, VS Code) that manages multiple MCP clients
- **MCP Client:** Component maintaining one-to-one connection with an MCP server
- **MCP Server:** Program providing context to clients (can run locally or remotely)

**Layers:**

1. **Data Layer (JSON-RPC 2.0 based):**
   - Lifecycle management: Connection initialization, capability negotiation, termination
   - Server features: Tools (executable functions), Resources (data sources), Prompts (interaction templates)
   - Client features: Sampling (LLM completions), Elicitation (user input), Logging
   - Utility features: Notifications, progress tracking, tasks (experimental)

2. **Transport Layer:**
   - **Stdio transport:** Local process communication via standard I/O
   - **Streamable HTTP transport:** Remote communication via HTTP POST with SSE support, OAuth recommended

**Key Protocol Concepts:**

- **Primitives:** Core building blocks defining what clients/servers can offer
  - Server primitives: Tools, Resources, Prompts (with `*/list`, `*/get`, `tools/call` methods)
  - Client primitives: Sampling, Elicitation, Logging
  - Utility primitives: Tasks for durable execution

- **Lifecycle:** Stateful protocol requiring capability negotiation via `initialize` request

- **Notifications:** Real-time updates (e.g., `tools/list_changed`) for dynamic synchronization

**Example Flow:**
1. Initialize connection with capability negotiation
2. Discover tools via `tools/list`
3. Execute tools via `tools/call` with structured arguments
4. Receive notifications for real-time updates

---

#### 1.2.2 Servers

**Reference:** https://modelcontextprotocol.io/docs/learn/server-concepts.md

MCP servers expose capabilities through three core building blocks:

**1. Tools** (Model-controlled)
- Executable functions LLMs can invoke to perform actions
- Schema-defined with JSON Schema validation
- Protocol: `tools/list` (discover), `tools/call` (execute)
- Examples: searchFlights(), createCalendarEvent(), sendEmail()
- User control via approval dialogs, permissions, activity logs

**2. Resources** (Application-driven)
- Structured data access from files, APIs, databases
- Unique URIs with MIME types (e.g., `file:///path/doc.md`)
- Two patterns:
  - Direct resources: Fixed URIs (`calendar://events/2024`)
  - Resource templates: Dynamic URIs with parameters (`travel://activities/{city}/{category}`)
- Protocol: `resources/list`, `resources/templates/list`, `resources/read`, `resources/subscribe`
- Supports parameter completion for discovery

**3. Prompts** (User-controlled)
- Reusable templates with parameterized inputs
- Explicitly invoked, not automatic
- Protocol: `prompts/list`, `prompts/get`
- Example: "plan-vacation" with destination, duration, budget, interests parameters
- Exposed via slash commands, command palettes, UI buttons

**Multi-Server Integration:**
Servers combine capabilities through unified interface. Example travel planning flow:
1. User invokes prompt with parameters
2. Selects resources (calendar, preferences, past trips)
3. AI reads resources for context
4. AI executes tools (search flights, check weather, book hotel, update calendar)
5. Result: Complete booking across multiple servers

---

#### 1.2.3 Clients

**Reference:** https://modelcontextprotocol.io/docs/learn/client-concepts.md

MCP clients are protocol-level components instantiated by host applications to communicate with servers. Host manages user experience; clients handle server connections (one client per server).

**Core Client Features:**

**1. Elicitation**
- Servers request specific information from users during interactions
- Structured data gathering on demand (vs. requiring all info upfront)
- Flow: Server requests → Client presents UI → User provides info → Server continues
- Example: Booking confirmation with seat preference, room type, insurance options
- Schema-based validation with required/optional fields
- User can provide, decline, or cancel; never requests passwords/keys

**2. Roots**
- Define filesystem boundaries for server operations
- File URIs indicating accessible directories (always `file://` scheme)
- Coordination mechanism, NOT security enforcement (OS-level security required)
- Example: `file:///Users/agent/travel-planning`, `file:///Users/agent/travel-templates`
- Dynamic updates via `roots/list_changed` notification
- Design: Advisory ("SHOULD respect"), prevents accidents, not malicious behavior
- Automatic detection when users open folders, or manual configuration

**3. Sampling**
- Servers request LLM completions through client
- Enables agentic workflows without server integrating AI models directly
- Client controls permissions and security
- Flow: Server requests → User approves → Client calls LLM → User reviews response → Returns to server
- Human-in-the-loop at multiple checkpoints
- Request includes messages, model preferences (cost/speed/intelligence priorities), system prompt, token limits
- Example: Analyze 47 flight options with user preferences to recommend best choice
- Security: Rate limiting, content validation, sensitive data handling

---

#### 1.2.4 Versioning

Reference: https://modelcontextprotocol.io/specification/versioning.md

MCP uses date-based version identifiers (YYYY-MM-DD format) indicating when backwards incompatible changes were made. The protocol version remains unchanged for backwards compatible updates, enabling incremental improvements while maintaining interoperability.

**Version States:**
- Draft: In-progress, not ready for use
- Current: Active version receiving backwards compatible updates (currently 2025-11-25)
- Final: Completed past versions, no further changes

**Version Negotiation:**
- Occurs during initialization phase
- Clients and servers may support multiple versions simultaneously
- Must agree on single version for the session
- Provides error handling for failed negotiation, allowing graceful connection termination

---

### 1.3 Develop with MCP

#### 1.3.1 Connect to Local MCP Servers

Reference: https://modelcontextprotocol.io/docs/develop/connect-local-servers.md

MCP servers extend AI applications by providing secure, controlled access to local resources and tools. This guide uses Claude Desktop as an example client.

**Prerequisites:**
- Claude Desktop (macOS/Windows)
- Node.js (LTS version recommended)

**MCP Server Capabilities:**
- Expose tools that AI can use with user approval
- Provide specific functionality (e.g., filesystem access, database queries)
- Run locally on user's computer

**Filesystem Server Setup:**

1. Access Claude Desktop Settings → Developer tab → Edit Config
2. Configuration file locations:
   - macOS: `~/Library/Application Support/Claude/claude_desktop_config.json`
   - Windows: `%APPDATA%\Claude\claude_desktop_config.json`

3. Configuration structure:
```json
{
  "mcpServers": {
    "filesystem": {
      "command": "npx",
      "args": ["-y", "@modelcontextprotocol/server-filesystem", "/path/to/directory"]
    }
  }
}
```

4. Restart Claude Desktop to load configuration

**Configuration Parameters:**
- Server name: Friendly identifier displayed in client
- `command`: Executable to run (e.g., npx for Node packages)
- `args`: Command arguments including package name and allowed directories
- Directory paths: Specify which folders server can access

**Security:**
- All operations require explicit user approval
- Only grant access to trusted directories
- Server runs with user account permissions

**Troubleshooting:**
- Check logs: macOS `~/Library/Logs/Claude`, Windows `%APPDATA%\Claude\logs`
- Verify JSON syntax in config file
- Use absolute paths, not relative
- Test server manually via command line
- Windows: May need to set APPDATA environment variable in config
---

#### 1.3.2 Connect to Remote MCP Servers

Reference: https://modelcontextprotocol.io/docs/develop/connect-remote-servers.md

Remote MCP servers are hosted on the internet and provide access to cloud-based tools, services, and data sources. They function similarly to local servers but are accessible from any MCP client with internet connection.

**Key Advantages:**
- No local installation required
- Accessible from any device
- Ideal for web-based AI applications
- Support server-side processing and authentication
- Easier deployment and updates

**Custom Connectors:**
- Bridge between Claude and remote MCP servers
- Enable connection to third-party servers or custom-built servers
- Provide access to external tools and data sources

**Connection Process (Claude Web):**

1. Navigate to Settings → Connectors
2. Click "Add custom connector"
3. Enter remote MCP server URL (must include https://)
4. Complete authentication (OAuth, API keys, or credentials)
5. Access resources via paperclip icon in message input
6. Configure tool permissions in connector settings

**Security Best Practices:**
- Verify server authenticity before connecting
- Only connect to trusted sources
- Review authentication permissions carefully
- Be cautious with sensitive data access
- Regularly audit and remove unused connectors
- Enable/disable specific tools as needed

**Managing Connectors:**
- Support multiple simultaneous connections
- Organize by purpose or project
- Configure usage limits and security parameters
- Review tool permissions per connector
---

#### 1.3.3 Build MCP Server

Reference: https://modelcontextprotocol.io/docs/develop/build-server.md

MCP servers expose capabilities (tools, resources, prompts) that clients can use. This guide demonstrates building a weather server with two tools: `get_alerts` and `get_forecast`.

**Core MCP Capabilities:**
1. Resources: File-like data readable by clients
2. Tools: Functions callable by LLM with user approval
3. Prompts: Pre-written templates for specific tasks

**Critical Logging Rules for STDIO Servers:**
- Never write to stdout (corrupts JSON-RPC messages)
- Avoid: `print()` (Python), `console.log()` (JS), `println!()` (Rust), `fmt.Println()` (Go)
- Use stderr or file logging instead
- HTTP servers can use stdout safely

**Server Implementation Pattern:**

1. Initialize server instance with name and version
2. Define tool schemas with input parameters
3. Implement tool execution handlers
4. Set up transport (stdio for local, HTTP for remote)
5. Run server to listen for client connections

**Configuration for Claude Desktop:**

Location: `~/Library/Application Support/Claude/claude_desktop_config.json` (macOS) or `%APPDATA%\Claude\claude_desktop_config.json` (Windows)

```json
{
  "mcpServers": {
    "server-name": {
      "command": "executable",
      "args": ["arg1", "arg2"]
    }
  }
}
```

**Language-Specific Notes:**

- Python: Use FastMCP class with type hints and docstrings for auto-generation
- TypeScript: Use @modelcontextprotocol/sdk with Zod schemas
- Java: Use Spring AI with @Tool annotations and auto-configuration
- Kotlin: Use rmcp SDK with coroutines
- C#: Use ModelContextProtocol NuGet with .NET Hosting
- Rust: Use rmcp crate with procedural macros

**Testing Process:**
1. Configure server in Claude Desktop config
2. Restart Claude Desktop completely (full quit required)
3. Check for MCP indicator icon in UI
4. View available tools via tools menu
5. Test with natural language queries

**Troubleshooting:**
- Check logs: `~/Library/Logs/Claude/mcp*.log` (macOS)
- Verify JSON syntax in config file
- Use absolute paths, not relative
- Ensure server builds without errors
- Fully quit and restart Claude Desktop (not just close window)


---

#### 1.3.4 Build MCP Client

Reference: https://modelcontextprotocol.io/docs/develop/build-client.md

Build an LLM-powered chatbot client that connects to MCP servers and executes tools.

**System Requirements:**
- Python/Node.js/Java/Kotlin/C# runtime
- Anthropic API key for Claude
- MCP SDK for chosen language

**Core Components:**

1. **Client Initialization:**
   - Session management with AsyncExitStack (Python) or similar
   - API client configuration (Anthropic)
   - Transport setup (stdio for local servers)

2. **Server Connection:**
   - Supports Python (.py), Node.js (.js), Java (.jar), .NET (.csproj) servers
   - Validates server script type
   - Establishes stdio communication channels
   - Lists available tools after connection

3. **Query Processing:**
   - Maintains conversation context
   - Sends query to Claude with tool descriptions
   - Handles Claude's tool use decisions
   - Executes tool calls via MCP server
   - Returns tool results to Claude
   - Combines responses into coherent output

4. **Interactive Interface:**
   - Command-line chat loop
   - User input handling
   - Response display
   - Graceful exit on 'quit'

5. **Resource Management:**
   - Proper cleanup with context managers
   - Connection error handling
   - Graceful shutdown procedures

**Workflow:**
1. Client retrieves available tools from server
2. User query sent to Claude with tool descriptions
3. Claude decides which tools to use
4. Client executes tool calls through server
5. Results sent back to Claude
6. Claude provides natural language response
7. Response displayed to user

**Best Practices:**
- Wrap tool calls in try-catch blocks
- Use type systems for error detection
- Store API keys in .env or user secrets
- Validate server responses
- Handle connection timeouts gracefully
- Use absolute paths for server scripts

**Common Issues:**
- First response may take 30 seconds (server initialization)
- Check server path is correct (absolute preferred)
- Ensure required runtime is installed
- Verify API keys are set correctly


---

#### 1.3.5 SDKs

Reference: https://modelcontextprotocol.io/docs/sdk.md

Official SDKs for building MCP servers and clients across multiple languages.

**Available SDKs:**
- TypeScript: https://github.com/modelcontextprotocol/typescript-sdk
- Python: https://github.com/modelcontextprotocol/python-sdk
- Go: https://github.com/modelcontextprotocol/go-sdk
- Kotlin: https://github.com/modelcontextprotocol/kotlin-sdk
- Swift: https://github.com/modelcontextprotocol/swift-sdk
- Java: https://github.com/modelcontextprotocol/java-sdk
- C#: https://github.com/modelcontextprotocol/csharp-sdk
- Ruby: https://github.com/modelcontextprotocol/ruby-sdk
- Rust: https://github.com/modelcontextprotocol/rust-sdk
- PHP: https://github.com/modelcontextprotocol/php-sdk

**Common Features:**
- Create MCP servers exposing tools, resources, and prompts
- Build MCP clients connecting to any server
- Local and remote transport protocol support
- Protocol compliance with type safety
- Language-specific idioms and best practices


---

#### 1.3.6 MCP Authentication

Reference: https://modelcontextprotocol.io/docs/tutorials/security/authorization.md

Authorization in MCP secures access to sensitive resources using OAuth 2.1 standards.

**When to Use Authorization:**
- Server accesses user-specific data
- Need for action auditing
- APIs requiring user consent
- Enterprise environments with strict access controls
- Rate limiting or usage tracking per user

**Note:** For STDIO transport servers, environment-based credentials or embedded third-party libraries are simpler alternatives to OAuth flows.

**Authorization Flow:**

1. **Initial Handshake:** Server responds with 401 and Protected Resource Metadata (PRM) document URL in `WWW-Authenticate` header
2. **PRM Discovery:** Client fetches metadata containing authorization server URLs and supported scopes
3. **Auth Server Discovery:** Client retrieves OIDC/OAuth metadata (endpoints, capabilities)
4. **Client Registration:** Pre-registration or Dynamic Client Registration (DCR) with authorization server
5. **User Authorization:** Browser-based login and consent, authorization code exchange for tokens
6. **Authenticated Requests:** Access token in `Authorization: Bearer` header

**Token Validation:**
- Token introspection via authorization server
- Verify token is active and has required scopes
- Validate audience (aud) matches server URL
- Check expiration and issuer

**Implementation Components:**
- Protected Resource Metadata endpoint
- OAuth metadata configuration
- Token verification (introspection or JWT validation)
- Bearer authentication middleware
- Scope validation per tool/resource

**Security Best Practices:**
- Use established libraries for token validation
- Short-lived access tokens
- Always validate tokens and audience
- Secure, encrypted token storage
- Enforce HTTPS in production (except localhost dev)
- Least-privilege scopes per tool
- Never log credentials or tokens
- Separate app vs resource server credentials
- Proper 401 challenges with WWW-Authenticate
- Control DCR access (trusted hosts, vetting)
- Pin to single issuer/tenant
- Validate audience matches configured server
- Generic error messages to clients, detailed internal logs
- Treat session IDs as untrusted input

**Related Standards:**
- OAuth 2.1 (draft-ietf-oauth-v2-1-13)
- RFC 8414: Authorization Server Metadata
- RFC 7591: Dynamic Client Registration
- RFC 9728: Protected Resource Metadata
- RFC 8707: Resource Indicators


---

## 2. Specification

### 2.1 Introduction

*Reference: https://modelcontextprotocol.io/specification/2025-11-25/index.md*

MCP is an open protocol enabling seamless integration between LLM applications and external data sources/tools. The specification defines authoritative protocol requirements based on the TypeScript schema.

**Protocol Overview:**
- Uses JSON-RPC 2.0 messages for communication
- Three components: Hosts (LLM apps initiating connections), Clients (connectors within host), Servers (services providing context/capabilities)
- Inspired by Language Server Protocol for standardizing AI integrations

**Base Protocol:**
- JSON-RPC message format
- Stateful connections
- Server and client capability negotiation

**Server Features:**
- Resources: Context and data for users or AI models
- Prompts: Templated messages and workflows
- Tools: Functions for AI model execution

**Client Features:**
- Sampling: Server-initiated agentic behaviors and recursive LLM interactions
- Roots: Server-initiated inquiries into URI/filesystem boundaries
- Elicitation: Server-initiated requests for additional user information

**Additional Utilities:**
- Configuration, progress tracking, cancellation, error reporting, logging

**Security Principles:**

1. **User Consent and Control:** Explicit consent required for data access/operations; clear UIs for reviewing/authorizing activities
2. **Data Privacy:** Explicit consent before exposing user data; no transmission without consent; appropriate access controls
3. **Tool Safety:** Tools represent arbitrary code execution; explicit consent before invocation; descriptions from untrusted servers should be treated cautiously
4. **LLM Sampling Controls:** Explicit approval for sampling requests; user control over prompt content and result visibility; protocol limits server visibility into prompts

**Implementation Guidelines:**
- Build robust consent/authorization flows
- Provide clear security documentation
- Implement access controls and data protections
- Follow security best practices
- Consider privacy implications in feature design

**RFC 2119 Keywords:** MUST, MUST NOT, REQUIRED, SHALL, SHALL NOT, SHOULD, SHOULD NOT, RECOMMENDED, NOT RECOMMENDED, MAY, OPTIONAL are used per BCP 14 specification.

---

### 2.2 Architecture

*Reference: https://modelcontextprotocol.io/specification/2025-11-25/architecture/index.md*

MCP follows a client-host-server architecture where each host runs multiple client instances. Built on JSON-RPC, it provides a stateful session protocol for context exchange and sampling coordination.

**Core Components:**

**Host:**
- Container and coordinator for the system
- Creates/manages multiple client instances
- Controls client connection permissions and lifecycle
- Enforces security policies and consent requirements
- Handles user authorization decisions
- Coordinates AI/LLM integration and sampling
- Manages context aggregation across clients

**Clients:**
- Created by host, maintains isolated server connection
- One stateful session per server (1:1 relationship)
- Handles protocol negotiation and capability exchange
- Routes protocol messages bidirectionally
- Manages subscriptions and notifications
- Maintains security boundaries between servers

**Servers:**
- Expose resources, tools, prompts via MCP primitives
- Operate independently with focused responsibilities
- Request sampling through client interfaces
- Must respect security constraints
- Can be local processes or remote services

**Design Principles:**

1. **Easy to Build:** Hosts handle complex orchestration; servers focus on specific capabilities; simple interfaces minimize overhead
2. **Highly Composable:** Each server provides focused functionality; multiple servers combine seamlessly; shared protocol enables interoperability
3. **Isolation:** Servers receive only necessary context; full conversation stays with host; each connection maintains isolation; host enforces security boundaries
4. **Progressive Enhancement:** Core protocol provides minimal functionality; additional capabilities negotiated as needed; independent evolution; backwards compatibility maintained

**Capability Negotiation:**
- Clients and servers explicitly declare supported features during initialization
- Servers declare: resource subscriptions, tool support, prompt templates
- Clients declare: sampling support, notification handling
- Both parties must respect declared capabilities throughout session
- Additional capabilities negotiated through protocol extensions

**Session Flow:**
1. Host initializes client
2. Client initializes session with server, exchanges capabilities
3. Active session with negotiated features
4. Client requests (user/model-initiated): tools, resources
5. Server requests: sampling (forwarded to AI via host)
6. Notifications: resource updates, status changes
7. Host terminates, client ends session

**Capability Examples:**
- Server features must be advertised in server capabilities
- Resource subscription notifications require declared subscription support
- Tool invocation requires declared tool capabilities
- Sampling requires client to declare support

This ensures clear understanding of supported functionality while maintaining protocol extensibility.


### 2.3 Base Protocol

#### 2.3.1 Overview

**Reference:** https://modelcontextprotocol.io/specification/2025-11-25/basic/index.md

**Protocol Components:**
- Base Protocol: Core JSON-RPC message types (required)
- Lifecycle Management: Connection initialization, capability negotiation, session control (required)
- Authorization: Authentication framework for HTTP transports (optional)
- Server Features: Resources, prompts, tools (optional)
- Client Features: Sampling, root directories (optional)
- Utilities: Logging, completion, cancellation, ping, progress (optional)

**Message Types (JSON-RPC 2.0):**

*Requests:*
- Must include string/integer ID (not null, unique per session)
- Contains method name and optional params object
- Initiates operations bidirectionally

*Result Responses:*
- Must include same ID as request
- Contains result object with operation output
- Sent on successful completion

*Error Responses:*
- Must include error object with integer code and message
- May include optional data field
- ID may be omitted if request was malformed

*Notifications:*
- Must not include ID
- One-way messages requiring no response
- Contains method and optional params

**Authorization:**
- HTTP transports should use MCP authorization framework
- STDIO transports should retrieve credentials from environment
- Custom auth strategies may be negotiated

**JSON Schema Usage:**
- Default dialect: JSON Schema 2020-12 when $schema field absent
- Schemas may specify explicit dialect via $schema field
- Implementations must support 2020-12, should document other supported dialects
- Must validate according to declared/default dialect
- Must handle unsupported dialects gracefully with error

**Reserved Fields:**

*_meta:*
- Reserved for protocol/implementation metadata
- Key format: optional prefix (reverse DNS) + name
- Prefixes with second label "modelcontextprotocol" or "mcp" reserved for MCP
- Names must be alphanumeric with optional hyphens, underscores, dots

*icons:*
- Array of Icon objects with src (URI), optional mimeType, optional sizes
- Supported for Implementation, Tool, Prompt, Resource
- Required MIME types: image/png, image/jpeg
- Recommended: image/svg+xml, image/webp
- Security: Use HTTPS/data URIs only, no credentials, same-origin verification, validate MIME types, sanitize SVG, limit sizes


#### 2.3.2 Lifecycle

**Reference:** https://modelcontextprotocol.io/specification/2025-11-25/basic/lifecycle.md

MCP connections follow three phases: initialization (capability negotiation), operation (normal communication), and shutdown (graceful termination). During initialization, the client sends an `initialize` request with protocol version and capabilities, the server responds with its capabilities, and the client sends an `initialized` notification. Version negotiation uses the latest supported version, with the server responding with its version if different. Capabilities include client features (roots, sampling, elicitation, tasks) and server features (prompts, resources, tools, logging, completions, tasks). For stdio transport, shutdown involves closing stdin and sending SIGTERM/SIGKILL if needed. For HTTP, shutdown closes the connection. Implementations should establish request timeouts and issue cancellation notifications when timeouts occur.

#### 2.3.3 Transports

**Reference:** https://modelcontextprotocol.io/specification/2025-11-25/basic/transports.md

MCP uses JSON-RPC with UTF-8 encoding over two standard transports: stdio and Streamable HTTP. In stdio, the client launches the server as a subprocess, with messages delimited by newlines on stdin/stdout. Streamable HTTP uses POST for client-to-server messages and optional SSE streams for server-to-client messages. Servers must validate Origin headers to prevent DNS rebinding attacks and bind to localhost when running locally. The transport supports session management via MCP-Session-Id headers, resumable streams with event IDs, and protocol version headers. Clients must include Accept headers for both application/json and text/event-stream. Custom transports are allowed if they preserve JSON-RPC format and lifecycle requirements.

#### 2.3.4 Authorization

**Reference:** https://modelcontextprotocol.io/specification/2025-11-25/basic/authorization.md

MCP authorization is optional and based on OAuth 2.1 for HTTP transports. MCP servers act as resource servers, clients as OAuth clients, with authorization servers issuing tokens. Servers must implement OAuth 2.0 Protected Resource Metadata (RFC9728) to advertise authorization servers. Discovery uses WWW-Authenticate headers or well-known URIs. Three client registration approaches are supported: Client ID Metadata Documents (recommended for no prior relationship), pre-registration, and Dynamic Client Registration. Clients must use PKCE with S256, include resource parameters (RFC8707) to bind tokens to specific servers, and send tokens via Authorization Bearer headers. Scope selection follows a least-privilege model, starting with minimal scopes and using step-up authorization for additional permissions via insufficient_scope errors. Security requirements include token audience validation, HTTPS for all endpoints, localhost or HTTPS redirect URIs, and protection against confused deputy, token passthrough, and session hijacking attacks.

#### 2.3.5 Security Best Practices

**Reference:** https://modelcontextprotocol.io/specification/2025-11-25/basic/security_best_practices.md

Key security risks and mitigations: Confused deputy attacks occur when MCP proxy servers use static client IDs with third-party authorization servers and allow dynamic client registration. Mitigation requires per-client consent before forwarding to third-party authorization, secure consent cookies with __Host- prefix, exact redirect URI validation, and OAuth state parameter validation only after consent approval. Token passthrough is forbidden as it bypasses security controls, breaks audit trails, and creates trust boundary issues. Session hijacking risks include prompt injection via shared queues and impersonation via guessed session IDs. Mitigation requires verifying all inbound requests, using secure non-deterministic session IDs, binding sessions to user-specific information, and not using sessions for authentication. Local MCP server compromise risks include arbitrary code execution and data exfiltration. Mitigation requires pre-configuration consent dialogs showing exact commands, warnings for dangerous patterns, and sandboxed execution with minimal privileges. Scope minimization prevents broad token compromise by starting with minimal scopes and using incremental elevation via WWW-Authenticate challenges.

#### 2.3.6 Utilities: Cancellation

**Reference:** https://modelcontextprotocol.io/specification/2025-11-25/basic/utilities/cancellation.md

MCP supports optional cancellation of in-progress requests via notifications/cancelled notifications containing the request ID and optional reason. Cancellation must only reference previously-issued, in-progress requests. The initialize request cannot be cancelled by clients. For task-augmented requests, use tasks/cancel instead. Receivers should stop processing, free resources, and not send responses for cancelled requests. Receivers may ignore cancellations for unknown, completed, or non-cancellable requests. Both parties must handle race conditions gracefully where cancellations arrive after processing completes. Invalid cancellations should be ignored to maintain the fire-and-forget nature of notifications.

#### 2.3.7 Utilities: Ping

**Reference:** https://modelcontextprotocol.io/specification/2025-11-25/basic/utilities/ping.md

MCP includes an optional ping mechanism for verifying connection health. Either party can send a ping request with no parameters, and the receiver must respond promptly with an empty result. If no response is received within a timeout, the sender may consider the connection stale, terminate it, or attempt reconnection. Implementations should periodically issue pings with configurable frequency, use appropriate timeouts for the network environment, and avoid excessive pinging. Timeouts should be treated as connection failures, and multiple failed pings may trigger connection reset.

#### 2.3.8 Utilities: Progress

**Reference:** https://modelcontextprotocol.io/specification/2025-11-25/basic/utilities/progress.md

MCP supports optional progress tracking for long-running operations. To receive progress updates, the requestor includes a progressToken (string or integer, unique across active requests) in the request _meta field. The receiver may send notifications/progress notifications containing the token, current progress value, optional total value, and optional human-readable message. Progress values must increase with each notification and may be floating point. For task-augmented requests, the progressToken continues to be used throughout the task lifetime until terminal status. Receivers may choose not to send progress notifications or send them at any frequency. Progress notifications must stop after completion.

#### 2.3.9 Utilities: Tasks

**Reference:** https://modelcontextprotocol.io/specification/2025-11-25/basic/utilities/tasks.md

Tasks are experimental durable state machines for expensive computations and batch processing, introduced in protocol version 2025-11-25. Tasks are requestor-driven: requestors augment requests with task metadata and poll for results, while receivers control which requests support tasks and manage task lifecycles. Capabilities are declared during initialization for specific request types (e.g., tasks.requests.tools.call for servers, tasks.requests.sampling.createMessage for clients). Tools can require, allow, or forbid task augmentation via execution.taskSupport. Task-augmented requests return CreateTaskResult immediately with taskId and status, not the actual result. Requestors poll via tasks/get and retrieve results via tasks/result when status is terminal (completed, failed, cancelled). Task status lifecycle: working → input_required/completed/failed/cancelled, with input_required allowing transition back to working. Tasks include createdAt, lastUpdatedAt, ttl (lifetime from creation), and pollInterval. Receivers may send optional notifications/tasks/status on status changes. Task IDs must be unique, generated by receiver. Related messages include io.modelcontextprotocol/related-task metadata. Security requires binding tasks to authorization context when available, using cryptographically secure task IDs, and implementing rate limiting.


#### 2.4.1 Roots

Reference: https://modelcontextprotocol.io/specification/2025-11-25/client/roots.md

Roots define filesystem boundaries where servers can operate. Clients expose directories/files to servers through workspace configuration interfaces.

**Capabilities Declaration:**
```json
{
  "capabilities": {
    "roots": {
      "listChanged": true
    }
  }
}
```

**Protocol Messages:**
- `roots/list` request: Servers retrieve available roots
- `notifications/roots/list_changed`: Clients notify when roots change

**Root Structure:**
- `uri`: File URI (must be `file://`)
- `name`: Optional display name

**Security Requirements:**
- Clients: Validate URIs, implement access controls, prompt for consent
- Servers: Respect root boundaries, handle unavailable roots

#### 2.4.2 Sampling

Reference: https://modelcontextprotocol.io/specification/2025-11-25/client/sampling.md

Sampling enables servers to request LLM completions from clients without server API keys. Supports text, audio, and image-based interactions with optional tool use.

**Capabilities Declaration:**
```json
{
  "capabilities": {
    "sampling": {
      "tools": {}  // Optional: for tool use support
    }
  }
}
```

**Protocol Messages:**
- `sampling/createMessage`: Request LLM generation with messages, model preferences, system prompt, maxTokens
- Response includes: role, content, model, stopReason

**Tool Use Features:**
- Servers provide `tools` array and optional `toolChoice` in requests
- Tool choice modes: `auto` (default), `required`, `none`
- Supports parallel tool use (multiple tools in one response)
- Multi-turn loop: LLM requests tools → server executes → sends results → LLM responds
- `stopReason: "toolUse"` indicates tool calls needed

**Message Content Rules:**
- Tool result messages MUST contain ONLY tool results (no mixing with text/image/audio)
- Every assistant message with tool use MUST be followed by user message with matching tool results
- Tool results use `toolUseId` to match tool use `id`

**Model Preferences:**
- Capability priorities (0-1): `costPriority`, `speedPriority`, `intelligencePriority`
- Model hints: Ordered list of preferred model names/families (advisory)
- Clients map hints to available models and make final selection

**Cross-API Compatibility:**
- Two roles: "user" and "assistant"
- Tool use in assistant role, tool results in user role
- Compatible with Claude, OpenAI, Gemini APIs

**Security:**
- Human-in-the-loop review recommended
- User approval for requests and responses
- Rate limiting and iteration limits for tool loops

#### 2.4.3 Elicitation

Reference: https://modelcontextprotocol.io/specification/2025-11-25/client/elicitation.md

Elicitation enables servers to request additional information from users during interactions. Supports two modes:

**Form Mode:** In-band structured data collection with JSON schema validation
**URL Mode:** Out-of-band interaction via external URLs for sensitive data

**Capabilities Declaration:**
```json
{
  "capabilities": {
    "elicitation": {
      "form": {},
      "url": {}
    }
  }
}
```

**Form Mode Features:**
- Restricted JSON Schema subset (flat objects with primitives)
- Supported types: string, number, integer, boolean, enum (single/multi-select)
- Schema properties: title, description, default, validation constraints
- Request: `elicitation/create` with `mode: "form"` and `requestedSchema`

**URL Mode Features:**
- For sensitive operations (auth flows, payments, credentials)
- Request includes: `mode: "url"`, `url`, `elicitationId`, `message`
- Optional completion notification: `notifications/elicitation/complete`
- `URLElicitationRequiredError` (code -32042) indicates required elicitation

**Response Actions:**
- `accept`: User approved and submitted (with content for form mode)
- `decline`: User explicitly declined
- `cancel`: User dismissed without choice

**Security Requirements:**
- Servers: MUST NOT request sensitive info via form mode, MUST use URL mode for credentials
- Servers: MUST bind elicitation to user identity, verify user in URL flows
- Clients: MUST NOT auto-open URLs, MUST show full URL and get consent, MUST NOT pre-fetch
- Clients: MUST display requesting server, provide decline/cancel options

**URL Mode Use Cases:**
- Collecting sensitive credentials without exposing to MCP client
- OAuth flows where MCP server acts as OAuth client to third-party services
- Payment processing and other secure operations

**Implementation Notes:**
- Servers must maintain user state securely
- State must be bound to user identity (not session IDs alone)
- URL mode prevents credentials from transiting through MCP client/LLM context


#### 2.5.1 Server Features Overview
*Reference: https://modelcontextprotocol.io/specification/2025-11-25/server/index.md*

MCP servers provide three fundamental primitives for adding context to language models:

**Control Hierarchy:**
- **Prompts** (User-controlled): Pre-defined templates invoked by user choice (e.g., slash commands, menu options)
- **Resources** (Application-controlled): Contextual data managed by the client (e.g., file contents, git history)
- **Tools** (Model-controlled): Functions exposed to the LLM to take actions (e.g., API requests, file writing)

#### 2.5.2 Prompts
*Reference: https://modelcontextprotocol.io/specification/2025-11-25/server/prompts.md*

Prompts provide structured messages and instructions for interacting with language models. They are user-controlled and typically exposed through UI commands.

**Capabilities Declaration:**
```json
{
  "capabilities": {
    "prompts": {
      "listChanged": true
    }
  }
}
```

**Protocol Messages:**
- `prompts/list`: Retrieve available prompts (supports pagination)
- `prompts/get`: Retrieve specific prompt with arguments
- `notifications/prompts/list_changed`: Notification when prompt list changes

**Prompt Structure:**
- `name`: Unique identifier
- `title`: Optional display name
- `description`: Optional description
- `arguments`: Optional list for customization

**Message Content Types:**
- Text content: Plain text messages
- Image content: Base64-encoded images with MIME type
- Audio content: Base64-encoded audio with MIME type
- Embedded resources: Server-side resources with URI, MIME type, and content

All content types support optional annotations (audience, priority, lastModified).

**Error Handling:**
- Invalid prompt name: `-32602`
- Missing required arguments: `-32602`
- Internal errors: `-32603`

#### 2.5.3 Resources
*Reference: https://modelcontextprotocol.io/specification/2025-11-25/server/resources.md*

Resources allow servers to share data that provides context to language models. Each resource is uniquely identified by a URI.

**Capabilities Declaration:**
```json
{
  "capabilities": {
    "resources": {
      "subscribe": true,
      "listChanged": true
    }
  }
}
```

Both features are optional and can be supported independently.

**Protocol Messages:**
- `resources/list`: Discover available resources (supports pagination)
- `resources/read`: Retrieve resource contents
- `resources/templates/list`: List parameterized resources using URI templates
- `resources/subscribe`: Subscribe to resource changes
- `notifications/resources/list_changed`: Notification when resource list changes
- `notifications/resources/updated`: Notification when subscribed resource updates

**Resource Structure:**
- `uri`: Unique identifier
- `name`: Resource name
- `title`: Optional display name
- `description`: Optional description
- `mimeType`: Optional MIME type
- `size`: Optional size in bytes

**Content Types:**
- Text content: Plain text with MIME type
- Binary content: Base64-encoded blob with MIME type

**Annotations:**
- `audience`: Array of intended audiences ("user", "assistant")
- `priority`: Number 0.0-1.0 indicating importance
- `lastModified`: ISO 8601 timestamp

**Common URI Schemes:**
- `https://`: Web-accessible resources (client can fetch directly)
- `file://`: Filesystem-like resources (may use XDG MIME types for directories)
- `git://`: Git version control integration
- Custom schemes: Must conform to RFC3986

**Error Handling:**
- Resource not found: `-32002`
- Internal errors: `-32603`

#### 2.5.4 Tools
*Reference: https://modelcontextprotocol.io/specification/2025-11-25/server/tools.md*

Tools enable language models to interact with external systems. They are model-controlled but should always have human oversight.

**Capabilities Declaration:**
```json
{
  "capabilities": {
    "tools": {
      "listChanged": true
    }
  }
}
```

**Protocol Messages:**
- `tools/list`: Discover available tools (supports pagination)
- `tools/call`: Invoke a tool with arguments
- `notifications/tools/list_changed`: Notification when tool list changes

**Tool Structure:**
- `name`: Unique identifier (1-128 chars, case-sensitive, alphanumeric + underscore/hyphen/dot)
- `title`: Optional display name
- `description`: Human-readable functionality description
- `inputSchema`: JSON Schema for parameters (defaults to 2020-12, must be valid object)
- `outputSchema`: Optional JSON Schema for output validation
- `annotations`: Optional behavior properties

**Tool Result Content Types:**
- Text content: Plain text results
- Image content: Base64-encoded images
- Audio content: Base64-encoded audio
- Resource links: URIs to resources (may not appear in resources/list)
- Embedded resources: Full resource content with URI scheme
- Structured content: JSON object in `structuredContent` field

All content types support annotations (audience, priority, lastModified).

**Error Handling:**
Two mechanisms:
1. **Protocol Errors**: JSON-RPC errors for unknown tools, malformed requests, server errors
2. **Tool Execution Errors**: Reported with `isError: true` for API failures, validation errors, business logic errors

Tool execution errors contain actionable feedback for LLM self-correction.

**Security Considerations:**
- Servers must validate inputs, implement access controls, rate limiting, and sanitize outputs
- Clients should prompt for user confirmation, show tool inputs, validate results, implement timeouts, and log usage

#### 2.5.5 Completion Utility
*Reference: https://modelcontextprotocol.io/specification/2025-11-25/server/utilities/completion.md*

Note: The file appears to be a duplicate of the tools documentation. Skipping detailed summary.

#### 2.5.6 Logging Utility
*Reference: https://modelcontextprotocol.io/specification/2025-11-25/server/utilities/logging.md*

Standardized logging allows servers to send structured log messages to clients with configurable verbosity.

**Capabilities Declaration:**
```json
{
  "capabilities": {
    "logging": {}
  }
}
```

**Log Levels (RFC 5424):**
- debug: Detailed debugging information
- info: General informational messages
- notice: Normal but significant events
- warning: Warning conditions
- error: Error conditions
- critical: Critical conditions
- alert: Action must be taken immediately
- emergency: System is unusable

**Protocol Messages:**
- `logging/setLevel`: Configure minimum log level
- `notifications/message`: Log message notifications with level, optional logger name, and JSON data

**Implementation Guidelines:**
- Servers should rate limit messages, include context, use consistent logger names, remove sensitive info
- Clients may present logs in UI, implement filtering/search, display severity visually, persist messages

**Security:**
- Log messages must not contain credentials, PII, or internal system details
- Implementations should rate limit, validate data, control access, monitor for sensitive content

**Error Handling:**
- Invalid log level: `-32602`
- Configuration errors: `-32603`

#### 2.5.7 Pagination Utility
*Reference: https://modelcontextprotocol.io/specification/2025-11-25/server/utilities/pagination.md*

Pagination supports handling large result sets by yielding results in chunks using opaque cursor-based approach.

**Pagination Model:**
- Cursor: Opaque string token representing position in result set
- Page size: Determined by server (clients must not assume fixed size)

**Response Format:**
```json
{
  "result": {
    "resources": [...],
    "nextCursor": "eyJwYWdlIjogM30="
  }
}
```

**Request Format:**
```json
{
  "method": "resources/list",
  "params": {
    "cursor": "eyJwYWdlIjogMn0="
  }
}
```

**Supported Operations:**
- `resources/list`
- `resources/templates/list`
- `prompts/list`
- `tools/list`

**Implementation Guidelines:**
- Servers should provide stable cursors and handle invalid cursors gracefully
- Clients should treat missing `nextCursor` as end of results
- Clients must treat cursors as opaque tokens (no parsing, modification, or persistence across sessions)

**Error Handling:**
- Invalid cursors: `-32602` (Invalid params)


#### 2.5.8 Schema Reference
*Reference: https://modelcontextprotocol.io/specification/2025-11-25/schema.md*

Comprehensive TypeScript-style schema definitions for all MCP protocol types and interfaces.

**JSON-RPC Base Types:**
- `JSONRPCRequest`: Request with id, method, optional params
- `JSONRPCNotification`: Notification without id (no response expected)
- `JSONRPCResultResponse`: Successful response with result
- `JSONRPCErrorResponse`: Error response with error object
- `JSONRPCMessage`: Union of all JSON-RPC message types

**Common Types:**
- `RequestId`: string | number for unique request identification
- `ProgressToken`: string | number for progress tracking
- `Cursor`: Opaque string for pagination
- `Role`: "user" | "assistant" for conversation participants
- `LoggingLevel`: "debug" | "info" | "notice" | "warning" | "error" | "critical" | "alert" | "emergency"
- `Annotations`: Optional metadata with audience (Role[]), priority (0.0-1.0), lastModified (ISO 8601)
- `Icon`: Display icon with src (URI), optional mimeType, sizes, theme ("light" | "dark")
- `Result`: Base result interface with optional _meta field
- `EmptyResult`: Success response with no data
- `Error`: Error object with code (number), message (string), optional data

**Content Types:**
- `TextContent`: Plain text with type "text"
- `ImageContent`: Base64 image data with mimeType, optional annotations
- `AudioContent`: Base64 audio data with mimeType, optional annotations
- `ResourceLink`: Reference to resource with URI, name, description, mimeType
- `EmbeddedResource`: Full resource content (TextResourceContents | BlobResourceContents)
- `ContentBlock`: Union of all content types

**Resource Contents:**
- `TextResourceContents`: URI, optional mimeType, text content
- `BlobResourceContents`: URI, optional mimeType, base64 blob data

**Initialization:**
- `InitializeRequest`: Client's initial connection request with protocolVersion, clientInfo, capabilities
- `InitializeResult`: Server response with protocolVersion, serverInfo, capabilities, optional instructions
- `ClientCapabilities`: roots, sampling, elicitation, tasks, experimental
- `ServerCapabilities`: prompts, resources, tools, logging, completions, tasks, experimental
- `Implementation`: name, version, optional title, description, icons, websiteUrl

**Prompts:**
- `Prompt`: name, optional title, description, arguments, icons
- `PromptArgument`: name, description, required flag
- `GetPromptRequest`: Retrieve prompt with name and arguments
- `GetPromptResult`: description, messages array
- `PromptMessage`: role, content (ContentBlock)
- `ListPromptsRequest`: List available prompts with optional cursor
- `ListPromptsResult`: prompts array, optional nextCursor

**Resources:**
- `Resource`: uri, name, optional title, description, mimeType, size, annotations, icons
- `ResourceTemplate`: uriTemplate, name, optional title, description, mimeType, annotations, icons
- `ReadResourceRequest`: Read resource by URI
- `ReadResourceResult`: contents array (TextResourceContents | BlobResourceContents)
- `ListResourcesRequest`: List with optional cursor
- `ListResourcesResult`: resources array, optional nextCursor
- `ListResourceTemplatesRequest`: List templates
- `ListResourceTemplatesResult`: resourceTemplates array
- `SubscribeRequest`: Subscribe to resource updates by URI
- `UnsubscribeRequest`: Unsubscribe from resource by URI

**Tools:**
- `Tool`: name, optional title, description, inputSchema (JSON Schema), optional outputSchema, annotations, icons
- `CallToolRequest`: Invoke tool with name and arguments
- `CallToolResult`: content array, optional isError, optional structuredContent
- `ListToolsRequest`: List with optional cursor
- `ListToolsResult`: tools array, optional nextCursor

**Logging:**
- `SetLevelRequest`: Configure minimum log level
- `LoggingMessageNotification`: Server to client log with level, optional logger, data

**Pagination:**
- All list operations support optional cursor parameter
- Responses include optional nextCursor for continuation

**Progress & Cancellation:**
- `ProgressNotification`: progress, total, optional progressToken
- `CancelledNotification`: requestId, optional reason

**Tasks:**
- `Task`: id, name, status, optional description, progress, result
- `TaskStatusNotification`: Task status updates
- `ListTasksRequest`: List active tasks
- `CancelTaskRequest`: Cancel task by id

**Sampling (Client Feature):**
- `CreateMessageRequest`: messages, modelPreferences, systemPrompt, includeContext, temperature, maxTokens, stopSequences, metadata
- `CreateMessageResult`: role, content, model, stopReason

**Elicitation (Client Feature):**
- `CreateElicitationRequest`: Form or URL-based user input collection
- `CreateElicitationResult`: User-provided data

**Roots (Client Feature):**
- `Root`: uri, optional name, title
- `ListRootsRequest`: List client roots
- `ListRootsResult`: roots array

**Completion (Server Feature):**
- `CompleteRequest`: ref (prompt/resource/tool argument), argument details
- `CompleteResult`: completion values array with values and optional total/hasMore

**Notifications:**
- `notifications/initialized`: Client signals initialization complete
- `notifications/prompts/list_changed`: Prompt list changed
- `notifications/resources/list_changed`: Resource list changed
- `notifications/resources/updated`: Specific resource updated (URI)
- `notifications/tools/list_changed`: Tool list changed
- `notifications/roots/list_changed`: Roots list changed
- `notifications/progress`: Progress update
- `notifications/message`: Log message
- `notifications/cancelled`: Request cancellation
- `notifications/tasks/status`: Task status update

**Schema Validation:**
- All schemas support JSON Schema 2020-12 by default
- Can specify alternate versions via $schema field
- Tool inputSchema must be valid JSON Schema object (not null)
- For parameterless tools: `{"type": "object", "additionalProperties": false}`

**Enum Schemas:**
- `UntitledSingleSelectEnumSchema`: Simple enum array
- `TitledSingleSelectEnumSchema`: oneOf with const/title pairs
- `UntitledMultiSelectEnumSchema`: Array items with enum
- `TitledMultiSelectEnumSchema`: Array items with anyOf const/title pairs

**String Schema Extensions:**
- format: "uri" | "email" | "date" | "date-time"
- minLength, maxLength constraints
- default, title, description fields

All types include optional `_meta` field for extensibility and protocol-specific metadata like progressToken.
