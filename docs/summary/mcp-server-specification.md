# MCP Server Specification

## Project Overview

A Java-based MCP (Model Context Protocol) server with dynamic capabilities, built using Gradle multi-project architecture. The server will support prompts, resources, and tools with a phased implementation approach, culminating in an MCP multiplexer for managing multiple server instances.

## Architecture

### Technology Stack
- **Language:** Java
- **Build System:** Gradle (multi-project build)
- **MCP SDK:** Java MCP SDK
- **Storage:** AWS DynamoDB (metadata) + S3 (content)
- **Template Engine:** Simple placeholder replacement (`{{variableName}}`)

### Project Structure
```
root/
├── core/                    # MCP-aligned interfaces and APIs
├── prompts/                 # Prompt implementation (DynamoDB + S3)
├── resources/               # Resource providers (file://, s3://)
├── calculator-tool/         # Example domain-specific tool module
├── server/                  # Main server + REST endpoints
└── settings.gradle.kts     # Multi-project configuration
```

## Phase 1: Prompts Implementation

### Architecture
- **Metadata Storage:** DynamoDB
  - Fields: name, title (optional), description (optional), arguments array
  - Follows MCP specification exactly
- **Content Storage:** S3
  - Template files with placeholder variables
  - Referenced via S3 key in DynamoDB metadata
- **Template Processing:** Simple `{{variableName}}` replacement during `prompts/get` API calls

### Capability Negotiation
- Only advertise `prompts` capability in Phase 1
- Add capabilities incrementally as phases complete

### Prompt Types
- Support any type of prompt for maximum flexibility
- No categorization required for MVP (can be added later)

### Future Enhancement: Icons Support
- Add `Icon` class with `src`, `mimeType`, `sizes` fields
- Update `Prompt` class to include `icons` field for UI display
- Support PNG, JPEG (required) and SVG, WebP (recommended) formats

## Phase 2: Resources Implementation

### Resource Providers
- **File Provider:** `file://` scheme for local filesystem access
- **S3 Provider:** `s3://` scheme for AWS S3 objects
- **Provider Selection:** URL scheme-based routing
- **Module:** Separate `resources/` gradle sub-project

### MCP Integration
- Implement `resources/list`, `resources/read` endpoints
- Support resource templates if needed
- Follow MCP resource specification

## Phase 3: Dynamic Tools Implementation

### Tool Loading Architecture
- **Interface-based:** Each JAR implements a common tool interface
- **Discovery:** ServiceLoader + URLClassLoader pattern
- **Registration:** REST endpoints for JAR registration/deregistration
- **Conflict Handling:** Error on registration if tool names conflict

### Tool Interface Design
- Interface exposes: name, description, input schema, execution method
- **Error Handling:** Return MCP-aligned results with `isError` flag
  - Tool execution errors: `isError: true` (allows LLM self-correction)
  - Protocol errors: MCP error responses (tool not found, server issues)

### REST API Endpoints
- `POST /tools/register` - Register JAR with tool implementations
- `DELETE /tools/deregister` - Remove registered tools
- Notifications sent to MCP clients on tool list changes

### Tool Modules
- Domain-specific gradle sub-projects (e.g., `calculator-tool/`)
- Each module can contain multiple tool implementations
- Tools loaded dynamically at runtime via URLClassLoader

## Phase 4: MCP Multiplexer

### Server Registration
- **Method:** Manual registration via REST API
- **Registration Data:** host, port, capabilities
- **Conflict Resolution:** Server prefixing (e.g., `serverA.calculator`, `serverB.calculator`)

### Server Health Management
- **Failure Handling:** Retry for configurable time, then auto-remove
- **Capability Aggregation:** Combine capabilities from all registered servers
- **Load Balancing:** Route requests to appropriate registered servers

### Multiplexer Features
- Enable/disable specific tools/prompts/resources per server
- Minimize MCP client context window usage
- Act as gateway to multiple MCP server instances

## Implementation Details

### Error Handling Strategy
- **Tool Execution Errors:** Use `isError` flag in tool results (enables LLM self-correction)
- **Protocol Errors:** Standard MCP error responses for system issues
- **Registration Conflicts:** Immediate error response during registration

### Capability Management
- **Phased Approach:** Only advertise implemented capabilities
- **Dynamic Updates:** Send notifications when capabilities change
- **Multiplexer Integration:** Aggregate capabilities from registered servers

### Template Processing
- **Phase 1:** Simple `{{variable}}` placeholder replacement
- **Future Phases:** Multiplexer can support servers with different template engines
- **Flexibility:** Each server in multiplexer can use different templating approaches

## Development Phases

### Phase 1: Basic MCP Server
- Core MCP protocol implementation
- Prompts with DynamoDB + S3 storage
- Simple placeholder templating
- Basic gradle multi-project structure

### Phase 2: Resource Support
- File and S3 resource providers
- URL scheme-based provider routing
- Resource listing and reading capabilities

### Phase 3: Dynamic Tools
- ServiceLoader-based tool discovery
- URLClassLoader for JAR loading
- REST API for tool registration/deregistration
- MCP notifications for tool list changes

### Phase 4: MCP Multiplexer
- Server registration REST API
- Capability aggregation and conflict resolution
- Health monitoring and auto-removal
- Request routing to appropriate servers

## Key Design Decisions

1. **Flexibility First:** Support any prompt types, extensible architecture
2. **MCP Compliance:** Strict adherence to MCP specification
3. **Modular Design:** Separate gradle sub-projects for each feature
4. **Simple Start:** Basic templating initially, upgrade path via multiplexer
5. **Dynamic Capabilities:** Runtime tool loading and server registration
6. **Error Transparency:** Tool errors visible to LLM for self-correction
7. **Conflict Management:** Clear strategies for name conflicts at each level

## Future Extensibility

- **Template Engines:** Multiplexer enables different servers with different engines
- **Storage Backends:** Interface-based design allows multiple storage implementations
- **Transport Protocols:** Core design supports both stdio and HTTP transports
- **Authentication:** Framework ready for OAuth/authentication integration
- **Monitoring:** Architecture supports metrics and observability integration

This specification provides a complete roadmap for building a sophisticated, extensible MCP server system with dynamic capabilities and multi-server orchestration.
