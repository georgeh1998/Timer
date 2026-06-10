package com.github.georgeh1998.timer.testutil

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest

/**
 * ViewModel テストの共通基盤。
 * viewModelScope(Dispatchers.Main)をテストディスパッチャに差し替え、
 * 仮想クロックに同期した FakeTimeSource を提供する。
 */
@OptIn(ExperimentalCoroutinesApi::class)
abstract class ViewModelTest {

    protected val dispatcher = StandardTestDispatcher()
    protected val timeSource = FakeTimeSource(dispatcher.scheduler)

    @BeforeTest
    fun setUpMainDispatcher() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDownMainDispatcher() {
        Dispatchers.resetMain()
    }
}
