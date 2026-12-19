package com.example.carenest.data

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class HealthRepositoryTest {

    @Test
    fun convertsApiResponseToArticles() = runTest {
        val repository = HealthRepository(FakeHealthApi(titles = listOf("Blood Sugar")))

        val articles = repository.getArticles()

        assertEquals(listOf(HealthArticle("Blood Sugar", "Summary of Blood Sugar")), articles)
    }
}
