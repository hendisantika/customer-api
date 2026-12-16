package id.my.jvm.customerapi.customer

import id.my.jvm.customerapi.TestcontainersConfiguration
import org.hamcrest.Matchers.contains
import org.hamcrest.Matchers.containsString
import org.hamcrest.Matchers.hasItem
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post

/**
 * Created by IntelliJ IDEA.
 * Project : customer-api
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 16/12/26
 * Time: 08.45
 */

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration::class)
class CustomerListIT(
    @Autowired private val mockMvc: MockMvc,
    @Autowired private val customerRepository: CustomerRepository,
) {

    @BeforeEach
    fun seed() {
        customerRepository.deleteAll()
        register("Budi Santoso", "3273010101900001", "budi@email.com", "081200000001", "budi_s", "Laki-laki", "Jawa Barat", "Bandung", true)
        register("Siti Aminah", "3171010101900002", "siti@email.com", "081200000002", "siti_a", "Perempuan", "DKI Jakarta", "Jakarta Selatan", false)
        register("Andi Wijaya", "3273010101900003", "andi@email.com", "081200000003", "andi_w", "Laki-laki", "Jawa Barat", "Depok", false)
    }

    private fun register(
        name: String, nik: String, email: String, phone: String, username: String,
        gender: String, province: String, city: String, newsletter: Boolean,
    ) {
        mockMvc.post("/api/v1/customers") {
            contentType = MediaType.APPLICATION_JSON
            content = """
                {"fullName":"$name","nik":"$nik","birthPlace":"Bandung","birthDate":"1990-08-17","gender":"$gender",
                 "email":"$email","phone":"$phone","address":"Jl. Merdeka No. 10","province":"$province","city":"$city",
                 "postalCode":"40111","username":"$username","password":"Rahasia123!","confirmPassword":"Rahasia123!",
                 "agreeTerms":true,"subscribeNewsletter":$newsletter}
            """.trimIndent()
        }.andExpect { status { isCreated() } }
    }

    @Test
    fun `without params uses page 0 size 20 newest first`() {
        mockMvc.get("/api/v1/customers").andExpect {
            status { isOk() }
            jsonPath("$.page") { value(0) }
            jsonPath("$.size") { value(20) }
            jsonPath("$.totalElements") { value(3) }
            jsonPath("$.content[0].username") { value("andi_w") }
        }
    }

    @Test
    fun `sort and paging`() {
        mockMvc.get("/api/v1/customers") {
            param("page", "1"); param("size", "1"); param("sort", "fullName,asc")
        }.andExpect {
            status { isOk() }
            jsonPath("$.page") { value(1) }
            jsonPath("$.size") { value(1) }
            jsonPath("$.totalPages") { value(3) }
            jsonPath("$.content[0].fullName") { value("Budi Santoso") }
        }
        mockMvc.get("/api/v1/customers") { param("sort", "province,desc"); param("sort", "city,asc") }.andExpect {
            status { isOk() }
            // provinsi desc (Jawa Barat > DKI Jakarta), lalu kota asc (Bandung < Depok)
            jsonPath("$.content[*].username") { value(contains("budi_s", "andi_w", "siti_a")) }
        }
    }

    @Test
    fun `dynamic filters combine with AND`() {
        mockMvc.get("/api/v1/customers") { param("province", "jawa barat") }.andExpect {
            jsonPath("$.totalElements") { value(2) }
        }
        mockMvc.get("/api/v1/customers") {
            param("province", "Jawa Barat"); param("gender", "MALE"); param("subscribeNewsletter", "false")
        }.andExpect {
            jsonPath("$.totalElements") { value(1) }
            jsonPath("$.content[0].username") { value("andi_w") }
        }
        mockMvc.get("/api/v1/customers") { param("gender", "FEMALE"); param("city", "Jakarta Selatan") }.andExpect {
            jsonPath("$.totalElements") { value(1) }
            jsonPath("$.content[0].username") { value("siti_a") }
        }
        mockMvc.get("/api/v1/customers") { param("q", "0812000000"); param("status", "PENDING_VERIFICATION") }.andExpect {
            jsonPath("$.totalElements") { value(3) }
        }
        mockMvc.get("/api/v1/customers") { param("q", "%") }.andExpect {
            jsonPath("$.totalElements") { value(0) }
        }
        mockMvc.get("/api/v1/customers") { param("q", "  "); param("city", "") }.andExpect {
            jsonPath("$.totalElements") { value(3) }
        }
    }

    @Test
    fun `swagger sample sort string returns 400 not 500`() {
        mockMvc.get("/api/v1/customers") {
            param("page", "0"); param("size", "1"); param("sort", "[\"string\"]")
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.errors.sort") { value(containsString("tidak bisa dipakai untuk sort")) }
        }
    }

    @Test
    fun `invalid page size and enum return 400`() {
        mockMvc.get("/api/v1/customers") { param("page", "-1"); param("size", "101") }.andExpect {
            status { isBadRequest() }
            jsonPath("$.errors.page") { exists() }
            jsonPath("$.errors.size") { exists() }
        }
        mockMvc.get("/api/v1/customers") { param("gender", "X") }.andExpect { status { isBadRequest() } }
    }

    @Test
    fun `openapi documents page size sort defaults and filters`() {
        mockMvc.get("/v3/api-docs").andExpect {
            status { isOk() }
            val params = "$.paths['/api/v1/customers'].get.parameters"
            jsonPath("$params[?(@.name=='page')].schema.default") { value(hasItem(0)) }
            jsonPath("$params[?(@.name=='size')].schema.default") { value(hasItem(20)) }
            jsonPath("$params[?(@.name=='sort')].schema.items.default") { value(hasItem("createdAt,desc")) }
            jsonPath("$params[*].name") { value(org.hamcrest.Matchers.not(hasItem("pageable"))) }
            jsonPath("$params[*].name") { value(org.hamcrest.Matchers.hasItems("q", "gender", "status", "province", "city", "subscribeNewsletter")) }
        }
    }
}
