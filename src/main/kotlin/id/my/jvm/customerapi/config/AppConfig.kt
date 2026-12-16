package id.my.jvm.customerapi.config

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Contact
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.info.License
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder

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

@Configuration
class AppConfig {

    /** Hanya modul crypto Spring Security yang dipakai (tanpa filter chain), khusus untuk hash password. */
    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

    @Bean
    fun openApi(): OpenAPI = OpenAPI().info(
        Info()
            .title("Customer Registration API")
            .version("v1")
            .description("Backend untuk aplikasi Android CustomerRegistration (Kotlin + Jetpack Compose)")
            .contact(Contact().name("hendisantika").url("https://s.id/hendisantika"))
            .license(License().name("MIT")),
    )
}
