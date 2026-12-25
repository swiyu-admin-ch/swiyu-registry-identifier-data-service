/*
 * SPDX-FileCopyrightText: 2025 Swiss Confederation
 *
 * SPDX-License-Identifier: MIT
 */

package ch.admin.bj.swiyu.registry.identifier.data.domain;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.Getter;

/**
 * Root entry of the datastore holding the lifecycle status of a stored identifier.
 * <p>
 * Keep this entity mapped to the {@code datastore_entity} table even though the read path queries
 * the table with native SQL: Hibernate's startup schema validation ({@code ddl-auto: validate})
 * only checks mapped entities, so keeping the mapping in the repository makes schema drift between
 * the Flyway migrations and the application fail fast at startup.
 */
@Entity
@Getter
@Table(name = "datastore_entity")
public class DatastoreEntity {

    /**
     * Primary key of the datastore entry.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * Lifecycle status of the entry; controls whether the DID files may be shown.
     */
    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private DatastoreStatus status;
}
