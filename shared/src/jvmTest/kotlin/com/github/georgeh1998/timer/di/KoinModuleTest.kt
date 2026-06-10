package com.github.georgeh1998.timer.di

import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.verify.verify
import kotlin.test.Test

/**
 * koin-test の verify API は JVM のリフレクションに依存するため、
 * commonTest ではなく jvmTest に配置している(koin-test 依存も jvmTest のみ)。
 */
class KoinModuleTest {

    // D-01
    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun appModuleの全定義が解決可能() {
        appModule.verify()
    }
}
