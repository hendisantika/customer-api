package id.my.jvm.customerapi.config

import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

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

@Configuration
class WebConfig : WebMvcConfigurer {

    /** Halaman root diarahkan ke dokumentasi API agar langsung terlihat saat base URL dibuka. */
    override fun addViewControllers(registry: ViewControllerRegistry) {
        registry.addRedirectViewController("/", SWAGGER_UI_PATH)
    }

    companion object {
        const val SWAGGER_UI_PATH = "/swagger-ui"
    }
}
