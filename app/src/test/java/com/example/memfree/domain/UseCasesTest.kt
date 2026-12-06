package com.example.memfree.domain

import com.example.memfree.domain.model.MediaItem
import com.example.memfree.domain.model.MediaType
import com.example.memfree.domain.usecase.CreateDeleteRequestUseCase
import com.example.memfree.domain.usecase.FindLargeMediaUseCase
import com.example.memfree.domain.usecase.FreeRamUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UseCasesTest {
    private fun item(n: Int) = MediaItem("content://m/$n", "f$n", n * 10L, MediaType.IMAGE)

    @Test fun `free ram reports gained bytes`() = runTest {
        val stats = FakeStats(1_000)
        val processes = FakeProcesses(stats, reclaim = 250)
        val result = FreeRamUseCase(processes, stats, settleMillis = 0)()
        assertEquals(1, processes.calls)
        assertEquals(250, result.gainedBytes)
    }

    @Test fun `free ram never reports negative gain`() = runTest {
        val stats = FakeStats(1_000)
        val result = FreeRamUseCase(FakeProcesses(stats, reclaim = -50), stats, settleMillis = 0)()
        assertEquals(0, result.gainedBytes)
    }

    @Test fun `find large media respects limit`() = runTest {
        val media = FakeMedia((1..5).map(::item))
        assertEquals(2, FindLargeMediaUseCase(media)(limit = 2).size)
    }

    @Test fun `delete request is null for empty selection`() {
        assertNull(CreateDeleteRequestUseCase(FakeMedia())(emptyList()))
    }

    @Test fun `delete request passes selected uris`() {
        val media = FakeMedia()
        CreateDeleteRequestUseCase(media)(listOf(item(1), item(2)))
        assertEquals(listOf("content://m/1", "content://m/2"), media.lastDeleted)
    }
}
