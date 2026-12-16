package id.my.jvm.customerapi.common

import org.slf4j.LoggerFactory
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import tools.jackson.databind.DatabindException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.context.request.WebRequest
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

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
 * Semua error dikembalikan dalam format RFC 9457 (application/problem+json).
 * Error per field ada di properti "errors" dengan key = nama field request,
 * sehingga aplikasi Android bisa langsung menampilkannya di bawah input yang sesuai.
 */
@RestControllerAdvice
class GlobalExceptionHandler : ResponseEntityExceptionHandler() {

    private val log = LoggerFactory.getLogger(javaClass)

    override fun handleMethodArgumentNotValid(
        ex: MethodArgumentNotValidException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<Any>? {
        val errors = linkedMapOf<String, String>()
        ex.bindingResult.fieldErrors.forEach { errors.putIfAbsent(it.field, it.defaultMessage ?: "Tidak valid") }
        ex.bindingResult.globalErrors.forEach { errors.putIfAbsent(it.objectName, it.defaultMessage ?: "Tidak valid") }
        val body = problem(HttpStatus.BAD_REQUEST, "Validasi gagal", "Periksa kembali data yang dikirim", errors)
        return ResponseEntity.badRequest().body(body)
    }

    /** JSON tidak bisa dibaca, misalnya format tanggal salah atau nilai gender tidak dikenal. */
    override fun handleHttpMessageNotReadable(
        ex: HttpMessageNotReadableException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<Any>? {
        val field = generateSequence(ex as Throwable) { it.cause }
            .filterIsInstance<DatabindException>()
            .firstNotNullOfOrNull { e -> e.path.lastOrNull { it.propertyName != null }?.propertyName }
        val errors = field?.let {
            mapOf(
                it to when (it) {
                    "birthDate" -> "Format tanggal harus yyyy-MM-dd"
                    "gender" -> "Jenis kelamin harus MALE/FEMALE atau Laki-laki/Perempuan"
                    else -> "Format nilai tidak valid"
                },
            )
        }
        val body = problem(HttpStatus.BAD_REQUEST, "Format request tidak valid", "Body JSON tidak dapat dibaca", errors)
        return ResponseEntity.badRequest().body(body)
    }

    @ExceptionHandler(FieldValidationException::class)
    fun handleFieldValidation(ex: FieldValidationException): ProblemDetail =
        problem(HttpStatus.BAD_REQUEST, "Validasi gagal", "Periksa kembali data yang dikirim", ex.errors)

    @ExceptionHandler(DuplicateFieldException::class)
    fun handleDuplicate(ex: DuplicateFieldException): ProblemDetail =
        problem(HttpStatus.CONFLICT, "Data sudah terdaftar", "Beberapa data sudah dipakai customer lain", ex.errors)

    @ExceptionHandler(ResourceNotFoundException::class)
    fun handleNotFound(ex: ResourceNotFoundException): ProblemDetail =
        problem(HttpStatus.NOT_FOUND, "Data tidak ditemukan", ex.message)

    /** Fallback bila dua request bersamaan lolos cek duplikat lalu bentrok di unique constraint database. */
    @ExceptionHandler(DataIntegrityViolationException::class)
    fun handleIntegrity(ex: DataIntegrityViolationException): ProblemDetail {
        log.warn("Data integrity violation: {}", ex.mostSpecificCause.message)
        return problem(HttpStatus.CONFLICT, "Data sudah terdaftar", "Data bentrok dengan data yang sudah ada")
    }

    private fun problem(
        status: HttpStatus,
        title: String,
        detail: String?,
        errors: Map<String, String>? = null,
    ): ProblemDetail = ProblemDetail.forStatusAndDetail(status, detail).apply {
        this.title = title
        if (!errors.isNullOrEmpty()) setProperty("errors", errors)
    }
}
