package id.my.jvm.customerapi.customer

import id.my.jvm.customerapi.common.FieldValidationException
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort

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

/** Membangun [Pageable] dari query string dan menolak nilai yang tidak valid dengan 400, bukan 500. */
object CustomerPaging {

    const val DEFAULT_PAGE = 0
    const val DEFAULT_SIZE = 20
    const val MAX_SIZE = 100
    const val DEFAULT_SORT = "createdAt,desc"

    /** Nama di query string → properti entity. */
    val SORTABLE_FIELDS: Map<String, String> = linkedMapOf(
        "fullName" to "fullName",
        "email" to "email",
        "username" to "username",
        "birthDate" to "birthDate",
        "gender" to "gender",
        "status" to "status",
        "city" to "city.name",
        "province" to "city.province.name",
        "createdAt" to "createdAt",
        "updatedAt" to "updatedAt",
    )

    fun pageable(page: Int, size: Int, sort: List<String>?): Pageable {
        val errors = linkedMapOf<String, String>()
        if (page < 0) errors["page"] = "Minimal 0"
        if (size !in 1..MAX_SIZE) errors["size"] = "Harus antara 1 dan $MAX_SIZE"

        val orders = parseSort(sort.orEmpty().filter { it.isNotBlank() }.ifEmpty { listOf(DEFAULT_SORT) }, errors)
        if (errors.isNotEmpty()) throw FieldValidationException(errors)

        // Urutan stabil antar halaman meskipun nilai sort utama sama.
        val stable = if (orders.any { it.property == "id" }) orders else orders + Sort.Order.asc("id")
        return PageRequest.of(page, size, Sort.by(stable))
    }

    /**
     * Mendukung `sort=fullName,asc&sort=createdAt,desc` maupun `sort=fullName,asc,createdAt,desc`
     * (bentuk yang dikirim sebagian klien saat array digabung dengan koma).
     */
    private fun parseSort(values: List<String>, errors: MutableMap<String, String>): List<Sort.Order> {
        val tokens = values.flatMap { it.split(',') }.map { it.trim() }.filter { it.isNotEmpty() }
        val orders = mutableListOf<Sort.Order>()
        var i = 0
        while (i < tokens.size) {
            val field = tokens[i]
            val direction = tokens.getOrNull(i + 1)?.let { Sort.Direction.fromOptionalString(it).orElse(null) }
            val property = SORTABLE_FIELDS[field]
            if (property == null) {
                errors["sort"] = "Field '$field' tidak bisa dipakai untuk sort. Pilihan: ${SORTABLE_FIELDS.keys.joinToString()}"
                return emptyList()
            }
            orders += Sort.Order(direction ?: Sort.Direction.ASC, property)
            i += if (direction != null) 2 else 1
        }
        return orders
    }
}
