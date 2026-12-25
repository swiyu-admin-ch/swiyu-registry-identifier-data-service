/*
 * SPDX-FileCopyrightText: 2025 Swiss Confederation
 *
 * SPDX-License-Identifier: MIT
 */

package ch.admin.bj.swiyu.registry.identifier.data.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Lifecycle status of a datastore entry.
 * <p>
 * The status is written by the authoring service and evaluated by the read endpoints:
 * only {@link #ACTIVE} entries may be served, all other statuses are rejected with
 * {@code ResourceNotReadyException} (HTTP 425 Too Early).
 */
@Getter
@AllArgsConstructor
public enum DatastoreStatus {
    /**
     * Entry is fully set up and its files may be read.
     */
    ACTIVE("ACTIVE"),

    /**
     * Entry has been deactivated and is no longer served; the data is kept.
     */
    DEACTIVATED("DEACTIVATED"),

    /**
     * Entry is administratively disabled/locked; neither reads nor edits are allowed.
     */
    DISABLED("DISABLED"),

    /**
     * Entry was newly created and is still being set up; its files are not ready yet.
     */
    SETUP("SETUP");

    private final String value;
}
