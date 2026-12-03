package com.example.a9_restapi.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a9_restapi.modeldata.DetailSiswa
import com.example.a9_restapi.modeldata.UIStateSiswa
import com.example.a9_restapi.modeldata.toDataSiswa
import com.example.a9_restapi.modeldata.toUiStateSiswa
import com.example.a9_restapi.repositori.RepositoryDataSiswa
import com.example.a9_restapi.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.launch
import retrofit2.Response

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryDataSiswa: RepositoryDataSiswa
) : ViewModel() {

    var uiStateSiswa by mutableStateOf(UIStateSiswa())
        private set

    private val idSiswa: Int = checkNotNull(savedStateHandle[DestinasiEdit.itemIdArg])

    init {
        viewModelScope.launch {
            try {
                uiStateSiswa = repositoryDataSiswa.getSatuSiswa(idSiswa)
                    .toUiStateSiswa(isEntryValid = true)
            } catch (e: Exception) {
                println("Gagal ambil data : ${e.message}")
            }
        }
    }

    fun updateUiState(detailSiswa: DetailSiswa) {
        uiStateSiswa = UIStateSiswa(
            detailSiswa = detailSiswa,
            isEntryValid = validasiInput(uiState = detailSiswa)
        )
    }

    private fun validasiInput(uiState: DetailSiswa = uiStateSiswa.detailSiswa): Boolean {
        return with(uiState) {
            nama.isNotBlank() && alamat.isNotBlank() && telpon.isNotBlank()
        }
    }

    suspend fun editSatuSiswa() {
        if (validasiInput(uiStateSiswa.detailSiswa)) {
            try {
                val call: Response<Void> = repositoryDataSiswa.editSatuSiswa(
                    idSiswa,
                    uiStateSiswa.detailSiswa.toDataSiswa()
                )
                if (call.isSuccessful) {
                    println("Update Sukses : ${call.message()}")
                } else {
                    println("Update Error : ${call.errorBody()}")
                }
            } catch (e: Exception) {
                println("Update Error : ${e.message}")
            }
        }
    }
}
