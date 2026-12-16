package id.my.jvm.customerapi.region

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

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

@RestController
@RequestMapping("/api/v1/regions")
@Tag(name = "Wilayah", description = "Data Provinsi & Kota untuk dropdown form pendaftaran")
class RegionController(private val regionService: RegionService) {

    @GetMapping
    @Operation(summary = "Semua provinsi beserta kotanya")
    fun findAll(): List<ProvinceWithCitiesResponse> = regionService.findAllGrouped()

    @GetMapping("/provinces")
    @Operation(summary = "Daftar provinsi")
    fun provinces(): List<ProvinceResponse> = regionService.findAllProvinces()

    @GetMapping("/provinces/{provinceId}/cities")
    @Operation(summary = "Daftar kota/kabupaten pada provinsi tertentu")
    fun cities(@PathVariable provinceId: Long): List<CityResponse> = regionService.findCities(provinceId)
}
