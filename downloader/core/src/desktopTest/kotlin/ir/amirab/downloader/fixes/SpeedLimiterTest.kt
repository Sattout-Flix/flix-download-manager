package ir.amirab.downloader.fixes

import ir.amirab.downloader.utils.speedlimiter.OkioCustomizedThrottler
import okio.Buffer
import okio.ForwardingSource
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.time.measureTime

class SpeedLimiterTest {
    @Test
    fun shortReadsDoNotLowerTheSpeed() {
        val data = Buffer().write(ByteArray(1024 * 1024))
        // like a network socket, it gives much less than what is asked
        val slowSocket = object : ForwardingSource(data) {
            override fun read(sink: Buffer, byteCount: Long): Long {
                return super.read(sink, minOf(byteCount, 1024L))
            }
        }
        val throttler = OkioCustomizedThrottler()
        throttler.bytesPerSecond(1024L * 1024)
        val source = throttler.source(slowSocket)
        val sink = Buffer()
        val time = measureTime {
            while (source.read(sink, 8192) != -1L) {
                sink.clear()
            }
        }
        // 1 MB at 1 MB/s with a 256 KB burst is about 0.75 s
        assertTrue(time.inWholeMilliseconds < 2_000, "took $time")
        assertTrue(time.inWholeMilliseconds > 400, "the limit is not applied, took $time")
    }
}
