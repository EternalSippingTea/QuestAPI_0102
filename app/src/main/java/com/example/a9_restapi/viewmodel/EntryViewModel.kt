package com.example.a9_restapi.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.a9_restapi.modeldata.DetailSiswa
import com.example.a9_restapi.modeldata.UIStateSiswa
import com.example.a9_restapi.modeldata.toDataSiswa
import com.example.a9_restapi.repositori.RepositoryDataSiswa
import retrofit2.Response

class EntryViewModel(private val repositoryDataSiswa: RepositoryDataSiswa) : ViewModel() {
    var uiStateSiswa by mutableStateOf(UIStateSiswa())
        private set

    private fun validasiInput(uiState: DetailSiswa = uiStateSiswa.detailSiswa): Boolean {
        return with(uiState) {
            nama.isNotBlank() && alamat.isNotBlank() && telpon.isNotBlank()
        }
    }

    fun updateUiState(detailSiswa: DetailSiswa) {
        uiStateSiswa = UIStateSiswa(
            detailSiswa = detailSiswa,
            isEntryValid = validasiInput(detailSiswa)
        )
    }

    suspend fun addSiswa() {
        if (validasiInput()) {
            try {
                val sip: Response<Void> = repositoryDataSiswa.postDataSiswa(uiStateSiswa.detailSiswa.toDataSiswa())
                if (sip.isSuccessful) {
                    println("Sukses Tambah Data : ${sip.message()}")
                } else {
                    println("Gagal tambah data : ${sip.errorBody()}")
                }
            } catch (e: Exception) {
                println("Gagal tambah data : ${e.message}")
            }
        }
    }
}
