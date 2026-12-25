/*
 * SPDX-FileCopyrightText: 2025 Swiss Confederation
 *
 * SPDX-License-Identifier: MIT
 */

package ch.admin.bj.swiyu.registry.identifier.data.domain;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DidEntityRepository extends JpaRepository<DidEntity, Long> {
    @Query(
        value = """
        select b.status, d.id as did_entity_id, d.content
        from datastore_entity b
        left join did_entity d on d.base_id = b.id and d.file_type = :fileType
        where b.id = :datastoreEntityId
        """,
        nativeQuery = true
    )
    Optional<DidContentProjection> findDidContent(
        @Param("datastoreEntityId") UUID datastoreEntityId,
        @Param("fileType") String fileType
    );
}
