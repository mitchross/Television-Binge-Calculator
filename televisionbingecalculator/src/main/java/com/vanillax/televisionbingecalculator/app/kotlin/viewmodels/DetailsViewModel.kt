package com.vanillax.televisionbingecalculator.app.kotlin.viewmodels

import androidx.databinding.ObservableField
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.vanillax.televisionbingecalculator.app.R
import com.vanillax.televisionbingecalculator.app.kotlin.enum.SearchType
import com.vanillax.televisionbingecalculator.app.kotlin.network.TheMovieDBService
import com.vanillax.televisionbingecalculator.app.kotlin.network.response.CastResponse
import com.vanillax.televisionbingecalculator.app.kotlin.utils.CalculatorUtils
import com.vanillax.televisionbingecalculator.app.util.bindingadapter.BindingTextHelper
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.schedulers.Schedulers

class DetailsViewModel(
    private val service: TheMovieDBService,
    private val id: Int,
    private val type: SearchType,
    val showTitle: String,
    val thumbnailUrl: String
) : ViewModel() {
    private val requests = CompositeDisposable()
    val details = MutableLiveData<DetailsItemViewModel>()
    val cast = MutableLiveData<CastResponse>()
    val providers = MutableLiveData<List<String>>()
    val isLoading = ObservableField(false)
    val isMovie = type == SearchType.MOVIE
    val posterUrl = ObservableField(thumbnailUrl)
    val category = ObservableField<String>()
    val year = ObservableField<String>()
    val showDescription = ObservableField<String>()
    val totalBingeTimeString = ObservableField<BindingTextHelper>()
    val runtimeString = ObservableField<BindingTextHelper>()
    val episodesCountString = ObservableField<BindingTextHelper>()
    var selectedSeason = 0
        private set

    init {
        load()
    }

    fun load() {
        requests.clear()
        isLoading.set(true)
        requests.add(service.loadDetails(type, id)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({ result ->
                val show = result.show
                posterUrl.set(CalculatorUtils.getShowPosterThumbnail(show.imageUrl, true).ifEmpty { thumbnailUrl })
                category.set(show.genres?.firstOrNull()?.name.orEmpty())
                val date = if (isMovie) show.movie_release_date else show.firstAirDate
                year.set(date?.take(4).orEmpty())
                showDescription.set(show.episodeDescription.orEmpty())
                if (selectedSeason !in result.seasons) selectedSeason = 0
                details.value = result
                selectSeason(selectedSeason)
                isLoading.set(false)
            }, {
                episodesCountString.set(null)
                runtimeString.set(null)
                totalBingeTimeString.set(BindingTextHelper(R.string.details_failed))
                isLoading.set(false)
            }))

        requests.add(service.credits(type.toString(), id)
            .subscribeOn(Schedulers.io())
            .onErrorReturnItem(CastResponse())
            .subscribe { result -> cast.postValue(result) })
        requests.add(service.providers(type.toString(), id)
            .subscribeOn(Schedulers.io())
            .map { it.usSubscriptions() }
            .onErrorReturnItem(emptyList())
            .subscribe { names -> providers.postValue(names) })
    }

    fun selectSeason(number: Int) {
        val result = details.value ?: return
        selectedSeason = if (number in result.seasons) number else 0
        val total = result.seasons[selectedSeason] ?: result.total
        totalBingeTimeString.set(when {
            total.minutes == 0 -> BindingTextHelper(R.string.runtime_unavailable)
            total.incomplete -> BindingTextHelper(R.string.partial_time, total.duration)
            else -> BindingTextHelper(R.string.estimated_binge_time, total.duration)
        })
        episodesCountString.set(total.average?.let { BindingTextHelper(R.string.episode_count, total.knownEpisodes) })
        runtimeString.set(total.average?.let { BindingTextHelper(R.string.runtime, it) })
    }

    override fun onCleared() = requests.dispose()
}
