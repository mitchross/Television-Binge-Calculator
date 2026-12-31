package com.vanillax.televisionbingecalculator.app.kotlin.viewmodels

import com.vanillax.televisionbingecalculator.app.kotlin.enum.SearchType
import com.vanillax.televisionbingecalculator.app.kotlin.network.TheMovieDBService
import com.vanillax.televisionbingecalculator.app.kotlin.network.response.TVShowByIdResponse
import com.vanillax.televisionbingecalculator.app.kotlin.utils.RuntimeTotal
import io.reactivex.Flowable
import io.reactivex.Single
import io.reactivex.schedulers.Schedulers

data class DetailsItemViewModel(
    val show: TVShowByIdResponse,
    val total: RuntimeTotal,
    val seasons: Map<Int, RuntimeTotal> = emptyMap()
)

fun TheMovieDBService.loadDetails(type: SearchType, id: Int): Single<DetailsItemViewModel> =
    details(type.toString(), id).flatMap { show ->
        if (type == SearchType.MOVIE) {
            val minutes = show.movie_runtime.coerceAtLeast(0)
            return@flatMap Single.just(DetailsItemViewModel(show, RuntimeTotal(minutes, 0, false)))
        }

        val regular = show.seasons.orEmpty().filter { it.seasonNumber > 0 }.distinctBy { it.seasonNumber }
        Flowable.fromIterable(regular)
            .flatMapSingle({ info ->
                season(id, info.seasonNumber)
                    .subscribeOn(Schedulers.io())
                    .map { RuntimeTotal.season(it.episodes, info.episodeCount) }
                    .onErrorReturnItem(RuntimeTotal(0, 0, true))
                    .map { info.seasonNumber to it }
            }, false, 3)
            .toList()
            .map { rows ->
                val seasons = rows.toMap().toSortedMap()
                val total = RuntimeTotal(
                    seasons.values.sumOf { it.minutes },
                    seasons.values.sumOf { it.knownEpisodes },
                    seasons.isEmpty() || seasons.size < show.numberOfSeasons || seasons.values.any { it.incomplete }
                )
                DetailsItemViewModel(show, total, seasons)
            }
    }
