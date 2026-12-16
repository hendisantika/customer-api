package id.my.jvm.customerapi.customer

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.domain.Specification
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import java.util.UUID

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

interface CustomerRepository : JpaRepository<Customer, UUID>, JpaSpecificationExecutor<Customer> {

    fun existsByNik(nik: String): Boolean
    fun existsByEmail(email: String): Boolean
    fun existsByPhone(phone: String): Boolean
    fun existsByUsername(username: String): Boolean

    fun existsByNikAndIdNot(nik: String, id: UUID): Boolean
    fun existsByEmailAndIdNot(email: String, id: UUID): Boolean
    fun existsByPhoneAndIdNot(phone: String, id: UUID): Boolean

    @EntityGraph(attributePaths = ["city", "city.province"])
    fun findWithCityById(id: UUID): Customer?

    /** List dinamis dari [CustomerSpecifications]; city & province di-fetch sekaligus (tanpa N+1). */
    @EntityGraph(attributePaths = ["city", "city.province"])
    override fun findAll(spec: Specification<Customer>, pageable: Pageable): Page<Customer>
}
