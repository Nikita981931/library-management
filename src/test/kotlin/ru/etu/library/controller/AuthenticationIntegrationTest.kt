package ru.etu.library.controller

import com.fasterxml.jackson.databind.ObjectMapper
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.mock.web.MockHttpSession
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.springframework.transaction.annotation.Transactional
import ru.etu.library.entity.User
import ru.etu.library.repository.UserRepository

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthenticationIntegrationTest @Autowired constructor(
    private val mvc: MockMvc,
    private val mapper: ObjectMapper,
    private val users: UserRepository,
    private val encoder: PasswordEncoder,
) {
    @BeforeEach fun prepareReader() {
        users.saveAndFlush(User("login@example.com", encoder.encode("password123"), "Тест", "Читатель"))
    }

    @ParameterizedTest
    @ValueSource(strings = ["books", "authors", "categories", "users", "loans"])
    fun `anonymous requests are unauthorized`(resource: String) {
        mvc.perform(get("/api/$resource")).andExpect(status().isUnauthorized)
            .andExpect(jsonPath("$.status").value(401))
    }

    @Test fun `JSON login persists authentication for the following request`() {
        val session = login()
        mvc.perform(get("/api/books").session(session)).andExpect(status().isOk)
        mvc.perform(get("/api/books")).andExpect(status().isUnauthorized)
    }

    @ParameterizedTest
    @ValueSource(strings = ["wrong-password", "incorrect"])
    fun `wrong passwords cannot start a session`(password: String) {
        val result = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
            .content(mapper.writeValueAsString(mapOf("email" to "login@example.com", "password" to password))))
            .andExpect(status().isUnauthorized)
            .andExpect(jsonPath("$.message").value("Неверный email или пароль")).andReturn()
        assertThat(result.request.getSession(false)).isNull()
    }

    @Test fun `unknown email returns the same generic authentication error`() {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
            .content("""{"email":"missing@example.com","password":"password123"}"""))
            .andExpect(status().isUnauthorized)
            .andExpect(jsonPath("$.message").value("Неверный email или пароль"))
    }

    @Test fun `login validates both required fields`() {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.errors.email").exists())
            .andExpect(jsonPath("$.errors.password").exists())
    }

    @Test fun `logout invalidates the session and expires its cookie`() {
        val session = login()
        mvc.perform(post("/api/auth/logout").session(session)).andExpect(status().isOk)
            .andExpect(header().string("Set-Cookie", org.hamcrest.Matchers.containsString("Max-Age=0")))
        assertThat(session.isInvalid).isTrue()
        mvc.perform(get("/api/books")).andExpect(status().isUnauthorized)
        mvc.perform(post("/api/auth/logout")).andExpect(status().isOk)
    }

    @Test fun `repeated login changes the existing session ID`() {
        val session = login()
        val oldId = session.id
        val next = login(session = session)
        assertThat(next.id).isNotEqualTo(oldId)
        mvc.perform(get("/api/books").session(next)).andExpect(status().isOk)
    }

    @Test
    @WithMockUser(roles = ["OTHER"])
    fun `an authenticated user without USER role is forbidden`() {
        mvc.perform(get("/api/books")).andExpect(status().isForbidden)
            .andExpect(jsonPath("$.status").value(403))
    }

    @Test fun `new and changed passwords work for real authentication`() {
        val adminSession = login()
        val payload = mutableMapOf("email" to "new-login@example.com", "password" to "first-password",
            "firstName" to "Новый", "lastName" to "Читатель")
        val created = mvc.perform(post("/api/users").session(adminSession)
            .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(payload)))
            .andExpect(status().isCreated).andExpect(jsonPath("$.password").doesNotExist()).andReturn()
        val id = mapper.readTree(created.response.getContentAsString(Charsets.UTF_8))["id"].asLong()
        val oldHash = users.findById(id).orElseThrow().password
        assertThat(encoder.matches("first-password", oldHash)).isTrue()
        login("new-login@example.com", "first-password")
        payload["password"] = "second-password"
        mvc.perform(put("/api/users/$id").session(adminSession).contentType(MediaType.APPLICATION_JSON)
            .content(mapper.writeValueAsString(payload))).andExpect(status().isOk)
        assertThat(users.findById(id).orElseThrow().password).isNotEqualTo(oldHash)
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
            .content("""{"email":"new-login@example.com","password":"first-password"}"""))
            .andExpect(status().isUnauthorized)
        login("new-login@example.com", "second-password")
    }

    private fun login(
        email: String = "login@example.com",
        password: String = "password123",
        session: MockHttpSession? = null,
    ): MockHttpSession {
        val request = post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
            .content(mapper.writeValueAsString(mapOf("email" to email, "password" to password)))
        if (session != null) request.session(session)
        val result = mvc.perform(request).andExpect(status().isOk)
            .andExpect(jsonPath("$.email").value(email))
            .andExpect(jsonPath("$.role").value("USER"))
            .andExpect(jsonPath("$.password").doesNotExist()).andReturn()
        return result.request.getSession(false) as MockHttpSession
    }
}
