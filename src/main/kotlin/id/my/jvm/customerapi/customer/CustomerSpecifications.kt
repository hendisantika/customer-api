package id.my.jvm.customerapi.customer

import org.springframework.data.jpa.domain.Specification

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

/** Kriteria pencarian customer. Semua opsional; yang terisi digabung dengan AND. */
data class CustomerFilter(
    val q: String? = null,
    val gender: Gender? = null,
    val status: CustomerStatus? = null,
    val province: String? = null,
    val city: String? = null,
    val subscribeNewsletter: Boolean? = null,
)

/** Query dinamis: setiap kriteria yang terisi menjadi satu predicate. */
object CustomerSpecifications {

    fun matches(filter: CustomerFilter): Specification<Customer> =
        listOfNotNull(
            filter.q.clean()?.let(::keyword),
            filter.gender?.let { gender -> Specification<Customer> { root, _, cb -> cb.equal(root.get<Gender>("gender"), gender) } },
            filter.status?.let { status -> Specification<Customer> { root, _, cb -> cb.equal(root.get<CustomerStatus>("status"), status) } },
            filter.province.clean()?.let(::province),
            filter.city.clean()?.let(::city),
            filter.subscribeNewsletter?.let { value ->
                Specification<Customer> { root, _, cb -> cb.equal(root.get<Boolean>("subscribeNewsletter"), value) }
            },
        ).fold(Specification.unrestricted()) { acc, spec -> acc.and(spec) }

    /** Nama, email, username (tidak peka huruf besar/kecil) atau nomor HP mengandung kata kunci. */
    private fun keyword(q: String) = Specification<Customer> { root, _, cb ->
        val pattern = "%${q.lowercase().escapeLike()}%"
        cb.or(
            cb.like(cb.lower(root.get("fullName")), pattern, '\\'),
            cb.like(cb.lower(root.get("email")), pattern, '\\'),
            cb.like(cb.lower(root.get("username")), pattern, '\\'),
            cb.like(root.get("phone"), pattern, '\\'),
        )
    }

    private fun province(name: String) = Specification<Customer> { root, _, cb ->
        cb.equal(cb.lower(root.get<Any>("city").get<Any>("province").get("name")), name.lowercase())
    }

    private fun city(name: String) = Specification<Customer> { root, _, cb ->
        cb.equal(cb.lower(root.get<Any>("city").get("name")), name.lowercase())
    }

    private fun String?.clean(): String? = this?.trim()?.takeIf { it.isNotEmpty() }

    /** Karakter % dan _ dari input diperlakukan sebagai teks biasa, bukan wildcard. */
    private fun String.escapeLike(): String = replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
}
