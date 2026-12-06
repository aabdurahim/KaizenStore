package com.example.kaizenstore.model

enum class UserRole(val title: String) {
    EMPLOYEE("Сотрудник"),
    ADMIN("Администратор"),
    EXECUTOR("Исполнитель")
}

enum class RequestKind(val title: String) {
    PROBLEM("Проблема"),
    IDEA("Kaizen-идея")
}

enum class RequestStatus(val title: String) {
    NEW("Новая"),
    REVIEW("На рассмотрении"),
    ASSIGNED("Назначен исполнитель"),
    IN_PROGRESS("В работе"),
    CHECK("На проверке"),
    DONE("Выполнена"),
    CLOSED("Закрыта"),
    REJECTED("Отклонена")
}

data class StoreRequest(
    val id: Int,
    val title: String,
    val description: String,
    val kind: RequestKind,
    val category: String,
    val status: RequestStatus,
    val author: String,
    val assignee: String = "Не назначен",
    val assigneeId: String? = null,
    val expectedEffect: String = "",
    val rating: Int? = null,
    val feedback: String = ""
)