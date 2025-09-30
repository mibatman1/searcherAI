# SearcherAI

A Spring Boot application that integrates with the Perplexity AI API to provide advanced search capabilities through Spring AI's Model Context Protocol (MCP).

## Description

Perplexity Search is a Spring Boot application that leverages the Perplexity AI API to perform sophisticated web searches. Built with Spring AI's MCP Server integration, it provides a robust interface for making search queries and handling responses in a JSON format. The service is designed to be used as a tool within a larger AI-powered application, offering seamless integration with Spring AI's tooling system.

## Features

- Integration with Perplexity AI API for web search
- Spring AI MCP Server implementation
- Configurable API endpoints and timeouts
- Robust error handling and response processing
- JSON-based communication

## Prerequisites

- Java 17 or higher
- Maven 3.6.x or higher
- Spring Boot 3.5.6
- Spring AI 1.0.2
- Perplexity AI API key

## Getting Started

### Installation

1. Clone the repository:
```bash
git clone https://github.com/mibatman1/searcherAI.git
```

2. Navigate to the project directory:
```bash
cd perplexitysearch
```

3. Build the project:
```bash
./mvnw clean install
```

### Running the Application

You can run the application using Maven:

```bash
./mvnw spring-boot:run
```

The application will start on port 8080 (default).

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/
│   │       └── perplexitysearch/
│   │           ├── PerplexitysearchApplication.java    # Main application class with Spring AI tool configuration
│   │           ├── config/
│   │           │   └── PerplexitySearchConfig.java     # ObjectMapper configuration
│   │           └── service/
│   │               └── PerplexitySearch.java           # Core search service implementation
│   └── resources/
│       └── application.properties                      # Application and API configuration
└── test/
    └── java/
        └── com/
            └── perplexitysearch/
                └── PerplexitysearchApplicationTests.java
```

### Key Components

- **PerplexitySearch**: Main service class that implements the search functionality using the Perplexity AI API
- **PerplexitySearchConfig**: Configuration class that sets up the ObjectMapper for JSON handling
- **PerplexitysearchApplication**: Main application class that configures Spring AI tools

## Configuration

The application is configured through the `application.properties` file located in the `src/main/resources` directory.

### Required Configuration

```properties
# Perplexity AI API Configuration
perplexity.api.key=YOUR_API_KEY
perplexity.api.url=https://api.perplexity.ai/search

# Spring AI MCP Server Configuration
spring.ai.mcp.server.type=sync
spring.ai.mcp.server.name=perplexitysearch
spring.ai.mcp.server.version=1.0.0

# Application Configuration
spring.application.name=perplexitysearch
spring.main.web-application-type=none
spring.main.banner-mode=off
```

Make sure to replace `YOUR_API_KEY` with your actual Perplexity AI API key.

## Usage

The search functionality is exposed as a Spring AI tool and can be used within the Spring AI MCP context. The service provides a search method with the following annotation:

```java
@Tool(name="SearchResult", description="Search the user query on the web")
public JsonNode search(String query)
```

### Integration with LLMs (MCP Configuration)

To use this search capability with Large Language Models through the Model Context Protocol, you'll need to configure the service in your VS Code's `mcp.json` file. Here's the configuration:

```json
{
  "servers": {
    "perplexitysearch": {
      "command": "java",
      "args": ["-jar", "/path/to/perplexitysearch-0.0.1-SNAPSHOT.jar"]
    }
  }
}
```

Replace `/path/to/` with the actual path to your JAR file. For example:
```json
{
  "servers": {
    "perplexitysearch": {
      "command": "java",
      "args": ["-jar", "/home/username/Projects/perplexitysearch/target/perplexitysearch-0.0.1-SNAPSHOT.jar"]
    }
  }
}
```

The service exposes the following tool configuration:

```json
{
  "schema_version": "v1",
  "name": "perplexitysearch",
  "description": "A tool for performing web searches using Perplexity AI",
  "version": "1.0.0",
  "tools": [
    {
      "name": "SearchResult",
      "description": "Search the user query on the web",
      "parameters": {
        "type": "object",
        "properties": {
          "query": {
            "type": "string",
            "description": "The search query to be executed"
          }
        },
        "required": ["query"]
      }
    }
  ]
}
```

### Example LLM Integration

1. Start the Perplexity Search service
2. In your LLM application, configure the MCP client to connect to this service:

```python
# Example with OpenAI
from openai import OpenAI
import json

client = OpenAI()

messages = [
    {"role": "system", "content": "You have access to a web search tool."},
    {"role": "user", "content": "Search for the latest news about Spring AI"}
]

# Tool configuration
tools = [{
    "type": "function",
    "function": {
        "name": "SearchResult",
        "description": "Search the web using Perplexity AI",
        "parameters": {
            "type": "object",
            "properties": {
                "query": {
                    "type": "string",
                    "description": "The search query"
                }
            },
            "required": ["query"]
        }
    }
}]

response = client.chat.completions.create(
    model="gpt-4",
    messages=messages,
    tools=tools,
    tool_choice="auto"
)
```

### Connecting Multiple LLMs

The service can be used with various LLM providers that support function calling or tool use:
- OpenAI (GPT-3.5/4)
- Anthropic (Claude)
- Local LLMs (through compatible frameworks)

Make sure to adjust the MCP configuration based on your specific LLM's requirements for tool/function calling.

### Example Response

The service returns search results in JSON format. A successful response will contain the search results from the Perplexity AI API.
```
