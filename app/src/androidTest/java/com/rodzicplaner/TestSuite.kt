package com.rodzicplaner

import com.rodzicplaner.e2e.AppE2ETest
import com.rodzicplaner.integration.IntegrationTest
import com.rodzicplaner.performance.PerformanceTest
import com.rodzicplaner.security.SecurityTest
import org.junit.runner.RunWith
import org.junit.runners.Suite

@RunWith(Suite::class)
@Suite.SuiteClasses(
    AppE2ETest::class,
    IntegrationTest::class,
    PerformanceTest::class,
    SecurityTest::class
)
class TestSuite
