package id.my.jvm.customerapi.region

import id.my.jvm.customerapi.common.ResourceNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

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

@Service
@Transactional(readOnly = true)
class RegionService(
    private val provinceRepository: ProvinceRepository,
    private val cityRepository: CityRepository,
) {

    fun findAllProvinces(): List<ProvinceResponse> =
        provinceRepository.findAllByOrderByIdAsc().map { ProvinceResponse(it.id, it.name) }

    fun findCities(provinceId: Long): List<CityResponse> {
        if (!provinceRepository.existsById(provinceId)) {
            throw ResourceNotFoundException("Provinsi dengan id $provinceId tidak ditemukan")
        }
        return cityRepository.findAllByProvinceIdOrderByNameAsc(provinceId).map { it.toResponse() }
    }

    fun findAllGrouped(): List<ProvinceWithCitiesResponse> {
        val citiesByProvince = cityRepository.findAllWithProvince().groupBy { it.province.id }
        return provinceRepository.findAllByOrderByIdAsc().map { p ->
            ProvinceWithCitiesResponse(p.id, p.name, citiesByProvince[p.id].orEmpty().map { it.toResponse() })
        }
    }

    private fun City.toResponse() = CityResponse(id, name, province.id)
}
