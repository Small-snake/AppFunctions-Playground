package com.example.appfunctionsplayground.domain

data class ChecklistSource(
    val title: String,
    val content: String
)

data class GeneratedChecklist(
    val title: String,
    val items: List<String>
)

class ChecklistGenerator {
    fun generate(query: String, sources: List<ChecklistSource>): GeneratedChecklist {
        val items = sources
            .flatMap { source -> source.content.lines() }
            .map { line -> line.trim().removePrefix("-").trim() }
            .map { item -> item.trimEnd('.') }
            .filter { item -> item.isNotBlank() }
            .distinct()

        return GeneratedChecklist(
            title = "Checklist for ${query.ifBlank { "notes" }}",
            items = items
        )
    }
}
