package ru.etu.library.controller

import com.fasterxml.jackson.databind.JsonNode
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
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.springframework.transaction.annotation.Transactional
import ru.etu.library.entity.*
import ru.etu.library.repository.*
import java.time.LocalDateTime

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@WithMockUser(username = "test@example.com", roles = ["USER"])
class ApiControllerIntegrationTest @Autowired constructor(
    private val mvc: MockMvc,
    private val mapper: ObjectMapper,
    private val authors: AuthorRepository,
    private val categories: CategoryRepository,
    private val books: BookRepository,
    private val users: UserRepository,
    private val loans: LoanRepository,
    private val encoder: PasswordEncoder,
) {
    private lateinit var author: Author
    private lateinit var category: Category
    private lateinit var reader: User

    @BeforeEach fun prepareData() {
        author = authors.save(Author("Лев", "Толстой"))
        category = categories.save(Category("Художественная литература"))
        reader = users.save(User("fixture@example.com", encoder.encode("secret"), "Иван", "Иванов"))
    }

    @ParameterizedTest
    @ValueSource(strings = ["books", "authors", "categories", "users", "loans"])
    fun `CRUD persists changes and removes the record`(resource: String) {
        val data = payload(resource)
        val created = response(post("/api/$resource"), data, 201)
        val id = created["id"].asLong()
        assertThat(id).isPositive()
        val read = response(get("/api/$resource/$id"))
        assertThat(read).isEqualTo(created)
        val field = when (resource) {
            "books" -> "title"
            "authors" -> "lastName"
            "categories" -> "description"
            "users" -> "firstName"
            else -> "dueDate"
        }
        val newValue = if (resource == "loans") "2026-02-01T10:00:00" else "Обновлено"
        data[field] = newValue
        response(put("/api/$resource/$id"), data)
        val updated = response(get("/api/$resource/$id"))
        assertThat(updated[field].asText()).isEqualTo(newValue)
        assertThat(updated["id"].asLong()).isEqualTo(id)
        response(delete("/api/$resource/$id"), status = 204)
        response(get("/api/$resource/$id"), status = 404)
        val exists = when (resource) {
            "books" -> books.existsById(id)
            "authors" -> authors.existsById(id)
            "categories" -> categories.existsById(id)
            "users" -> users.existsById(id)
            else -> loans.existsById(id)
        }
        assertThat(exists).isFalse()
    }

    @Test fun `book list is empty before inserting a book`() {
        mvc.perform(get("/api/books")).andExpect(status().isOk)
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.length()").value(0))
    }

    @Test fun `book response resolves author and category`() {
        val created = response(post("/api/books"), payload("books"), 201)
        assertThat(created["authorName"].asText()).isEqualTo("Лев Толстой")
        assertThat(created["categoryName"].asText()).isEqualTo(category.name)
        assertThat(created.has("author")).isFalse()
    }

    @ParameterizedTest
    @ValueSource(strings = ["books", "authors", "categories", "users", "loans"])
    fun `missing objects return 404`(resource: String) {
        response(get("/api/$resource/9223372036854775807"), status = 404)
        response(delete("/api/$resource/9223372036854775807"), status = 404)
    }

    @ParameterizedTest
    @ValueSource(ints = [0, -1])
    fun `invalid copy count returns a field error`(copies: Int) {
        val data = payload("books").apply { this["availableCopies"] = copies }
        val error = response(post("/api/books"), data, 400)
        assertThat(error["errors"].has("availableCopies")).isTrue()
        assertThat(books.count()).isZero()
    }

    @Test fun `blank book title and missing date are rejected`() {
        val data = payload("books").apply { this["title"] = "  "; this["publicationDate"] = null }
        val error = response(post("/api/books"), data, 400)
        assertThat(error["errors"].has("title")).isTrue()
        assertThat(error["errors"].has("publicationDate")).isTrue()
    }

    @Test fun `unknown author cannot create an orphan book`() {
        val data = payload("books").apply { this["authorId"] = Long.MAX_VALUE }
        response(post("/api/books"), data, 400)
        assertThat(books.count()).isZero()
    }

    @Test fun `search is case insensitive and available excludes zero copies`() {
        val first = persistBook()
        books.save(Book("Нет экземпляров", "zero", author, category, availableCopies = 0))
        val found = response(get("/api/books/search").param("title", "ВОЙНА"))
        assertThat(found.map { it["id"].asLong() }).containsExactly(first.id)
        val available = response(get("/api/books/available"))
        assertThat(available.map { it["id"].asLong() }).containsExactly(first.id)
    }

    @Test fun `reader responses omit password and preserve hash when omitted on update`() {
        val created = response(post("/api/users"), payload("users"), 201)
        val id = created["id"].asLong()
        val saved = users.findById(id).orElseThrow()
        val hash = saved.password
        assertThat(encoder.matches("new-password", hash)).isTrue()
        assertThat(hash).isNotEqualTo("new-password")
        assertThat(created.has("password")).isFalse()
        val data = payload("users").apply { remove("password"); this["firstName"] = "Изменено" }
        val updated = response(put("/api/users/$id"), data)
        assertThat(users.findById(id).orElseThrow().password).isEqualTo(hash)
        assertThat(updated["createdAt"]).isEqualTo(created["createdAt"])
        val byEmail = response(get("/api/users/email/new@example.com"))
        assertThat(byEmail["id"].asLong()).isEqualTo(id)
        response(get("/api/users")).forEach { assertThat(it.has("password")).isFalse() }
    }

    @ParameterizedTest
    @ValueSource(strings = ["authors", "categories", "books", "users"])
    fun `deleting a referenced record returns 409 and preserves data`(resource: String) {
        val book = persistBook()
        loans.saveAndFlush(Loan(book, reader, LocalDateTime.now(), LocalDateTime.now().plusDays(7)))
        val id = when (resource) {
            "authors" -> author.id
            "categories" -> category.id
            "books" -> book.id
            else -> reader.id
        }
        response(delete("/api/$resource/$id"), status = 409)
        assertThat(books.existsById(book.id!!)).isTrue()
        assertThat(loans.count()).isEqualTo(1)
    }

    @Test fun `duplicate email returns conflict without a second reader`() {
        val data = payload("users").apply { this["email"] = reader.email }
        response(post("/api/users"), data, 409)
    }

    @Test fun `malformed JSON and missing search parameter return 400`() {
        mvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON).content("{bad"))
            .andExpect(status().isBadRequest)
        response(get("/api/books/search"), status = 400)
        response(get("/api/books/not-a-number"), status = 400)
    }

    private fun payload(resource: String): MutableMap<String, Any?> = when (resource) {
        "authors" -> mutableMapOf("firstName" to "Новый", "lastName" to "Автор")
        "categories" -> mutableMapOf("name" to "Новая категория", "description" to "Описание")
        "books" -> mutableMapOf("title" to "Война и мир", "isbn" to "new-isbn",
            "publicationDate" to "1869-01-01", "availableCopies" to 3,
            "authorId" to author.id, "categoryId" to category.id)
        "users" -> mutableMapOf("email" to "new@example.com", "password" to "new-password",
            "firstName" to "Имя", "lastName" to "Фамилия")
        else -> mutableMapOf("bookId" to persistBook().id, "userId" to reader.id,
            "loanDate" to "2026-01-01T10:00:00", "dueDate" to "2026-01-15T10:00:00", "status" to "ACTIVE")
    }

    private fun persistBook() = books.saveAndFlush(Book("Война и мир", "war", author, category, availableCopies = 5))

    private fun response(
        request: org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder,
        data: Map<String, Any?>? = null,
        status: Int = 200,
    ): JsonNode {
        if (data != null) request.contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(data))
        val result = mvc.perform(request).andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().`is`(status)).andReturn().response
        return if (result.getContentAsString(Charsets.UTF_8).isBlank()) mapper.nodeFactory.nullNode() else mapper.readTree(result.getContentAsString(Charsets.UTF_8))
    }
}
