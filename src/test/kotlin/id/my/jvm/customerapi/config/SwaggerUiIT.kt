package id.my.jvm.customerapi.config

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
 * Time: 07.53
 */

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration::class)
class SwaggerUiIT(@Autowired private val mockMvc: MockMvc) {

    @Test
    fun `root redirects to swagger-ui`() {
        mockMvc.get("/").andExpect {
            status { is3xxRedirection() }
            redirectedUrl("/swagger-ui")
        }
    }

    @Test
    fun `swagger-ui redirects to its index page`() {
        mockMvc.get("/swagger-ui").andExpect {
            status { is3xxRedirection() }
            redirectedUrl("/swagger-ui/index.html")
        }
    }

    @Test
    fun `swagger-ui index page is served`() {
        mockMvc.get("/swagger-ui/index.html").andExpect {
            status { isOk() }
        }
    }

    @Test
    fun `openapi document is available`() {
        mockMvc.get("/v3/api-docs").andExpect {
            status { isOk() }
            jsonPath("$.info.title") { value("Customer Registration API") }
        }
    }
}
