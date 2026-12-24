package com.example.myfirebase.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirebase.modeldata.Siswa
import com.example.myfirebase.repositori.RepositorySiswa
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

sealed interface StatusUiSiswa {
    data class Success(val siswa: List<Siswa> = listOf()) : StatusUiSiswa
    object Error : StatusUiSiswa
    object Loading : StatusUiSiswa
}
class HomeViewModel(private val repositorySiswa: RepositorySiswa): ViewModel() {
    var statusUiSiswa: StatusUiSiswa by mutableStateOf(StatusUiSiswa.Loading)
        private set

    private var jobSiswa: Job? = null

    init{
        loadSiswa()
    }

    /* Berlangganan data realtime. Dipanggil lagi oleh tombol Retry jika gagal. */
    fun loadSiswa(){
        jobSiswa?.cancel()
        statusUiSiswa = StatusUiSiswa.Loading
        jobSiswa = viewModelScope.launch {
            repositorySiswa.streamDataSiswa()
                .catch { statusUiSiswa = StatusUiSiswa.Error }
                .collect { statusUiSiswa = StatusUiSiswa.Success(it) }
        }
    }

}
