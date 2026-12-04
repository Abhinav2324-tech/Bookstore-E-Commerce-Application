package com.bridgelabz.bookstore.model;

/**
 * Lists the access levels recognized by the bookstore.
 * Customer registration always assigns the USER role.
 * An administrator account is provisioned separately by the team.
 * The values are persisted and included in signed access tokens.
 */
public enum Role {
    USER,
    ADMIN
}
