package consumer.core

class Counter(private var value: Int = 0) {
    fun increment(): Int = ++value
}
