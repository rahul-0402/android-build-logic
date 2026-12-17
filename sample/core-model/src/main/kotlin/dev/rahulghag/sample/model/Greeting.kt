package dev.rahulghag.sample.model

@JvmInline
value class UserName(val value: String) {
    init {
        require(value.isNotBlank()) { "UserName must not be blank" }
    }
}

data class Greeting(val name: UserName, val timeOfDay: TimeOfDay) {
    val message: String
        get() = "Good ${timeOfDay.label}, ${name.value}"
}

enum class TimeOfDay(val label: String) {
    MORNING("morning"),
    AFTERNOON("afternoon"),
    EVENING("evening"),
    ;

    companion object {
        fun fromHour(hour: Int): TimeOfDay {
            require(hour in 0..23) { "hour must be in 0..23, was $hour" }
            return when (hour) {
                in 5..11 -> MORNING
                in 12..16 -> AFTERNOON
                else -> EVENING
            }
        }
    }
}
