package com.example.myfirebase.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirebase.modeldata.DetailSiswa
import com.example.myfirebase.modeldata.UIStateSiswa
import com.example.myfirebase.modeldata.toDataSiswa
import com.example.myfirebase.modeldata.toUiStateSiswa
import com.example.myfirebase.repositori.RepositorySiswa
import com.example.myfirebase.view.route.DestinasiEdit
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositorySiswa: RepositorySiswa
) : ViewModel() {
    var uiStateSiswa by mutableStateOf(UIStateSiswa())
        private set

    private val idSiswa: Long =
        checkNotNull(savedStateHandle.get<Int>(DestinasiEdit.itemIdArg)).toLong()

    init {
        viewModelScope.launch {
            try {
                repositorySiswa.getSatuSiswa(idSiswa)?.let {
                    uiStateSiswa = it.toUiStateSiswa(true)
                }
            } catch (e: Exception) {
                println("Error EditViewModel init: ${e.message}")
            }
        }
    }

    fun updateUiState(detailSiswa: DetailSiswa) {
        uiStateSiswa =
            UIStateSiswa(detailSiswa = detailSiswa, isEntryValid = validasiInput(detailSiswa))
    }

    private fun validasiInput(uiState: DetailSiswa = uiStateSiswa.detailSiswa): Boolean {
        return with(uiState) {
            nama.isNotBlank() && alamat.isNotBlank() && telpon.isNotBlank()
        }
    }

    suspend fun editSatuSiswa() {
        if (validasiInput()) {
            try {
                repositorySiswa.editDataSiswa(
                    uiStateSiswa.detailSiswa.copy(id = idSiswa).toDataSiswa()
                )
            } catch (e: Exception) {
                println("Error editSatuSiswa: ${e.message}")
            }
        }
    }
}
