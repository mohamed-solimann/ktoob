package com.soliman.ktoob.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * The data layer the UI talks to.
 *
 * Right now [LocalBookRepository] serves the bundled sample library. The next
 * step is a FirestoreBookRepository with the same shape:
 *  - observeBooks()      -> Firestore collection "books" snapshot listener
 *  - observeBook(id)     -> document listener
 *  - refresh()           -> force a server read (cache-first otherwise)
 *  - audio               -> Firebase Storage download URL stored on the document,
 *                           downloaded and kept locally for offline playback
 * Nothing above this interface needs to change when that lands.
 */
interface BookRepository {
    fun observeBooks(): Flow<List<Book>>
    fun observeBook(id: String): Flow<Book?>
    suspend fun refresh()
}

class LocalBookRepository(
    private val seed: List<Book> = SampleLibrary.books,
) : BookRepository {

    private val state = MutableStateFlow(seed)

    override fun observeBooks(): Flow<List<Book>> = state

    override fun observeBook(id: String): Flow<Book?> =
        state.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun refresh() {
        // Local sample data: nothing to fetch. A remote repository re-reads here.
    }
}
