package id.my.jvm.customerapi.region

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

data class ProvinceResponse(val id: Long, val name: String)

data class CityResponse(val id: Long, val name: String, val provinceId: Long)

/** Provinsi beserta daftar kotanya; cukup satu request untuk mengisi dropdown Provinsi -> Kota di aplikasi. */
data class ProvinceWithCitiesResponse(val id: Long, val name: String, val cities: List<CityResponse>)
