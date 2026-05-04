package com.schedule.app.data

import com.schedule.app.domain.model.Category
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType

class SupabaseCategoryRepository(
    private val httpClient: HttpClient = supabaseHttpClient()
) {
    suspend fun fetchCategories(): Result<List<Category>> = runCatching {
        val response = httpClient.get {
            applySupabaseHeaders()
            applySupabaseQuery(categoryReadQuerySpec())
        }

        if (response.status != HttpStatusCode.OK) {
            error("加载分类失败：HTTP ${response.status.value}")
        }

        response.body<List<RemoteCategoryDto>>().map { it.toDomain() }
    }

    suspend fun saveCategory(category: Category): Result<Unit> = runCatching {
        val response = httpClient.post {
            applySupabaseHeaders()
            applySupabaseQuery(
                SupabaseQuerySpec(
                    table = "categories",
                    select = "id"
                )
            )
            contentType(io.ktor.http.ContentType.Application.Json)
            header("Prefer", "resolution=merge-duplicates,return=minimal")
            setBody(category.toRemotePayload())
        }

        if (response.status != HttpStatusCode.Created && response.status != HttpStatusCode.NoContent && response.status != HttpStatusCode.OK) {
            error("保存分类失败：HTTP ${response.status.value}")
        }
    }

    suspend fun deleteCategory(categoryId: String): Result<Unit> = runCatching {
        val response = httpClient.patch {
            applySupabaseHeaders()
            applySupabaseQuery(
                SupabaseQuerySpec(
                    table = "categories",
                    select = "id",
                    filters = listOf("id.eq.$categoryId")
                )
            )
            contentType(io.ktor.http.ContentType.Application.Json)
            header("Prefer", "return=minimal")
            setBody(mapOf("is_deleted" to true))
        }

        if (response.status != HttpStatusCode.NoContent && response.status != HttpStatusCode.OK) {
            error("删除分类失败：HTTP ${response.status.value}")
        }
    }
}
