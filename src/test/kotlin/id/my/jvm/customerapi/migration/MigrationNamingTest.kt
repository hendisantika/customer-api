package id.my.jvm.customerapi.migration

import org.junit.jupiter.api.Test
import org.springframework.core.io.support.PathMatchingResourcePatternResolver
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Created by IntelliJ IDEA.
 * Project : customer-api
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 16/12/26
 * Time: 07.43
 */

/**
 * Menjaga konvensi nama migrasi Flyway: V<x>_<DDMMYYYY>_<HHMM>__<description>.sql
 * Contoh: V1_16122026_0654__create_region_and_customer_tables.sql
 */
class MigrationNamingTest {

    private val pattern = Regex("""^V(\d+)_(\d{8})_(\d{4})__([a-z0-9]+(?:_[a-z0-9]+)*)\.sql$""")

    private val timestampFormat = DateTimeFormatter.ofPattern("ddMMuuuuHHmm").withResolverStyle(ResolverStyle.STRICT)

    private val migrations: List<String> =
        PathMatchingResourcePatternResolver()
            .getResources("classpath:db/migration/*")
            .mapNotNull { it.filename }
            .sorted()

    @Test
    fun `migration folder is not empty`() {
        assertTrue(migrations.isNotEmpty(), "Tidak ada file di db/migration")
    }

    @Test
    fun `every migration follows Vx_DDMMYYYY_HHMM__description sql`() {
        val invalid = migrations.filterNot { pattern.matches(it) }
        assertTrue(
            invalid.isEmpty(),
            "Nama migrasi harus V<x>_<DDMMYYYY>_<HHMM>__<description>.sql (huruf kecil, pisah dengan _): $invalid",
        )
    }

    @Test
    fun `date and time in migration name are valid`() {
        migrations.mapNotNull { pattern.matchEntire(it) }.forEach { match ->
            val (_, date, time) = match.destructured
            runCatching { LocalDateTime.parse(date + time, timestampFormat) }
                .onFailure { fail("Tanggal/jam tidak valid pada ${match.value}: $date $time") }
        }
    }

    @Test
    fun `versions are unique and sequential starting from 1`() {
        val versions = migrations.mapNotNull { pattern.matchEntire(it)?.groupValues?.get(1)?.toInt() }.sorted()
        assertEquals((1..versions.size).toList(), versions, "Nomor versi harus unik dan berurutan mulai dari V1")
    }
}
