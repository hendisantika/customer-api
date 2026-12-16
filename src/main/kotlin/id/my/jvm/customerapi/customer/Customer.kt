package id.my.jvm.customerapi.customer

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonValue
import id.my.jvm.customerapi.region.City
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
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

/**
 * Jenis kelamin. JSON menerima kode (MALE/FEMALE) maupun label yang dipakai aplikasi
 * Android ("Laki-laki"/"Perempuan"), dan selalu mengirim balik kode.
 */
enum class Gender(val label: String) {
    MALE("Laki-laki"),
    FEMALE("Perempuan");

    @JsonValue
    fun code(): String = name

    companion object {
        @JvmStatic
        @JsonCreator
        fun from(value: String): Gender =
            entries.firstOrNull { it.name.equals(value, true) || it.label.equals(value, true) }
                ?: throw IllegalArgumentException("Jenis kelamin tidak dikenal: $value")
    }
}

enum class CustomerStatus { PENDING_VERIFICATION, ACTIVE, INACTIVE }

@Entity
@Table(name = "customers")
class Customer(
    @Column(name = "full_name", nullable = false, length = 150)
    var fullName: String,

    @Column(nullable = false, unique = true, length = 16)
    var nik: String,

    @Column(name = "birth_place", nullable = false, length = 100)
    var birthPlace: String,

    @Column(name = "birth_date", nullable = false)
    var birthDate: LocalDate,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    var gender: Gender,

    @Column(nullable = false, unique = true, length = 150)
    var email: String,

    @Column(nullable = false, unique = true, length = 15)
    var phone: String,

    @Column(nullable = false, columnDefinition = "text")
    var address: String,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "city_id", nullable = false)
    var city: City,

    @Column(name = "postal_code", nullable = false, length = 5)
    var postalCode: String,

    @Column(nullable = false, unique = true, length = 20)
    val username: String,

    @Column(name = "password_hash", nullable = false, length = 100)
    var passwordHash: String,

    @Column(name = "subscribe_newsletter", nullable = false)
    var subscribeNewsletter: Boolean = false,

    @Column(name = "terms_accepted_at", nullable = false)
    val termsAcceptedAt: Instant = Instant.now(),

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    var status: CustomerStatus = CustomerStatus.PENDING_VERIFICATION,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant? = null

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant? = null
}
