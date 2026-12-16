package id.my.jvm.customerapi.region

import id.my.jvm.customerapi.TestcontainersConfiguration
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get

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
class RegionControllerIT(@Autowired private val mockMvc: MockMvc) {

    @Test
    fun `should return provinces with their cities`() {
        mockMvc.get("/api/v1/regions").andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(6) }
            jsonPath("\$[1].name") { value("Jawa Barat") }
            jsonPath("\$[1].cities[0].name") { value("Bandung") }
        }
    }

    @Test
    fun `should return cities of a province`() {
        mockMvc.get("/api/v1/regions/provinces/31/cities").andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(5) }
            jsonPath("\$[0].name") { value("Jakarta Barat") }
        }
    }

    @Test
    fun `should return 404 for unknown province`() {
        mockMvc.get("/api/v1/regions/provinces/999/cities").andExpect {
            status { isNotFound() }
            jsonPath("$.title") { value("Data tidak ditemukan") }
        }
    }
}
