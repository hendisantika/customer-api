package id.my.jvm.customerapi.customer.validation

import jakarta.validation.Constraint
import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext
import jakarta.validation.Payload
import java.time.Clock
import java.time.LocalDate
import java.time.Period
import kotlin.reflect.KClass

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

/** Usia minimal (dalam tahun) dihitung dari tanggal lahir. Null dianggap valid; gunakan @NotNull terpisah. */
@Target(AnnotationTarget.FIELD, AnnotationTarget.VALUE_PARAMETER)
@Retention(AnnotationRetention.RUNTIME)
@MustBeDocumented
@Constraint(validatedBy = [MinAgeValidator::class])
annotation class MinAge(
    val value: Int,
    val message: String = "Usia minimal {value} tahun",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
)

class MinAgeValidator(private val clock: Clock = Clock.systemDefaultZone()) : ConstraintValidator<MinAge, LocalDate> {
    private var minAge = 0

    override fun initialize(annotation: MinAge) {
        minAge = annotation.value
    }

    override fun isValid(value: LocalDate?, context: ConstraintValidatorContext): Boolean {
        if (value == null) return true
        val today = LocalDate.now(clock)
        return !value.isAfter(today) && Period.between(value, today).years >= minAge
    }
}

/** Minimal 8 karakter dan mengandung huruf serta angka (sama dengan aturan di aplikasi Android). */
@Target(AnnotationTarget.FIELD, AnnotationTarget.VALUE_PARAMETER)
@Retention(AnnotationRetention.RUNTIME)
@MustBeDocumented
@Constraint(validatedBy = [StrongPasswordValidator::class])
annotation class StrongPassword(
    val message: String = "Minimal 8 karakter, kombinasi huruf dan angka",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
)

class StrongPasswordValidator : ConstraintValidator<StrongPassword, String> {
    override fun isValid(value: String?, context: ConstraintValidatorContext): Boolean {
        if (value == null) return true
        return value.length in 8..72 && value.any(Char::isLetter) && value.any(Char::isDigit)
    }
}

/** Implementasikan pada request yang memiliki password + konfirmasi. */
interface PasswordConfirmable {
    val password: String?
    val confirmPassword: String?
}

/** Validasi level class: konfirmasi password harus sama. Error ditempelkan ke field "confirmPassword". */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@MustBeDocumented
@Constraint(validatedBy = [PasswordMatchesValidator::class])
annotation class PasswordMatches(
    val message: String = "Konfirmasi password tidak sama",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
)

class PasswordMatchesValidator : ConstraintValidator<PasswordMatches, PasswordConfirmable> {
    override fun isValid(value: PasswordConfirmable?, context: ConstraintValidatorContext): Boolean {
        if (value == null || value.password.isNullOrEmpty()) return true
        if (value.password == value.confirmPassword) return true
        context.disableDefaultConstraintViolation()
        context.buildConstraintViolationWithTemplate(context.defaultConstraintMessageTemplate)
            .addPropertyNode("confirmPassword")
            .addConstraintViolation()
        return false
    }
}
