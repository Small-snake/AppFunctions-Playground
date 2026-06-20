package com.example.appfunctionsplayground.domain

enum class TimeRange {
    All,
    Today,
    Upcoming;

    companion object {
        fun from(value: String?): TimeRange {
            return when (value?.trim()?.lowercase()) {
                null, "", "all" -> All
                "today" -> Today
                "upcoming", "future" -> Upcoming
                else -> All
            }
        }
    }
}
