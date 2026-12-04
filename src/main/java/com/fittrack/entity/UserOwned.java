package com.fittrack.entity;

/**
 * Contract for domain entities owned by a specific {@link User}.
 * Enables polymorphic ownership validation across services.
 */
public interface UserOwned {

    Long getId();

    User getUser();

    default void verifyOwnedBy(User requester, String action) {
        if (getUser() == null || requester == null || getUser().getId() == null
                || !getUser().getId().equals(requester.getId())) {
            throw new SecurityException("Unauthorized: You do not have permission to " + action + " this record.");
        }
    }
}
