package books_api;

import books_api.controller.BookController;
import books_api.dto.BookRequest;
import books_api.entity.User;
import books_api.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BooksApiApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private BookController bookController;

	@Test
	void usersStoredInDatabaseWithBcryptHashes() {
		User regularUser = userRepository.findByUsername("user").orElseThrow();
		User adminUser = userRepository.findByUsername("admin").orElseThrow();

		assertNotEquals("user123", regularUser.getPassword());
		assertNotEquals("admin123", adminUser.getPassword());
		assertTrue(passwordEncoder.matches("user123", regularUser.getPassword()));
		assertTrue(passwordEncoder.matches("admin123", adminUser.getPassword()));
	}

	@Test
	void unauthenticatedRequestReturnsCustom401Json() throws Exception {
		mockMvc.perform(get("/api/v1/books"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.status").value(401))
				.andExpect(jsonPath("$.error").value("Unauthorized"))
				.andExpect(jsonPath("$.path").value("/api/v1/books"));
	}

	@Test
	void authLoginSupportsValidAndInvalidCredentials() throws Exception {
		// Invalid password -> custom 401 JSON
		mockMvc.perform(post("/api/v1/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "username": "user",
								  "password": "wrongpassword"
								}
								"""))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.status").value(401))
				.andExpect(jsonPath("$.error").value("Unauthorized"));

		// Valid login establishes authenticated session
		MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "username": "user",
								  "password": "user123"
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value("user"))
				.andReturn();

		MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
		mockMvc.perform(get("/api/v1/books").session(session))
				.andExpect(status().isOk());
	}

	@Test
	void userCanReadBooksButGetsCustom403OnAdminEndpoints() throws Exception {
		// USER can read
		mockMvc.perform(get("/api/v1/books")
						.with(httpBasic("user", "user123")))
				.andExpect(status().isOk());

		// USER cannot create, update, patch, or delete -> 403 custom JSON
		mockMvc.perform(post("/api/v1/books")
						.with(httpBasic("user", "user123"))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "title": "Spring Security in Action",
								  "authorId": 1,
								  "price": 550.0
								}
								"""))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.status").value(403))
				.andExpect(jsonPath("$.error").value("Forbidden"))
				.andExpect(jsonPath("$.path").value("/api/v1/books"));

		mockMvc.perform(delete("/api/v1/books/1")
						.with(httpBasic("user", "user123")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.status").value(403))
				.andExpect(jsonPath("$.error").value("Forbidden"));
	}

	@Test
	void adminCanPerformFullBookCrud() throws Exception {
		// ADMIN creates a book -> 201 Created
		mockMvc.perform(post("/api/v1/books")
						.with(httpBasic("admin", "admin123"))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "title": "Spring Security Guide",
								  "authorId": 10,
								  "price": 499.0
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.title").value("Spring Security Guide"));

		// USER can search created book -> 200 OK
		mockMvc.perform(get("/api/v1/books/search")
						.param("title", "Security")
						.with(httpBasic("user", "user123")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].title").value("Spring Security Guide"));

		// ADMIN updates -> 200 OK
		mockMvc.perform(put("/api/v1/books/1")
						.with(httpBasic("admin", "admin123"))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "title": "Spring Security Updated",
								  "authorId": 10,
								  "price": 599.0
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.price").value(599.0));

		// ADMIN patches -> 200 OK
		mockMvc.perform(patch("/api/v1/books/1")
						.with(httpBasic("admin", "admin123"))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "price": 625.0
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.price").value(625.0));

		// ADMIN deletes -> 204 No Content
		mockMvc.perform(delete("/api/v1/books/1")
						.with(httpBasic("admin", "admin123")))
				.andExpect(status().isNoContent());
	}

	@Test
	@WithMockUser(username = "user", roles = "USER")
	void preAuthorizeEnforcesAdminRoleAtMethodLevel() {
		BookRequest request = new BookRequest();
		request.setTitle("Unauthorized Direct Call");
		request.setAuthorId(1L);
		request.setPrice(100.0);

		assertThrows(AuthorizationDeniedException.class, () -> bookController.createBook(request));
	}
}
