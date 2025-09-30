package com.perplexitysearch.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PerplexitySearch {

	private final HttpClient httpClient;
	private final ObjectMapper objectMapper;
	private final String apiKey;
	private final String apiUrl;

	public PerplexitySearch(ObjectMapper objectMapper,
							@Value("${perplexity.api.key:}") String apiKey,
							@Value("${perplexity.api.url:https://api.perplexity.ai/search}") String apiUrl) {
		this.httpClient = HttpClient.newBuilder()
				.connectTimeout(Duration.ofSeconds(10))
				.build();
		this.objectMapper = objectMapper;
		this.apiKey = apiKey;
		this.apiUrl = apiUrl;
	}

    @Tool(name="SearchResult", description="Search the user query on the web")
	public JsonNode search(String query) throws Exception {
		if (query == null || query.isBlank()) {
			throw new IllegalArgumentException("query must not be empty");
		}
		if (apiKey == null || apiKey.isBlank()) {
			throw new IllegalStateException("Perplexity API key is not configured (perplexity.api.key)");
		}

		Map<String, Object> body = Map.of(
				"query", query
		);

		String requestBody = objectMapper.writeValueAsString(body);

		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create(apiUrl))
				.timeout(Duration.ofSeconds(30))
				.header("Content-Type", "application/json")
				.header("Perplexity-Client-Name", "perplexitysearch-mcp")
				.header("Authorization", "Bearer " + apiKey)
				.POST(HttpRequest.BodyPublishers.ofString(requestBody))
				.build();

		HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

		int status = response.statusCode();
		String bodyStr = response.body();
		if (status >= 200 && status < 300) {
			return objectMapper.readTree(bodyStr);
		} else {
			JsonNode errNode = null;
			try {
				errNode = objectMapper.readTree(bodyStr);
			} catch (Exception ignored) {
			}
			throw new RuntimeException("Perplexity API returned status=" + status + " body=" + bodyStr + " parsedError=" + errNode);
		}
	}

}
