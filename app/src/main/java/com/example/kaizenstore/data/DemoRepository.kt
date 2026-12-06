package com.example.kaizenstore.data

import com.example.kaizenstore.model.*

/**
 * Локальный демонстрационный репозиторий.
 * Здесь хранятся тестовые данные текущего запуска приложения.
 * Для синхронизации между телефонами и веб-панелью подключите Supabase
 * по инструкции в README.md и используйте общую таблицу requests.
 */
class DemoRepository {
    private val requests = mutableListOf(
        StoreRequest(
            1001, "Перепутан размер в заказе", "Клиенту собрали брюки размера M вместо S.",
            RequestKind.PROBLEM, "Заказы", RequestStatus.IN_PROGRESS,
            "Алия", "Дана"
        ),
        StoreRequest(
            1002, "Маркировка по размерам", "Предлагаю выделить отдельные цветные метки для размеров.",
            RequestKind.IDEA, "Склад", RequestStatus.REVIEW,
            "Милана", expectedEffect = "Ускорить поиск товара и уменьшить ошибки"
        ),
        StoreRequest(
            1003, "Проверить остатки джинсов", "В таблице и на складе разное количество.",
            RequestKind.PROBLEM, "Склад", RequestStatus.NEW, "Аружан"
        )
    )

    fun getAll(): List<StoreRequest> = requests.toList()

    fun add(request: StoreRequest) {
        requests.add(0, request)
    }

    fun updateStatus(id: Int, status: RequestStatus) {
        val index = requests.indexOfFirst { it.id == id }
        if (index >= 0) requests[index] = requests[index].copy(status = status)
    }

    fun assign(id: Int, assignee: String) {
        val index = requests.indexOfFirst { it.id == id }
        if (index >= 0) requests[index] = requests[index].copy(
            assignee = assignee,
            status = RequestStatus.ASSIGNED
        )
    }
}
