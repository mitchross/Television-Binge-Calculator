package com.vanillax.televisionbingecalculator.app.kotlin.viewmodels

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.vanillax.televisionbingecalculator.app.kotlin.enum.SearchType
import com.vanillax.televisionbingecalculator.app.kotlin.network.TheMovieDBService
import com.vanillax.televisionbingecalculator.app.kotlin.viewmodels.LandingActivityViewModel.LandingAction
import io.reactivex.plugins.RxJavaPlugins
import io.reactivex.schedulers.Schedulers
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LandingActivityViewModelTest {
    @get:Rule val server = MockWebServer()
    @get:Rule val instantTaskRule = InstantTaskExecutorRule()

    @After
    fun reset() = RxJavaPlugins.reset()

    @Test
    fun searchAndNavigateWithoutPostingSearchHistory() {
        RxJavaPlugins.setIoSchedulerHandler { Schedulers.trampoline() }
        val service = TheMovieDBService.create(server.url("/").toString(), OkHttpClient())
        val vm = LandingActivityViewModel(service)
        vm.landingViewState.observeForever { }
        server.enqueue(MockResponse().setBody("""{"results":[{"id":1396,"original_name":"Breaking Bad"}]}"""))
        vm.onAction(LandingAction.Search("Breaking Bad"))
        assertEquals("/search/tv?query=Breaking%20Bad", server.takeRequest().path)
        val state = vm.landingViewState.value!!
        assertEquals(SearchType.TV, state.searchType)
        assertEquals(1396, state.showPosterListings.single().id)
        vm.onAction(LandingAction.NavigateToDetails(1396, "", "Breaking Bad"))
        assertEquals(LandingActivityViewModel.LandingEvent.ShowDetails(1396, "", "Breaking Bad", SearchType.TV),
            vm.landingViewState.value!!.landingEvent!!.value)
        assertEquals(1, server.requestCount)

        server.enqueue(MockResponse().setResponseCode(401))
        vm.onAction(LandingAction.MovieClicked)
        assertEquals("/search/movie?query=Breaking%20Bad", server.takeRequest().path)
        assertTrue(vm.landingViewState.value!!.searchFailed)
        assertTrue(vm.landingViewState.value!!.showPosterListings.isEmpty())
    }
}
