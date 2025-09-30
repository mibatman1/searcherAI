package com.perplexitysearch;

import java.util.List;

import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.perplexitysearch.service.PerplexitySearch;

@SpringBootApplication
public class PerplexitysearchApplication {

	public static void main(String[] args) {
		SpringApplication.run(PerplexitysearchApplication.class, args);
	}

	@Bean
	List<ToolCallback>tool(PerplexitySearch perplexitySearch){
		return List.of(ToolCallbacks.from(perplexitySearch));
	}
}
