package ru.etu.library.service.api

class ResourceNotFoundException(resource: String, id: Any) :
    RuntimeException("$resource не найден: $id")

class InvalidReferenceException(resource: String, id: Long) :
    RuntimeException("$resource с ID $id не существует")

class ApiConflictException(message: String) : RuntimeException(message)

class InvalidLoanException(message: String) : RuntimeException(message)
