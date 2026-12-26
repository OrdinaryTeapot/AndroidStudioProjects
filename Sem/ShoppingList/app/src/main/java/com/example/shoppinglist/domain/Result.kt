package com.example.shoppinglist.domain

/** Результат операции: успех с данными либо ошибка с понятным типом. */
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val type: ErrorType, val code: Int? = null) : Result<Nothing>()
}

enum class ErrorType { NETWORK, SERVER, UNKNOWN }
