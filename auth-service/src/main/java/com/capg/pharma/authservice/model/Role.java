package com.capg.pharma.authservice.model;

/*
 * Role Enum
 *
 * Defines the user roles available in the pharmacy platform.
 * Roles are stored in the user_roles table and embedded in JWT tokens.
 * Downstream services use these roles for method-level authorization
 * via @PreAuthorize("hasRole('ADMIN')").
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
public enum Role {

    /* CUSTOMER - Standard user who can browse medicines,
     * upload prescriptions, and place orders. */
    CUSTOMER,

    /* ADMIN - Administrator with full access including inventory
     * management, prescription approval, and dashboard. */
    ADMIN
}
