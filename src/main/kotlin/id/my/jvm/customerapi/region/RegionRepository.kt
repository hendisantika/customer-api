package id.my.jvm.customerapi.region

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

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

interface ProvinceRepository : JpaRepository<Province, Long> {
    fun findAllByOrderByIdAsc(): List<Province>
}

interface CityRepository : JpaRepository<City, Long> {

    fun findAllByProvinceIdOrderByNameAsc(provinceId: Long): List<City>

    @Query("select c from City c join fetch c.province order by c.province.id, c.name")
    fun findAllWithProvince(): List<City>

    @Query(
        """
        select c from City c join fetch c.province p
        where lower(c.name) = lower(:city) and lower(p.name) = lower(:province)
        """,
    )
    fun findByNameAndProvinceName(city: String, province: String): City?
}
