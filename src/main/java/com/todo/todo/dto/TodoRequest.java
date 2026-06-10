package com.todo.todo.dto;

public record TodoRequest(
        String title,
        String description,
        Boolean completed
) {
}
