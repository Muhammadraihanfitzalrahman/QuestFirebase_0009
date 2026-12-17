package com.example.myfirebase.repositori

import com.example.myfirebase.modeldata.Siswa
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

interface RepositorySiswa {
    suspend fun getDataSiswa(): List<Siswa>
    suspend fun postDataSiswa(siswa: Siswa)
    suspend fun getSatuSiswa(id: Long): Siswa?
    suspend fun editDataSiswa(siswa: Siswa)
    suspend fun hapusDataSiswa(id: Long)
}
class FirebaseRepositorySiswa : RepositorySiswa {
    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("siswa")

    override suspend fun getDataSiswa(): List<Siswa> {
        return try {
            collection.get().await().documents.map { doc ->
                Siswa(
                    id = doc.getLong("id")?.toLong() ?: 0,
                    nama = doc.getString("nama") ?: "",
                    alamat = doc.getString("alamat") ?: "",
                    telpon = doc.getString("telpon") ?: ""
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun postDataSiswa(siswa: Siswa) {
        val docRef = if (siswa.id == 0L) collection.document() else collection.document(siswa.id.toString())
        val data = hashMapOf(
            "id" to (siswa.id.takeIf { it != 0L } ?: docRef.id.hashCode()),
            "nama" to siswa.nama,
            "alamat" to siswa.alamat,
            "telpon" to siswa.telpon
        )
        docRef.set(data).await()
    }

    /* Untuk Halaman Detail & Edit: field "id" tidak sama dengan ID dokumen, jadi dicari lewat query */
    override suspend fun getSatuSiswa(id: Long): Siswa? {
        val doc = collection.whereEqualTo("id", id).limit(1).get().await()
            .documents.firstOrNull() ?: return null
        return Siswa(
            id = doc.getLong("id")?.toLong() ?: 0,
            nama = doc.getString("nama") ?: "",
            alamat = doc.getString("alamat") ?: "",
            telpon = doc.getString("telpon") ?: ""
        )
    }

    override suspend fun editDataSiswa(siswa: Siswa) {
        val data = hashMapOf(
            "id" to siswa.id,
            "nama" to siswa.nama,
            "alamat" to siswa.alamat,
            "telpon" to siswa.telpon
        )
        collection.whereEqualTo("id", siswa.id).get().await()
            .documents.forEach { it.reference.set(data).await() }
    }

    override suspend fun hapusDataSiswa(id: Long) {
        collection.whereEqualTo("id", id).get().await()
            .documents.forEach { it.reference.delete().await() }
    }
}
