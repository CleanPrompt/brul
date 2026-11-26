// Android Basics with Compose - Unit 3, Pathway 1
// Practice: Classes and Collections (taak 1 t/m 7)
// Draaien: plak in https://play.kotlinlang.org en klik op Run.

// Taak 2: enum class voor het dagdeel
enum class Daypart {
    MORNING,
    AFTERNOON,
    EVENING,
}

// Taak 1 (+ taak 2): data class voor een event
data class Event(
    val title: String,
    val description: String? = null,
    val daypart: Daypart,
    val durationInMinutes: Int,
)

// Taak 7: extension property, zonder de data class aan te passen
val Event.durationOfEvent: String
    get() = if (this.durationInMinutes < 60) {
        "short"
    } else {
        "long"
    }

fun main() {
    // Taak 1: een instantie maken en printen
    val studyKotlin = Event(
        title = "Study Kotlin",
        description = "Commit to studying Kotlin at least 15 minutes per day.",
        daypart = Daypart.EVENING,
        durationInMinutes = 15
    )
    println(studyKotlin)
    println()

    // Taak 3: alle events in een (uitbreidbare) lijst
    val event1 = Event(title = "Wake up", description = "Time to get up", daypart = Daypart.MORNING, durationInMinutes = 0)
    val event2 = Event(title = "Eat breakfast", daypart = Daypart.MORNING, durationInMinutes = 15)
    val event3 = Event(title = "Learn about Kotlin", daypart = Daypart.AFTERNOON, durationInMinutes = 30)
    val event4 = Event(title = "Practice Compose", daypart = Daypart.AFTERNOON, durationInMinutes = 60)
    val event5 = Event(title = "Watch latest DevBytes video", daypart = Daypart.AFTERNOON, durationInMinutes = 10)
    val event6 = Event(title = "Check out latest Android Jetpack library", daypart = Daypart.EVENING, durationInMinutes = 45)

    val events = mutableListOf<Event>(event1, event2, event3, event4, event5, event6)
    events.add(studyKotlin) // nieuwe events toevoegen kan gewoon met add()
    println("Aantal events: ${events.size}")
    println()

    // Taak 4: korte events (< 60 minuten) tellen
    val shortEvents = events.filter { it.durationInMinutes < 60 }
    println("You have ${shortEvents.size} short events.")
    println()

    // Taak 5: events per dagdeel groeperen en tellen
    val groupedEvents = events.groupBy { it.daypart }
    groupedEvents.forEach { (daypart, eventsInDaypart) ->
        println("$daypart: ${eventsInDaypart.size} events")
    }
    println()

    // Taak 6: laatste event met last() in plaats van events[events.size - 1]
    println("Last event of the day: ${events.last().title}")

    // Taak 7: extension property gebruiken
    println("Duration of first event of the day: ${events[0].durationOfEvent}")
}
