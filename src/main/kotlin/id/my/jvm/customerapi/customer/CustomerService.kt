package id.my.jvm.customerapi.customer

import id.my.jvm.customerapi.common.DuplicateFieldException
import id.my.jvm.customerapi.common.FieldValidationException
import id.my.jvm.customerapi.common.PageResponse
import id.my.jvm.customerapi.common.ResourceNotFoundException
import id.my.jvm.customerapi.customer.dto.AvailabilityResponse
import id.my.jvm.customerapi.customer.dto.CustomerResponse
import id.my.jvm.customerapi.customer.dto.RegisterCustomerRequest
import id.my.jvm.customerapi.customer.dto.UpdateCustomerRequest
import id.my.jvm.customerapi.customer.dto.toResponse
import id.my.jvm.customerapi.region.City
import id.my.jvm.customerapi.region.CityRepository
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Pageable
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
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

@Service
@Transactional(readOnly = true)
class CustomerService(
    private val customerRepository: CustomerRepository,
    private val cityRepository: CityRepository,
    private val passwordEncoder: PasswordEncoder,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Transactional
    fun register(request: RegisterCustomerRequest): CustomerResponse {
        // Setelah @Valid lolos, field wajib dijamin tidak null.
        val email = request.email!!.normalizeEmail()
        val username = request.username!!.trim().lowercase()
        val nik = request.nik!!
        val phone = request.phone!!

        val duplicates = buildMap {
            if (customerRepository.existsByNik(nik)) put("nik", "NIK sudah terdaftar")
            if (customerRepository.existsByEmail(email)) put("email", "Email sudah terdaftar")
            if (customerRepository.existsByPhone(phone)) put("phone", "Nomor HP sudah terdaftar")
            if (customerRepository.existsByUsername(username)) put("username", "Username sudah dipakai")
        }
        if (duplicates.isNotEmpty()) throw DuplicateFieldException(duplicates)

        val customer = Customer(
            fullName = request.fullName!!.trim(),
            nik = nik,
            birthPlace = request.birthPlace!!.trim(),
            birthDate = request.birthDate!!,
            gender = request.gender!!,
            email = email,
            phone = phone,
            address = request.address!!.trim(),
            city = resolveCity(request.province!!, request.city!!),
            postalCode = request.postalCode!!,
            username = username,
            passwordHash = passwordEncoder.encode(request.password!!)!!,
            subscribeNewsletter = request.subscribeNewsletter,
        )
        val saved = customerRepository.saveAndFlush(customer)
        log.info("Customer baru terdaftar: id={}, username={}", saved.id, saved.username)
        return saved.toResponse()
    }

    fun findAll(q: String?, pageable: Pageable): PageResponse<CustomerResponse> {
        val keyword = q?.trim().orEmpty()
        val page = if (keyword.isEmpty()) customerRepository.findAllBy(pageable) else customerRepository.search(keyword, pageable)
        return PageResponse.of(page.map { it.toResponse() })
    }

    fun findById(id: UUID): CustomerResponse = getCustomer(id).toResponse()

    @Transactional
    fun update(id: UUID, request: UpdateCustomerRequest): CustomerResponse {
        val customer = getCustomer(id)
        val email = request.email!!.normalizeEmail()
        val nik = request.nik!!
        val phone = request.phone!!

        val duplicates = buildMap {
            if (customerRepository.existsByNikAndIdNot(nik, id)) put("nik", "NIK sudah terdaftar")
            if (customerRepository.existsByEmailAndIdNot(email, id)) put("email", "Email sudah terdaftar")
            if (customerRepository.existsByPhoneAndIdNot(phone, id)) put("phone", "Nomor HP sudah terdaftar")
        }
        if (duplicates.isNotEmpty()) throw DuplicateFieldException(duplicates)

        customer.apply {
            fullName = request.fullName!!.trim()
            this.nik = nik
            birthPlace = request.birthPlace!!.trim()
            birthDate = request.birthDate!!
            gender = request.gender!!
            this.email = email
            this.phone = phone
            address = request.address!!.trim()
            city = resolveCity(request.province!!, request.city!!)
            postalCode = request.postalCode!!
            subscribeNewsletter = request.subscribeNewsletter
        }
        return customerRepository.saveAndFlush(customer).toResponse()
    }

    @Transactional
    fun delete(id: UUID) {
        if (!customerRepository.existsById(id)) throw notFound(id)
        customerRepository.deleteById(id)
    }

    fun checkAvailability(username: String?, email: String?, nik: String?, phone: String?) = AvailabilityResponse(
        username = username?.let { !customerRepository.existsByUsername(it.trim().lowercase()) },
        email = email?.let { !customerRepository.existsByEmail(it.normalizeEmail()) },
        nik = nik?.let { !customerRepository.existsByNik(it.trim()) },
        phone = phone?.let { !customerRepository.existsByPhone(it.trim()) },
    )

    private fun getCustomer(id: UUID): Customer =
        customerRepository.findWithCityById(id) ?: throw notFound(id)

    private fun resolveCity(province: String, city: String): City =
        cityRepository.findByNameAndProvinceName(city.trim(), province.trim())
            ?: throw FieldValidationException(mapOf("city" to "Kota/kabupaten tidak ditemukan di provinsi $province"))

    private fun notFound(id: UUID) = ResourceNotFoundException("Customer dengan id $id tidak ditemukan")

    private fun String.normalizeEmail() = trim().lowercase()
}
