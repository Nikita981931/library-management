package ru.etu.library.controller

import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.security.core.AuthenticationException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import ru.etu.library.service.api.ApiConflictException
import ru.etu.library.service.api.InvalidLoanException
import ru.etu.library.service.api.InvalidReferenceException
import ru.etu.library.service.api.ResourceNotFoundException

data class ApiError(
    val status: Int,
    val message: String,
    val errors: Map<String, String> = emptyMap(),
)

@RestControllerAdvice
class ApiExceptionHandler {
    @ExceptionHandler(AuthenticationException::class)
    fun authenticationFailed(): ResponseEntity<ApiError> =
        response(HttpStatus.UNAUTHORIZED, "Неверный email или пароль")

    @ExceptionHandler(ResourceNotFoundException::class)
    fun notFound(e: ResourceNotFoundException): ResponseEntity<ApiError> =
        response(HttpStatus.NOT_FOUND, requireNotNull(e.message))

    @ExceptionHandler(InvalidReferenceException::class, InvalidLoanException::class,
        IllegalArgumentException::class)
    fun badRequest(e: RuntimeException): ResponseEntity<ApiError> =
        response(HttpStatus.BAD_REQUEST, e.message ?: "Некорректные данные")

    @ExceptionHandler(ApiConflictException::class)
    fun conflict(e: ApiConflictException): ResponseEntity<ApiError> =
        response(HttpStatus.CONFLICT, requireNotNull(e.message))

    @ExceptionHandler(DataIntegrityViolationException::class)
    fun integrityConflict(): ResponseEntity<ApiError> = response(
        HttpStatus.CONFLICT,
        "Операция нарушает ограничения базы: проверьте уникальность данных и связанные записи",
    )

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun validation(e: MethodArgumentNotValidException): ResponseEntity<ApiError> =
        ResponseEntity.badRequest().body(
            ApiError(400, "Ошибка проверки данных", e.bindingResult.fieldErrors.associate {
                it.field to (it.defaultMessage ?: "Некорректное значение")
            }),
        )

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun unreadableJson(): ResponseEntity<ApiError> =
        response(HttpStatus.BAD_REQUEST, "Некорректный JSON, тип поля, дата или состояние выдачи")

    @ExceptionHandler(MissingServletRequestParameterException::class)
    fun missingParameter(e: MissingServletRequestParameterException): ResponseEntity<ApiError> =
        response(HttpStatus.BAD_REQUEST, "Обязательный параметр: ${e.parameterName}")

    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun invalidParameter(e: MethodArgumentTypeMismatchException): ResponseEntity<ApiError> =
        response(HttpStatus.BAD_REQUEST, "Некорректный параметр: ${e.name}")

    private fun response(status: HttpStatus, message: String): ResponseEntity<ApiError> =
        ResponseEntity.status(status).body(ApiError(status.value(), message))
}
