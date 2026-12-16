package id.my.jvm.customerapi

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import

@SpringBootTest
@Import(TestcontainersConfiguration::class)
class CustomerApiApplicationTests {

    @Test
    fun contextLoads() {
    }
}
