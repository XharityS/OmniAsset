package ru.echosystems.omni.app.feature.equipment

import kotlin.coroutines.Continuation
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class EquipmentViewModelTest {
    @Test
    fun lateSuccessAndFailureCannotChangeCurrentResults() = runTest {
        val pending = mutableListOf<Continuation<EquipmentPage>>()
        val model = EquipmentViewModel(
            { _, _, _, _, _ -> suspendCoroutine { pending.add(it) } }, { emptyList() }, backgroundScope
        )
        model.load()
        runCurrent()
        model.selectCategory(2)
        runCurrent()
        model.onSearchChanged("latest")
        assertTrue(model.state.value.items.isEmpty())
        advanceTimeBy(350)
        runCurrent()
        assertEquals(3, pending.size)
        pending[2].resume(page(3))
        pending[0].resume(page(1))
        pending[1].resumeWithException(IllegalStateException())
        runCurrent()
        assertEquals(listOf(3L), model.state.value.items.map { it.id })
        assertNull(model.state.value.errorMessage)
    }

    @Test
    fun failedNewQueryClearsOldRowsAndRetriesWithSameFilters() = runTest {
        val offsets = mutableListOf<Long>()
        var fail = false
        val model = EquipmentViewModel(
            { _, offset, _, _, _ ->
                offsets += offset
                if (fail) error("offline")
                page(1, hasMore = true)
            }, { emptyList() }, backgroundScope
        )
        model.load()
        runCurrent()
        fail = true
        model.selectLocation(5)
        assertTrue(model.state.value.items.isEmpty())
        assertFalse(model.state.value.hasMore)
        runCurrent()
        assertNotNull(model.state.value.errorMessage)
        model.loadMore()
        fail = false
        model.load()
        runCurrent()
        assertEquals(listOf(0L, 0L, 0L), offsets)
        assertEquals(5L, model.state.value.locationId)
        assertNull(model.state.value.errorMessage)
    }

    @Test
    fun nextPageFailureKeepsRowsAndRetriesSameOffset() = runTest {
        val offsets = mutableListOf<Long>()
        val model = EquipmentViewModel(
            { _, offset, _, _, _ ->
                offsets += offset
                when (offsets.size) {
                    1 -> page(1, hasMore = true)
                    2 -> error("offline")
                    else -> page(2, offset = offset)
                }
            }, { emptyList() }, backgroundScope
        )
        model.load()
        runCurrent()
        model.loadMore()
        runCurrent()
        assertEquals(listOf(1L), model.state.value.items.map { it.id })
        assertNull(model.state.value.errorMessage)
        assertNotNull(model.state.value.loadMoreError)
        model.loadMore()
        runCurrent()
        assertEquals(listOf(0L, 1L, 1L), offsets)
        assertEquals(listOf(1L, 2L), model.state.value.items.map { it.id })
        assertNull(model.state.value.loadMoreError)
    }

    @Test
    fun reenteringListReloadsWithAllCurrentConditions() = runTest {
        val queries = mutableListOf<List<Any?>>()
        val model = EquipmentViewModel(
            { search, offset, category, location, status ->
                queries += listOf(search, offset, category, location, status)
                page(1)
            }, { emptyList() }, backgroundScope
        )
        model.onSearchChanged("asset")
        model.selectCategory(2L)
        model.selectLocation(3L)
        model.selectStatus(1L)
        runCurrent()
        model.load() // The list calls load again when it reenters composition.
        runCurrent()
        val expected = listOf<Any?>("asset", 0L, 2L, 3L, "assigned")
        assertEquals(listOf(expected, expected), queries)
    }

    private fun page(id: Long, offset: Long = 0, hasMore: Boolean = false) = EquipmentPage(
        listOf(EquipmentRow(id, "TEST-$id", modelName = "Model", manufacturerName = "Brand",
            categoryName = "Category", statusCode = "available", statusName = "Available")),
        limit = 1, offset = offset, hasMore = hasMore
    )
}
