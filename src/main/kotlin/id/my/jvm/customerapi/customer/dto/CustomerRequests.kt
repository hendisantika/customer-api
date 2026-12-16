package id.my.jvm.customerapi.customer.dto

import id.my.jvm.customerapi.customer.Gender
import id.my.jvm.customerapi.customer.validation.MinAge
import id.my.jvm.customerapi.customer.validation.PasswordConfirmable
import id.my.jvm.customerapi.customer.validation.PasswordMatches
import id.my.jvm.customerapi.customer.validation.StrongPassword
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.AssertTrue
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.time.LocalDate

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

/*
 * Semua properti nullable agar field yang tidak dikirim menghasilkan pesan validasi yang rapi
 * (bukan error parsing JSON). Pesan error disamakan dengan aplikasi Android.
 */

@PasswordMatches
@Schema(description = "Data pendaftaran customer (gabungan 3 langkah form di aplikasi Android)")
data class RegisterCustomerRequest(
    // Langkah 1 - Data Pribadi
    @field:NotBlank(message = "Nama lengkap wajib diisi")
    @field:Size(min = 3, max = 150, message = "Nama minimal 3 karakter")
    @field:Schema(example = "Budi Santoso")
    val fullName: String? = null,

    @field:NotBlank(message = "NIK wajib diisi")
    @field:Pattern(regexp = "\\d{16}", message = "NIK harus 16 digit angka")
    @field:Schema(example = "3273010101900001")
    val nik: String? = null,

    @field:NotBlank(message = "Tempat lahir wajib diisi")
    @field:Size(max = 100, message = "Tempat lahir maksimal 100 karakter")
    @field:Schema(example = "Bandung")
    val birthPlace: String? = null,

    @field:NotNull(message = "Tanggal lahir wajib dipilih")
    @field:MinAge(17, message = "Usia minimal 17 tahun")
    @field:Schema(example = "1990-08-17")
    val birthDate: LocalDate? = null,

    @field:NotNull(message = "Pilih jenis kelamin")
    @field:Schema(description = "MALE/FEMALE, atau label Laki-laki/Perempuan", example = "MALE")
    val gender: Gender? = null,

    // Langkah 2 - Kontak & Alamat
    @field:NotBlank(message = "Email wajib diisi")
    @field:Email(message = "Format email tidak valid")
    @field:Size(max = 150, message = "Email maksimal 150 karakter")
    @field:Schema(example = "budi.santoso@email.com")
    val email: String? = null,

    @field:NotBlank(message = "Nomor HP wajib diisi")
    @field:Pattern(regexp = "08\\d{8,11}", message = "Nomor HP diawali 08, 10–13 digit")
    @field:Schema(example = "081234567890")
    val phone: String? = null,

    @field:NotBlank(message = "Alamat wajib diisi")
    @field:Size(max = 500, message = "Alamat maksimal 500 karakter")
    @field:Schema(example = "Jl. Merdeka No. 10, RT 02/RW 05")
    val address: String? = null,

    @field:NotBlank(message = "Pilih provinsi")
    @field:Schema(example = "Jawa Barat")
    val province: String? = null,

    @field:NotBlank(message = "Pilih kota/kabupaten")
    @field:Schema(example = "Bandung")
    val city: String? = null,

    @field:NotBlank(message = "Kode pos wajib diisi")
    @field:Pattern(regexp = "\\d{5}", message = "Kode pos harus 5 digit")
    @field:Schema(example = "40111")
    val postalCode: String? = null,

    // Langkah 3 - Akun
    @field:NotBlank(message = "Username wajib diisi")
    @field:Pattern(regexp = "[a-zA-Z0-9_.]{4,20}", message = "4–20 karakter: huruf, angka, titik, atau underscore")
    @field:Schema(example = "budi_s")
    val username: String? = null,

    @field:NotBlank(message = "Password wajib diisi")
    @field:StrongPassword
    @field:Schema(example = "Rahasia123!")
    override val password: String? = null,

    @field:NotBlank(message = "Konfirmasi password wajib diisi")
    @field:Schema(example = "Rahasia123!")
    override val confirmPassword: String? = null,

    @field:AssertTrue(message = "Anda harus menyetujui syarat & ketentuan")
    @field:Schema(example = "true")
    val agreeTerms: Boolean = false,

    @field:Schema(example = "false")
    val subscribeNewsletter: Boolean = false,
) : PasswordConfirmable

@Schema(description = "Perubahan data customer. Username dan password tidak bisa diubah lewat endpoint ini.")
data class UpdateCustomerRequest(
    @field:NotBlank(message = "Nama lengkap wajib diisi")
    @field:Size(min = 3, max = 150, message = "Nama minimal 3 karakter")
    val fullName: String? = null,

    @field:NotBlank(message = "NIK wajib diisi")
    @field:Pattern(regexp = "\\d{16}", message = "NIK harus 16 digit angka")
    val nik: String? = null,

    @field:NotBlank(message = "Tempat lahir wajib diisi")
    @field:Size(max = 100, message = "Tempat lahir maksimal 100 karakter")
    val birthPlace: String? = null,

    @field:NotNull(message = "Tanggal lahir wajib dipilih")
    @field:MinAge(17, message = "Usia minimal 17 tahun")
    val birthDate: LocalDate? = null,

    @field:NotNull(message = "Pilih jenis kelamin")
    val gender: Gender? = null,

    @field:NotBlank(message = "Email wajib diisi")
    @field:Email(message = "Format email tidak valid")
    @field:Size(max = 150, message = "Email maksimal 150 karakter")
    val email: String? = null,

    @field:NotBlank(message = "Nomor HP wajib diisi")
    @field:Pattern(regexp = "08\\d{8,11}", message = "Nomor HP diawali 08, 10–13 digit")
    val phone: String? = null,

    @field:NotBlank(message = "Alamat wajib diisi")
    @field:Size(max = 500, message = "Alamat maksimal 500 karakter")
    val address: String? = null,

    @field:NotBlank(message = "Pilih provinsi")
    val province: String? = null,

    @field:NotBlank(message = "Pilih kota/kabupaten")
    val city: String? = null,

    @field:NotBlank(message = "Kode pos wajib diisi")
    @field:Pattern(regexp = "\\d{5}", message = "Kode pos harus 5 digit")
    val postalCode: String? = null,

    val subscribeNewsletter: Boolean = false,
)
