package org.mypayment.gh.feature.verification

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest

/**
 * Runs viewModelScope on the test thread, so that an intent has been handled by the time
 * sendIntent returns. Create the ViewModel inside the test, after this has run.
 */
@OptIn(ExperimentalCoroutinesApi::class)
abstract class ViewModelTest {
    @BeforeTest
    fun setMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    /** Everything the flow emits from now on. */
    protected fun <T> Flow<T>.record(): List<T> {
        val seen = mutableListOf<T>()
        CoroutineScope(Dispatchers.Unconfined).launch { collect { seen.add(it) } }
        return seen
    }
}
