package id.my.jvm.customerapi.customer

import id.my.jvm.customerapi.common.PageResponse
import id.my.jvm.customerapi.customer.dto.AvailabilityResponse
import id.my.jvm.customerapi.customer.dto.CustomerResponse
import id.my.jvm.customerapi.customer.dto.RegisterCustomerRequest
import id.my.jvm.customerapi.customer.dto.UpdateCustomerRequest
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.support.ServletUriComponentsBuilder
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

@RestController
@RequestMapping("/api/v1/customers")
@Tag(name = "Customer", description = "Pendaftaran dan pengelolaan data customer")
class CustomerController(private val customerService: CustomerService) {

    @PostMapping
    @Operation(summary = "Daftarkan customer baru")
    @ApiResponse(responseCode = "201", description = "Customer berhasil terdaftar")
    @ApiResponse(responseCode = "400", description = "Validasi gagal, detail per field di properti errors")
    @ApiResponse(responseCode = "409", description = "NIK/email/HP/username sudah terdaftar")
    fun register(@Valid @RequestBody request: RegisterCustomerRequest): ResponseEntity<CustomerResponse> {
        val created = customerService.register(request)
        val location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id).toUri()
        return ResponseEntity.created(location).body(created)
    }

    @GetMapping("/availability")
    @Operation(summary = "Cek apakah username/email/NIK/HP masih tersedia (untuk validasi realtime di form)")
    fun availability(
        @RequestParam(required = false) username: String?,
        @RequestParam(required = false) email: String?,
        @RequestParam(required = false) nik: String?,
        @RequestParam(required = false) phone: String?,
    ): AvailabilityResponse = customerService.checkAvailability(username, email, nik, phone)

    @GetMapping
    @Operation(summary = "Daftar customer dengan paging & pencarian")
    fun findAll(
        @Parameter(description = "Cari berdasarkan nama, email, username, atau nomor HP")
        @RequestParam(required = false) q: String?,
        @PageableDefault(size = 20, sort = ["createdAt"], direction = Sort.Direction.DESC) pageable: Pageable,
    ): PageResponse<CustomerResponse> = customerService.findAll(q, pageable)

    @GetMapping("/{id}")
    @Operation(summary = "Detail customer")
    fun findById(@PathVariable id: UUID): CustomerResponse = customerService.findById(id)

    @PutMapping("/{id}")
    @Operation(summary = "Ubah data customer")
    fun update(@PathVariable id: UUID, @Valid @RequestBody request: UpdateCustomerRequest): CustomerResponse =
        customerService.update(id, request)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Hapus customer")
    fun delete(@PathVariable id: UUID) = customerService.delete(id)
}
