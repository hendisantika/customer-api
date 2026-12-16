package id.my.jvm.customerapi.common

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

/** Resource tidak ditemukan (HTTP 404). */
class ResourceNotFoundException(message: String) : RuntimeException(message)

/** Data unik sudah dipakai, misalnya email atau NIK (HTTP 409). Key map = nama field pada request. */
class DuplicateFieldException(val errors: Map<String, String>) :
    RuntimeException("Data sudah terdaftar: ${errors.keys.joinToString()}")

/** Validasi bisnis yang butuh data dari database, misalnya kota tidak sesuai provinsi (HTTP 400). */
class FieldValidationException(val errors: Map<String, String>) :
    RuntimeException("Validasi gagal: ${errors.keys.joinToString()}")
