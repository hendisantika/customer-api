package id.my.jvm.customerapi.customer.validation

import id.my.jvm.customerapi.customer.Gender
import id.my.jvm.customerapi.customer.dto.RegisterCustomerRequest
import id.my.jvm.customerapi.customer.dto.maskNik
import jakarta.validation.Validation
import org.junit.jupiter.api.Test
import java.time.LocalDate
import kotlin.test.assertEquals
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

class ConstraintsTest {

    private val validator = Validation.buildDefaultValidatorFactory().validator

    private fun validRequest() = RegisterCustomerRequest(
        fullName = "Budi Santoso",
        nik = "3273010101900001",
        birthPlace = "Bandung",
        birthDate = LocalDate.of(1990, 8, 17),
        gender = Gender.MALE,
        email = "budi@email.com",
        phone = "081234567890",
        address = "Jl. Merdeka No. 10",
        province = "Jawa Barat",
        city = "Bandung",
        postalCode = "40111",
        username = "budi_s",
        password = "Rahasia123",
        confirmPassword = "Rahasia123",
        agreeTerms = true,
    )

    private fun errorsOf(request: RegisterCustomerRequest): Map<String, String> =
        validator.validate(request).associate { it.propertyPath.toString() to it.message }

    @Test
    fun `valid request has no violation`() {
        assertTrue(errorsOf(validRequest()).isEmpty())
    }

    @Test
    fun `empty request reports every required field`() {
        val errors = errorsOf(RegisterCustomerRequest())
        listOf(
            "fullName", "nik", "birthPlace", "birthDate", "gender", "email", "phone",
            "address", "province", "city", "postalCode", "username", "password", "confirmPassword", "agreeTerms",
        ).forEach { assertTrue(it in errors, "field $it harus error") }
    }

    @Test
    fun `rejects customer younger than 17`() {
        val errors = errorsOf(validRequest().copy(birthDate = LocalDate.now().minusYears(16)))
        assertEquals("Usia minimal 17 tahun", errors["birthDate"])
    }

    @Test
    fun `rejects weak password and mismatched confirmation`() {
        val errors = errorsOf(validRequest().copy(password = "abcdefgh", confirmPassword = "abcdefgx"))
        assertEquals("Minimal 8 karakter, kombinasi huruf dan angka", errors["password"])
        assertEquals("Konfirmasi password tidak sama", errors["confirmPassword"])
    }

    @Test
    fun `rejects invalid nik phone and postal code formats`() {
        val errors = errorsOf(validRequest().copy(nik = "12345", phone = "0212345", postalCode = "4011a"))
        assertEquals("NIK harus 16 digit angka", errors["nik"])
        assertEquals("Nomor HP diawali 08, 10–13 digit", errors["phone"])
        assertEquals("Kode pos harus 5 digit", errors["postalCode"])
    }

    @Test
    fun `gender accepts code and android label`() {
        assertEquals(Gender.MALE, Gender.from("MALE"))
        assertEquals(Gender.FEMALE, Gender.from("Perempuan"))
    }

    @Test
    fun `nik is masked`() {
        assertEquals("3273********0001", maskNik("3273010101900001"))
    }
}
