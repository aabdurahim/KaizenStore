package com.example.kaizenstore.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kaizenstore.model.*
import com.example.kaizenstore.network.SupabaseClient
import com.example.kaizenstore.network.dto.RequestDto
import kotlinx.coroutines.launch
import retrofit2.HttpException

class KaizenViewModel : ViewModel() {

    var role by mutableStateOf(UserRole.EMPLOYEE)
        private set

    var requests by mutableStateOf<List<StoreRequest>>(emptyList())
        private set

    var selectedTab by mutableIntStateOf(0)

    var message by mutableStateOf<String?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    // Имя исполнителя для демонстрационного режима
    var executorName by mutableStateOf("Сотрудник 1")
        private set

    // Заявки, назначенные выбранному исполнителю
    val executorRequests: List<StoreRequest>
        get() = requests.filter {
            it.assignee == executorName
        }

    init {
        refresh()
    }

    fun setTab(value: Int) {
        selectedTab = value
    }

    fun changeRole(value: UserRole) {
        role = value
        selectedTab = 0
    }

    fun changeExecutorName(name: String) {
        executorName = name
    }

    // Загрузка заявок из Supabase
    fun refresh() {
        viewModelScope.launch {
            isLoading = true

            try {
                val result = SupabaseClient.requestsApi.getRequests()

                requests = result.map {
                    it.toStoreRequest()
                }

                message = null

            } catch (e: Exception) {
                message = "Ошибка загрузки: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    // Создание новой заявки
    fun createRequest(
        title: String,
        description: String,
        kind: RequestKind,
        category: String,
        effect: String
    ) {
        if (title.isBlank() || description.isBlank()) {
            message = "Заполните название и описание"
            return
        }

        viewModelScope.launch {
            try {
                val newRequest = RequestDto(
                    title = title.trim(),
                    description = description.trim(),
                    kind = if (kind == RequestKind.PROBLEM) {
                        "problem"
                    } else {
                        "idea"
                    },
                    category = category,
                    status = "new",
                    expectedEffect = effect.trim().ifBlank {
                        null
                    }
                )

                SupabaseClient.requestsApi.createRequest(newRequest)

                message = "Заявка успешно сохранена!"
                selectedTab = 0
                refresh()

            } catch (e: Exception) {
                if (e is HttpException) {
                    val details = e.response()
                        ?.errorBody()?.string()

                    android.util.Log.e(
                        "SUPABASE_ERROR",
                        details ?: "Empty response"
                    )

                    message = "Ошибка ${e.code()}: $details"
                } else {
                    message = "Ошибка: ${e.message}"
                }
            }
        }
    }

    // Изменение статуса заявки
    fun updateStatus(id: Int, status: RequestStatus) {
        viewModelScope.launch {
            try {
                SupabaseClient.requestsApi.updateStatus(
                    id = "eq.$id",
                    body = mapOf(
                        "status" to status.toDatabaseValue()
                    )
                )

                refresh()
                message = "Статус обновлён"

            } catch (e: Exception) {
                message = "Ошибка обновления: ${e.message}"
            }
        }
    }

    // Назначение исполнителя через Supabase
    fun assign(id: Int, name: String) {
        if (name.isBlank()) {
            message = "Выберите исполнителя"
            return
        }

        viewModelScope.launch {
            try {
                SupabaseClient.requestsApi.updateStatus(
                    id = "eq.$id",
                    body = mapOf(
                        "assignee_name" to name,
                        "status" to "assigned"
                    )
                )

                refresh()
                message = "Исполнитель назначен: $name"

            } catch (e: Exception) {
                message = "Ошибка назначения: ${e.message}"
            }
        }
    }

    // Сохранение оценки и отзыва сотрудника
    fun submitFeedback(
        id: Int,
        rating: Int,
        feedback: String
    ) {
        if (rating !in 1..5) {
            message = "Оценка должна быть от 1 до 5"
            return
        }

        viewModelScope.launch {
            try {
                SupabaseClient.requestsApi.submitFeedback(
                    id = "eq.$id",
                    body = mapOf(
                        "rating" to rating,
                        "feedback" to feedback.trim()
                    )
                )

                refresh()
                message = "Оценка и отзыв сохранены!"

            } catch (e: Exception) {
                message = "Ошибка сохранения отзыва: ${e.message}"
            }
        }
    }

    fun clearMessage() {
        message = null
    }

    val total: Int
        get() = requests.size

    val completed: Int
        get() = requests.count {
            it.status == RequestStatus.DONE ||
                    it.status == RequestStatus.CLOSED
        }

    val inProgress: Int
        get() = requests.count {
            it.status == RequestStatus.IN_PROGRESS ||
                    it.status == RequestStatus.ASSIGNED
        }

    val ideas: Int
        get() = requests.count {
            it.kind == RequestKind.IDEA
        }
}

// Преобразование Supabase DTO в модель приложения
private fun RequestDto.toStoreRequest(): StoreRequest {
    return StoreRequest(
        id = (id ?: 0L).toInt(),
        title = title,
        description = description,

        kind = if (kind == "idea") {
            RequestKind.IDEA
        } else {
            RequestKind.PROBLEM
        },

        category = category,

        status = when (status) {
            "review" -> RequestStatus.REVIEW
            "assigned" -> RequestStatus.ASSIGNED
            "in_progress" -> RequestStatus.IN_PROGRESS
            "check" -> RequestStatus.CHECK
            "done" -> RequestStatus.DONE
            "closed" -> RequestStatus.CLOSED
            "rejected" -> RequestStatus.REJECTED
            else -> RequestStatus.NEW
        },

        author = "Сотрудник",

        assignee = assigneeName ?: "Не назначен",

        assigneeId = assigneeId,

        expectedEffect = expectedEffect ?: "",

        rating = rating,

        feedback = feedback ?: ""
    )
}

// Преобразование статуса для Supabase
private fun RequestStatus.toDatabaseValue(): String {
    return when (this) {
        RequestStatus.NEW -> "new"
        RequestStatus.REVIEW -> "review"
        RequestStatus.ASSIGNED -> "assigned"
        RequestStatus.IN_PROGRESS -> "in_progress"
        RequestStatus.CHECK -> "check"
        RequestStatus.DONE -> "done"
        RequestStatus.CLOSED -> "closed"
        RequestStatus.REJECTED -> "rejected"
    }
}