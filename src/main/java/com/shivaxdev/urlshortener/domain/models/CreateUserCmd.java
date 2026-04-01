package com.shivaxdev.urlshortener.domain.models;

public record CreateUserCmd(String email, String password, String name) {}
