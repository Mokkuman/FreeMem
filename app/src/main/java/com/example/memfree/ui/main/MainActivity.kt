package com.example.memfree.ui.main

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.format.Formatter
import android.widget.Toast
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.memfree.MemFreeApp
import com.example.memfree.R
import com.example.memfree.data.IntentSenderDeleteRequest
import com.example.memfree.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels {
        (application as MemFreeApp).container.mainViewModelFactory()
    }
    private lateinit var binding: ActivityMainBinding
    private val adapter = MediaAdapter { viewModel.onToggleSelection(it) }

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            if (MediaPermissions.granted(this)) viewModel.onLoadLargeMedia()
        }

    private val deleteLauncher =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                viewModel.onLoadLargeMedia()
                viewModel.refresh()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.mediaList.layoutManager = LinearLayoutManager(this)
        binding.mediaList.adapter = adapter

        binding.freeRamButton.setOnClickListener { viewModel.onFreeRam() }
        binding.clearCacheButton.setOnClickListener { viewModel.onClearCache() }
        binding.findLargeButton.setOnClickListener {
            if (MediaPermissions.granted(this)) viewModel.onLoadLargeMedia()
            else permissionLauncher.launch(MediaPermissions.required)
        }
        binding.appsBySizeButton.setOnClickListener { openSettings(Settings.ACTION_MANAGE_ALL_APPLICATIONS_SETTINGS) }
        binding.systemCleanupButton.setOnClickListener { openSettings(Settings.ACTION_INTERNAL_STORAGE_SETTINGS) }
        binding.deleteButton.setOnClickListener { viewModel.onDeleteSelected() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.state.collect(::render) }
                launch { viewModel.events.collect(::handle) }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refresh()
    }

    private fun render(state: MainUiState) {
        state.stats?.let { s ->
            binding.storageText.text = getString(
                R.string.storage_summary,
                Formatter.formatFileSize(this, s.storage.freeBytes),
                Formatter.formatFileSize(this, s.storage.totalBytes),
            )
            binding.ramText.text = getString(
                R.string.ram_summary,
                Formatter.formatFileSize(this, s.memory.availableBytes),
                Formatter.formatFileSize(this, s.memory.totalBytes),
            )
        }
        adapter.submitList(state.media.map { MediaRow(it, it.uri in state.selected) })
        binding.deleteButton.isVisible = state.selected.isNotEmpty()
        binding.deleteButton.text = getString(R.string.action_delete_selected, state.selected.size)
    }

    private fun handle(event: MainEvent) {
        when (event) {
            is MainEvent.CacheCleared ->
                toast(getString(R.string.msg_cache_freed, Formatter.formatFileSize(this, event.bytes)))
            is MainEvent.RamFreed ->
                toast(getString(R.string.msg_ram_freed, Formatter.formatFileSize(this, event.bytes)))
            MainEvent.DeleteUnsupported -> toast(getString(R.string.msg_delete_unsupported))
            is MainEvent.ConfirmDelete -> {
                val sender = (event.request as IntentSenderDeleteRequest).intentSender
                deleteLauncher.launch(IntentSenderRequest.Builder(sender).build())
            }
        }
    }

    private fun toast(text: String) = Toast.makeText(this, text, Toast.LENGTH_LONG).show()

    private fun openSettings(action: String) {
        runCatching { startActivity(Intent(action)) }
            .onFailure { startActivity(Intent(Settings.ACTION_SETTINGS)) }
    }
}
