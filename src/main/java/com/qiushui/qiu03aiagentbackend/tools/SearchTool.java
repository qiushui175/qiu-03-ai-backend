package com.qiushui.qiu03aiagentbackend.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * @author qiu
 * @version 1.0
 * @className SearchTool
 * @packageName com.qiushui.qiu03aiagentbackend.tools
 * @Description A tool for performing Baidu searches using the search-api.
 * @date 2025/12/12 17:56
 * @since 1.0
 */
@Component
@Slf4j
public class SearchTool {
    private static final String API_BASE_URL = "https://www.searchapi.io/api/v1/search";

    @Value("${search-api.key}")
    private String apiKey;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public SearchTool() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    @Tool(description = "Search for information using Baidu via search-api")
    public String search(@ToolParam(description = "The query to search for") String query) {
        if (query == null || query.trim().isEmpty()) {
            return "Error: Search query cannot be empty";
        }

        if (apiKey == null || apiKey.trim().isEmpty()) {
            return "Error: API key is not configured.  Please set 'search-api.key' in application.properties";
        }

        try {
            // Build URL with proper encoding
            String url = UriComponentsBuilder
                    .fromHttpUrl(API_BASE_URL)
                    .queryParam("engine", "baidu")
                    .queryParam("q", query)
                    .queryParam("api_key", apiKey)
                    .build()
                    .toUriString();

            log.info("Performing search with query: {}", query);
            log.debug("Request URL: {}", url.replace(apiKey, "***"));

            // Set headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Accept", "application/json");

            HttpEntity<String> entity = new HttpEntity<>(headers);

            // Perform the HTTP GET request
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    String.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                String responseBody = response.getBody();
                return formatSearchResults(responseBody);
            } else {
                return "Error:  Received status code " + response.getStatusCode();
            }

        } catch (HttpClientErrorException e) {
            log.error("HTTP error during search:  {} - {}", e.getStatusCode(), e.getMessage());

            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                return "Error: API endpoint not found.  Please verify the SearchAPI configuration and ensure your subscription includes Baidu search. ";
            } else if (e.getStatusCode() == HttpStatus.UNAUTHORIZED) {
                return "Error: Invalid API key. Please check your search-api.key configuration.";
            } else if (e.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                return "Error: Rate limit exceeded. Please try again later.";
            }

            return "Error during search: " + e.getStatusCode() + " - " + e.getMessage();

        } catch (Exception e) {
            log.error("Unexpected error during search", e);
            return "Error during search: " + e.getMessage();
        }
    }

    /**
     * Format the search results to make them more readable
     */
    private String formatSearchResults(String jsonResponse) {
        try {
            JsonNode rootNode = objectMapper.readTree(jsonResponse);
            StringBuilder result = new StringBuilder();

            // Extract organic results if available
            JsonNode organicResults = rootNode.path("organic_results");

            if (organicResults.isArray() && organicResults.size() > 0) {
                result.append("Search Results:\n\n");

                int count = 0;
                for (JsonNode item : organicResults) {
                    if (count >= 5) break; // Limit to top 5 results

                    String title = item.path("title").asText("");
                    String link = item.path("link").asText("");
                    String snippet = item.path("snippet").asText("");

                    result.append(String.format("%d. %s\n", count + 1, title));
                    result.append(String.format("   URL: %s\n", link));
                    if (!snippet.isEmpty()) {
                        result.append(String.format("   %s\n", snippet));
                    }
                    result.append("\n");
                    count++;
                }

                return result.toString();
            } else {
                // Return raw JSON if organic results are not available
                return jsonResponse;
            }

        } catch (Exception e) {
            log.warn("Failed to format search results, returning raw response", e);
            return jsonResponse;
        }
    }

    /**
     * Alternative search method using Google engine
     * (in case Baidu is not available in your SearchAPI plan)
     */
    @Tool(description = "Search for information using Google via search-api")
    public String googleSearch(@ToolParam(description = "The query to search for") String query) {
        if (query == null || query.trim().isEmpty()) {
            return "Error:  Search query cannot be empty";
        }

        try {
            String url = UriComponentsBuilder
                    .fromHttpUrl(API_BASE_URL)
                    .queryParam("engine", "google")
                    .queryParam("q", query)
                    .queryParam("api_key", apiKey)
                    .build()
                    .toUriString();

            log.info("Performing Google search with query: {}", query);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    String.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                return formatSearchResults(response.getBody());
            } else {
                return "Error: Received status code " + response.getStatusCode();
            }

        } catch (Exception e) {
            log.error("Error during Google search", e);
            return "Error during search: " + e.getMessage();
        }
    }
}