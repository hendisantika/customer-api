package id.my.jvm.customerapi.customer.dto

import id.my.jvm.customerapi.customer.Customer
import id.my.jvm.customerapi.customer.CustomerStatus
import id.my.jvm.customerapi.customer.Gender
import java.time.Instant
import java.time.LocalDate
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

/** Data customer yang aman dikirim ke client: tanpa password, NIK disamarkan. */
data class CustomerResponse(
    val id: UUID,
    val fullName: String,
    val nik: String,
    val birthPlace: String,
    val birthDate: LocalDate,
    val gender: Gender,
    val genderLabel: String,
    val email: String,
    val phone: String,
    val address: String,
    val province: String,
    val city: String,
    val postalCode: String,
    val username: String,
    val subscribeNewsletter: Boolean,
    val status: CustomerStatus,
    val createdAt: Instant?,
    val updatedAt: Instant?,
)

/** true = masih bisa dipakai. Hanya field yang dikirim pada query yang muncul. */
data class AvailabilityResponse(
    val username: Boolean? = null,
    val email: Boolean? = null,
    val nik: Boolean? = null,
    val phone: Boolean? = null,
)

/** 3273010101900001 -> 3273********0001 */
fun maskNik(nik: String): String =
    if (nik.length == 16) nik.take(4) + "*".repeat(8) + nik.takeLast(4) else nik

fun Customer.toResponse() = CustomerResponse(
    id = requireNotNull(id),
    fullName = fullName,
    nik = maskNik(nik),
    birthPlace = birthPlace,
    birthDate = birthDate,
    gender = gender,
    genderLabel = gender.label,
    email = email,
    phone = phone,
    address = address,
    province = city.province.name,
    city = city.name,
    postalCode = postalCode,
    username = username,
    subscribeNewsletter = subscribeNewsletter,
    status = status,
    createdAt = createdAt,
    updatedAt = updatedAt,
)
