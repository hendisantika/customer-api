package id.my.jvm.customerapi.region

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table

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

@Entity
@Table(name = "provinces")
class Province(
    @Id
    val id: Long,

    @Column(nullable = false, unique = true, length = 100)
    val name: String,
)

@Entity
@Table(name = "cities")
class City(
    @Id
    val id: Long,

    @Column(nullable = false, length = 100)
    val name: String,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "province_id", nullable = false)
    val province: Province,
)
