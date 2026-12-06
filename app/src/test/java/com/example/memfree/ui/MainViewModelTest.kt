package com.example.memfree.ui

import com.example.memfree.domain.FakeMedia
import com.example.memfree.domain.FakeProcesses
import com.example.memfree.domain.FakeStats
import com.example.memfree.domain.model.MediaItem
import com.example.memfree.domain.model.MediaType
import com.example.memfree.domain.repository.CacheRepository
import com.example.memfree.domain.usecase.*
import com.example.memfree.ui.main.MainEvent
import com.example.memfree.ui.main.MainViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {
    private val items = (1..3).map { MediaItem("content://m/$it", "f$it", it * 10L, MediaType.VIDEO) }
    private val stats = FakeStats()
    private val media = FakeMedia(items)
    private val cache = object : CacheRepository { override suspend fun clearOwnCache() = 123L }

    private fun vm() = MainViewModel(
        GetDeviceStatsUseCase(stats),
        FreeRamUseCase(FakeProcesses(stats, 100), stats, settleMillis = 0),
        ClearCacheUseCase(cache),
        FindLargeMediaUseCase(media),
        CreateDeleteRequestUseCase(media),
    )

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun `loading media fills state and clears selection`() {
        val vm = vm()
        vm.onLoadLargeMedia()
        assertEquals(items, vm.state.value.media)
        assertTrue(vm.state.value.selected.isEmpty())
    }

    @Test fun `toggle selects then deselects`() {
        val vm = vm().also { it.onLoadLargeMedia() }
        vm.onToggleSelection(items[0])
        assertEquals(setOf(items[0].uri), vm.state.value.selected)
        vm.onToggleSelection(items[0])
        assertTrue(vm.state.value.selected.isEmpty())
    }

    @Test fun `clear cache emits freed bytes`() = runTest {
        val vm = vm()
        vm.onClearCache()
        assertEquals(MainEvent.CacheCleared(123), vm.events.first())
    }

    @Test fun `delete with selection emits confirm`() = runTest {
        val vm = vm().also { it.onLoadLargeMedia() }
        vm.onToggleSelection(items[1])
        vm.onDeleteSelected()
        assertTrue(vm.events.first() is MainEvent.ConfirmDelete)
        assertEquals(listOf(items[1].uri), media.lastDeleted)
    }

    @Test fun `delete without selection reports unsupported`() = runTest {
        val vm = vm()
        vm.onDeleteSelected()
        assertEquals(MainEvent.DeleteUnsupported, vm.events.first())
    }
}
