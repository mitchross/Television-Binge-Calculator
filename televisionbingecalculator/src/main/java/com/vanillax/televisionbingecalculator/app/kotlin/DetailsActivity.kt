package com.vanillax.televisionbingecalculator.app.kotlin

import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.databinding.DataBindingUtil
import com.vanillax.televisionbingecalculator.app.R
import com.vanillax.televisionbingecalculator.app.databinding.ActivityShowDetails2Binding
import com.vanillax.televisionbingecalculator.app.kotlin.enum.SearchType
import com.vanillax.televisionbingecalculator.app.kotlin.network.TheMovieDBService
import com.vanillax.televisionbingecalculator.app.kotlin.utils.getViewModel
import com.vanillax.televisionbingecalculator.app.kotlin.viewmodels.DetailsViewModel
import com.vanillax.televisionbingecalculator.app.tbc.adapters.CastListRecyclerAdapter
import com.vanillax.televisionbingecalculator.app.tbc.adapters.SeasonNumberRecyclerAdapter
import com.vanillax.televisionbingecalculator.app.viewmodel.SeasonNumberViewModelItem

class DetailsActivity : AppCompatActivity(), SeasonNumberViewModelItem.SeasonNumberViewModelitemCallback {
    private lateinit var viewModel: DetailsViewModel
    private val seasons = SeasonNumberRecyclerAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = DataBindingUtil.setContentView<ActivityShowDetails2Binding>(this, R.layout.activity_show_details2)
        binding.root.applySystemInsets()
        viewModel = getViewModel {
            DetailsViewModel(
                TheMovieDBService.instance,
                intent.getIntExtra("tvshow_id", 0),
                intent.getSerializableExtra("show_type") as SearchType,
                intent.getStringExtra("title").orEmpty(),
                intent.getStringExtra("tvshow_thumbnail").orEmpty()
            )
        }
        binding.`object` = viewModel
        setSupportActionBar(findViewById<Toolbar>(R.id.toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = ""
        binding.episodeDescription.movementMethod = ScrollingMovementMethod()
        val cast = CastListRecyclerAdapter()
        binding.castRecyclerView.adapter = cast
        binding.seasonsNumberList.adapter = seasons
        binding.bingeTime.setOnClickListener {
            if (viewModel.isLoading.get() == false && viewModel.details.value?.total?.incomplete != false) {
                viewModel.load()
            }
        }
        viewModel.cast.observe(this) { cast.setCastList(it) }
        viewModel.providers.observe(this) { names ->
            binding.availableTitle.text = if (names.isEmpty()) "" else
                getString(R.string.providers_us, names.joinToString(", "))
        }
        viewModel.details.observe(this) { result ->
            if (!viewModel.isMovie) {
                val numbers = listOf(0) + result.seasons.keys
                seasons.setSeasonList(numbers.map { SeasonNumberViewModelItem(it, viewModel.selectedSeason, this) })
            }
        }
    }

    override fun onSeasonTouch(seasonNumber: Int) {
        viewModel.selectSeason(seasonNumber)
        seasons.seasonList.filter { it.number != seasonNumber }.forEach { it.setColorToDefault() }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
