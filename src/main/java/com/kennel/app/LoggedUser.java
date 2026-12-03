package com.kennel.app;

/** Data of the user who logged in (a record is a small immutable class). */
public record LoggedUser(int userId, String username, String roleName) {
}
