/*
 * SPDX-FileCopyrightText: 2025 Swiss Confederation
 *
 * SPDX-License-Identifier: MIT
 */

package ch.admin.bj.swiyu.registry.identifier.data.domain;

import jakarta.validation.constraints.NotNull;

/**
 * Projection of a datastore entry joined with its DID file of a given type.
 */
public interface DidContentProjection {
    /**
     * Status of the owning datastore entry, used to decide whether the resource may be shown.
     */
    @NotNull
    DatastoreStatus getStatus();

    /**
     * Id of the matching {@code did_entity} row; {@code null} when no DID file of the requested type exists.
     */
    Long getDidEntityId();

    /**
     * The DID file content; {@code null} when no matching DID file exists or its content is empty.
     */
    String getContent();
}
