package com.example.createcustomagentspringboot;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.context.ActiveProfiles;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CreateCustomAgentSpringbootApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void rootEndpointReturnsWelcomeMessage() throws Exception {
		mockMvc.perform(MockMvcRequestBuilders.get("/"))
			.andExpect(status().isOk())
			.andExpect(content().string("Spring Boot is running!"));
	}

	@Test
	void productCrudAndBulkCreateFlow() throws Exception {
		String product = """
				{"name":"Keyboard","description":"Mechanical keyboard","price":79.99}
				""";
		String location = mockMvc.perform(MockMvcRequestBuilders.post("/api/products")
						.contentType("application/json")
						.content(product))
				.andExpect(status().isCreated())
				.andReturn()
				.getResponse()
				.getHeader("Location");
		Long productId = Long.valueOf(location.substring(location.lastIndexOf('/') + 1));

		mockMvc.perform(MockMvcRequestBuilders.get("/api/products/{id}", productId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Keyboard"));
		mockMvc.perform(MockMvcRequestBuilders.put("/api/products/{id}", productId)
						.contentType("application/json")
						.content("""
								{"name":"Updated keyboard","description":"Updated description","price":89.99}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Updated keyboard"));
		mockMvc.perform(MockMvcRequestBuilders.get("/api/products"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].name").value("Updated keyboard"));

		mockMvc.perform(MockMvcRequestBuilders.post("/api/products/bulk")
						.contentType("application/json")
						.content("""
								[
								  {"name":"Mouse","description":"Wireless mouse","price":25.50},
								  {"name":"Monitor","description":"27 inch monitor","price":199.00}
								]
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.length()").value(2));

		mockMvc.perform(MockMvcRequestBuilders.post("/api/products/bulk")
						.contentType("application/json")
						.content("[]"))
				.andExpect(status().isBadRequest());
		mockMvc.perform(MockMvcRequestBuilders.post("/api/products/bulk")
						.contentType("application/json")
						.content("[null]"))
				.andExpect(status().isBadRequest());

		mockMvc.perform(MockMvcRequestBuilders.delete("/api/products/{id}", productId))
				.andExpect(status().isNoContent());
		mockMvc.perform(MockMvcRequestBuilders.get("/api/products/{id}", productId))
				.andExpect(status().isNotFound());
	}

}
