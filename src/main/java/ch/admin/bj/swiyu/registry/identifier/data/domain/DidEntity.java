/*
 * SPDX-FileCopyrightText: 2025 Swiss Confederation
 *
 * SPDX-License-Identifier: MIT
 */

package ch.admin.bj.swiyu.registry.identifier.data.domain;

import jakarta.persistence.*;
import lombok.Getter;

/**
 * DID file belonging to a {@link DatastoreEntity}, identified by the datastore entry and the file type.
 * <p>
 * Keep this entity mapped to the {@code did_entity} table even though the read path queries
 * the table with native SQL: Hibernate's startup schema validation ({@code ddl-auto: validate})
 * only checks mapped entities, so keeping the mapping in the repository makes schema drift between
 * the Flyway migrations and the application fail fast at startup.
 */
@Getter
@Entity
@Table(name = "did_entity")
public class DidEntity {

    /**
     * Primary key of the DID file row.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * Datastore entry this DID file belongs to.
     */
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "base_id", referencedColumnName = "id")
    private DatastoreEntity base;

    /**
     * Kind of DID file, e.g. did:web or did:tdw; unique per datastore entry.
     */
    @Column(name = "file_type")
    @Enumerated(EnumType.STRING)
    private DidType fileType;

    /**
     * Serialized DID document served by the read endpoints.
     */
    @Column(name = "content")
    private String content;

    /**
     * External read URI of the DID document.
     */
    @Column(name = "read_uri")
    private String readUri;
}
