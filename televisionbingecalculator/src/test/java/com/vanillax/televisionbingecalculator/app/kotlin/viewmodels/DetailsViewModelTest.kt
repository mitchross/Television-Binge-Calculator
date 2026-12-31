package com.vanillax.televisionbingecalculator.app.kotlin.viewmodels

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.vanillax.televisionbingecalculator.app.R
import com.vanillax.televisionbingecalculator.app.kotlin.enum.SearchType
import com.vanillax.televisionbingecalculator.app.kotlin.network.TheMovieDBService
import com.vanillax.televisionbingecalculator.app.kotlin.utils.RuntimeTotal
import io.reactivex.android.plugins.RxAndroidPlugins
import io.reactivex.plugins.RxJavaPlugins
import io.reactivex.schedulers.Schedulers
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class DetailsViewModelTest {
    @get:Rule val server = MockWebServer()
    @get:Rule val instantTaskRule = InstantTaskExecutorRule()
    private val responses = mutableMapOf<String, String>()

    @Before
    fun setup() {
        RxJavaPlugins.setIoSchedulerHandler { Schedulers.trampoline() }
        RxAndroidPlugins.setInitMainThreadSchedulerHandler { Schedulers.trampoline() }
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val json = responses[request.path] ?: return MockResponse().setResponseCode(404)
                return MockResponse().setBody(json)
            }
        }
    }

    @After
    fun reset() {
        RxAndroidPlugins.reset()
        RxJavaPlugins.reset()
    }

    private fun open(type: SearchType = SearchType.TV): DetailsViewModel {
        val service = TheMovieDBService.create(server.url("/3/").toString(), OkHttpClient())
        return DetailsViewModel(service, 1396, type, "Title", "")
    }

    @Test
    fun breakingBadWithEmptySeriesRuntimeAnd404ForBothOptionalRequests() {
        val seasons = listOf(
            listOf(59, 49, 49, 49, 49, 49, 48),
            listOf(48, 48, 47, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48),
            List(13) { 48 },
            listOf(48, 46, 47, 46, 48, 48, 48, 48, 48, 48, 47, 46, 51),
            listOf(43, 48, 48, 48, 49, 48, 48, 48, 48, 48, 48, 48, 47, 48, 54, 56)
        )
        val metadata = seasons.mapIndexed { index, minutes ->
            val number = index + 1
            val rows = minutes.joinToString { """{"runtime":$it}""" }
            responses["/3/tv/1396/season/$number"] = """{"episodes":[$rows]}"""
            """{"season_number":$number,"episode_count":${minutes.size}}"""
        }.joinToString()
        responses["/3/tv/1396"] = """{"episode_run_time":[],"seasons":[{"season_number":0},$metadata]}"""
        val vm = open()
        assertEquals(8, server.requestCount)
        assertTrue(vm.providers.value!!.isEmpty())
        assertEquals(RuntimeTotal(2995, 62, false), vm.details.value!!.total)
        assertEquals(48, vm.details.value!!.total.average)
        vm.selectSeason(1)
        assertEquals("0d 5h 52m", vm.totalBingeTimeString.get()!!.stringArgs.single())
        vm.selectSeason(0)
        assertEquals("2d 1h 55m", vm.totalBingeTimeString.get()!!.stringArgs.single())
        assertEquals(8, server.requestCount)
    }

    @Test
    fun missingSeasonsAndUnknownRuntimesClearPreviousSelection() {
        responses["/3/tv/1396"] = """{"seasons":[{"season_number":1},{"season_number":3},
            {"season_number":4},{"season_number":5}]}"""
        responses["/3/tv/1396/season/1"] = """{"episodes":[{"runtime":45},{"runtime":0}]}"""
        responses["/3/tv/1396/season/3"] = """{"episodes":[{"runtime":null}]}"""
        responses["/3/tv/1396/season/4"] = """{"episodes":[]}"""
        val vm = open()
        assertEquals(RuntimeTotal(45, 1, true), vm.details.value!!.total)
        assertEquals(R.string.partial_time, vm.totalBingeTimeString.get()!!.stringResId)
        for (number in 3..5) {
            vm.selectSeason(1)
            assertEquals(45, vm.runtimeString.get()!!.stringArgs.single())
            vm.selectSeason(number)
            assertEquals(R.string.runtime_unavailable, vm.totalBingeTimeString.get()!!.stringResId)
            assertNull(vm.runtimeString.get())
            assertNull(vm.episodesCountString.get())
        }
    }

    @Test
    fun moviesUseRuntimeAndOnlyUSSubscriptionProviders() {
        responses["/3/movie/1396"] = """{"runtime":148,"release_date":"2010-07-16","genres":[]}"""
        responses["/3/movie/1396/watch/providers"] = """{"results":{
            "US":{"flatrate":[{"provider_name":"A"},{"provider_name":"A"}],"buy":[{"provider_name":"B"}]},
            "CA":{"flatrate":[{"provider_name":"C"}]}}}"""
        val vm = open(SearchType.MOVIE)
        assertEquals(3, server.requestCount)
        assertEquals(listOf("A"), vm.providers.value)
        assertEquals("2010", vm.year.get())
        assertEquals("0d 2h 28m", vm.totalBingeTimeString.get()!!.stringArgs.single())
    }

    @Test
    fun failedDetailsCanBeRetried() {
        val vm = open(SearchType.MOVIE)
        assertEquals(R.string.details_failed, vm.totalBingeTimeString.get()!!.stringResId)
        assertEquals(false, vm.isLoading.get())
        responses["/3/movie/1396"] = """{"runtime":100}"""
        vm.load()
        assertEquals("0d 1h 40m", vm.totalBingeTimeString.get()!!.stringArgs.single())
    }
}
