package id.my.jvm.customerapi.customer

import id.my.jvm.customerapi.TestcontainersConfiguration
import org.hamcrest.Matchers.startsWith
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.put
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * Created by IntelliJ IDEA.
 * Project : customer-api
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 16/12/26
 * Time: 06.54
 */

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration::class)
class CustomerControllerIT(
    @Autowired private val mockMvc: MockMvc,
    @Autowired private val customerRepository: CustomerRepository,
    @Autowired private val passwordEncoder: PasswordEncoder,
) {

    @BeforeEach
    fun cleanUp() = customerRepository.deleteAll()

    /** Payload persis seperti yang akan dikirim aplikasi Android (gender memakai label). */
    private fun registerJson(
        nik: String = "3273010101900001",
        email: String = "budi.santoso@email.com",
        phone: String = "081234567890",
        username: String = "budi_s",
        province: String = "Jawa Barat",
        city: String = "Bandung",
    ) = """
        {
          "fullName": "Budi Santoso",
          "nik": "$nik",
          "birthPlace": "Bandung",
          "birthDate": "1990-08-17",
          "gender": "Laki-laki",
          "email": "$email",
          "phone": "$phone",
          "address": "Jl. Merdeka No. 10, RT 02/RW 05",
          "province": "$province",
          "city": "$city",
          "postalCode": "40111",
          "username": "$username",
          "password": "Rahasia123!",
          "confirmPassword": "Rahasia123!",
          "agreeTerms": true,
          "subscribeNewsletter": true
        }
    """.trimIndent()

    private fun register(json: String = registerJson()) = mockMvc.post("/api/v1/customers") {
        contentType = MediaType.APPLICATION_JSON
        content = json
    }

    private fun registerAndGetId(): String {
        register().andExpect { status { isCreated() } }
        return customerRepository.findAll().single().id.toString()
    }

    @Test
    fun `register customer returns 201 with masked nik and no password`() {
        register().andExpect {
            status { isCreated() }
            header { string("Location", startsWith("http://localhost/api/v1/customers/")) }
            jsonPath("$.id") { exists() }
            jsonPath("$.nik") { value("3273********0001") }
            jsonPath("$.gender") { value("MALE") }
            jsonPath("$.genderLabel") { value("Laki-laki") }
            jsonPath("$.province") { value("Jawa Barat") }
            jsonPath("$.city") { value("Bandung") }
            jsonPath("$.status") { value("PENDING_VERIFICATION") }
            jsonPath("$.password") { doesNotExist() }
            jsonPath("$.passwordHash") { doesNotExist() }
        }

        val saved = customerRepository.findAll().single()
        assertNotEquals("Rahasia123!", saved.passwordHash)
        assertTrue(passwordEncoder.matches("Rahasia123!", saved.passwordHash))
    }

    @Test
    fun `register with empty body returns field errors`() {
        register("{}").andExpect {
            status { isBadRequest() }
            content { contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON) }
            jsonPath("$.title") { value("Validasi gagal") }
            jsonPath("$.errors.fullName") { value("Nama lengkap wajib diisi") }
            jsonPath("$.errors.agreeTerms") { value("Anda harus menyetujui syarat & ketentuan") }
        }
    }

    @Test
    fun `register with malformed date returns error on birthDate`() {
        register(registerJson().replace("\"1990-08-17\"", "\"17-08-1990\"")).andExpect {
            status { isBadRequest() }
            jsonPath("$.errors.birthDate") { value("Format tanggal harus yyyy-MM-dd") }
        }
    }

    @Test
    fun `register with unknown gender returns error on gender`() {
        register(registerJson().replace("\"Laki-laki\"", "\"X\"")).andExpect {
            status { isBadRequest() }
            jsonPath("$.errors.gender") { exists() }
        }
    }

    @Test
    fun `register with password mismatch returns error on confirmPassword`() {
        register(registerJson().replace("\"confirmPassword\": \"Rahasia123!\"", "\"confirmPassword\": \"Beda12345\""))
            .andExpect {
                status { isBadRequest() }
                jsonPath("$.errors.confirmPassword") { value("Konfirmasi password tidak sama") }
            }
    }

    @Test
    fun `register with city outside province returns 400`() {
        register(registerJson(province = "Bali", city = "Bandung")).andExpect {
            status { isBadRequest() }
            jsonPath("$.errors.city") { exists() }
        }
    }

    @Test
    fun `register duplicate data returns 409 with conflicting fields`() {
        register().andExpect { status { isCreated() } }
        register(registerJson(email = "BUDI.SANTOSO@email.com", phone = "089999999999")).andExpect {
            status { isConflict() }
            jsonPath("$.errors.nik") { value("NIK sudah terdaftar") }
            jsonPath("$.errors.email") { value("Email sudah terdaftar") }
            jsonPath("$.errors.username") { value("Username sudah dipakai") }
            jsonPath("$.errors.phone") { doesNotExist() }
        }
    }

    @Test
    fun `availability reflects registered data`() {
        registerAndGetId()
        mockMvc.get("/api/v1/customers/availability") {
            param("username", "BUDI_S")
            param("email", "baru@email.com")
        }.andExpect {
            status { isOk() }
            jsonPath("$.username") { value(false) }
            jsonPath("$.email") { value(true) }
            jsonPath("$.nik") { doesNotExist() }
        }
    }

    @Test
    fun `list search detail update and delete`() {
        val id = registerAndGetId()
        register(registerJson(nik = "3273010101900002", email = "siti@email.com", phone = "081111111111", username = "siti"))

        mockMvc.get("/api/v1/customers").andExpect {
            status { isOk() }
            jsonPath("$.totalElements") { value(2) }
        }
        mockMvc.get("/api/v1/customers") { param("q", "siti") }.andExpect {
            jsonPath("$.totalElements") { value(1) }
            jsonPath("$.content[0].username") { value("siti") }
        }
        mockMvc.get("/api/v1/customers/$id").andExpect {
            status { isOk() }
            jsonPath("$.fullName") { value("Budi Santoso") }
        }

        mockMvc.put("/api/v1/customers/$id") {
            contentType = MediaType.APPLICATION_JSON
            content = registerJson(city = "Depok").replace("Budi Santoso", "Budi S. Updated")
        }.andExpect {
            status { isOk() }
            jsonPath("$.fullName") { value("Budi S. Updated") }
            jsonPath("$.city") { value("Depok") }
        }

        mockMvc.delete("/api/v1/customers/$id").andExpect { status { isNoContent() } }
        mockMvc.get("/api/v1/customers/$id").andExpect { status { isNotFound() } }
    }
}
