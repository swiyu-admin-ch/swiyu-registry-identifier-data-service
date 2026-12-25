/*
 * SPDX-FileCopyrightText: 2025 Swiss Confederation
 *
 * SPDX-License-Identifier: MIT
 */

package ch.admin.bj.swiyu.registry.identifier.data.service;

import ch.admin.bj.swiyu.registry.identifier.data.common.exception.ResourceNotFoundException;
import ch.admin.bj.swiyu.registry.identifier.data.common.exception.ResourceNotReadyException;
import ch.admin.bj.swiyu.registry.identifier.data.domain.DatastoreEntity;
import ch.admin.bj.swiyu.registry.identifier.data.domain.DatastoreStatus;
import ch.admin.bj.swiyu.registry.identifier.data.domain.DidEntityRepository;
import ch.admin.bj.swiyu.registry.identifier.data.domain.DidType;
import java.util.UUID;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class DidEntityService {

    private final DidEntityRepository didEntityRepository;

    /**
     * Returns the did:web document for the given datastore entry.
     * <p>
     * No {@code @Transactional} is needed here: the lookup is a single native read-only query,
     * there are no lazy associations to initialise and no multiple statements that would need
     * to run in one transaction or persistence context.
     */
    public String getDidWeb(UUID id) {
        return getDidContent(id, DidType.DID_WEB);
    }

    /**
     * Returns the did:tdw document for the given datastore entry.
     * <p>
     * No {@code @Transactional} is needed here: the lookup is a single native read-only query,
     * there are no lazy associations to initialise and no multiple statements that would need
     * to run in one transaction or persistence context.
     */
    public String getDidTdw(UUID id) {
        return getDidContent(id, DidType.DID_TDW);
    }

    private String getDidContent(UUID id, DidType fileType) {
        var didContentProjection = didEntityRepository
            .findDidContent(id, fileType.name())
            .orElseThrow(() -> new ResourceNotFoundException(id.toString(), DatastoreEntity.class));
        validateCanShow(didContentProjection.getStatus(), id);
        if (didContentProjection.getDidEntityId() == null) {
            throw new ResourceNotFoundException(id.toString(), DatastoreEntity.class);
        }
        return didContentProjection.getContent();
    }

    private static void validateCanShow(DatastoreStatus status, UUID id) throws ResourceNotReadyException {
        validateCanEdit(status, id);
        if (!(status != DatastoreStatus.SETUP && status != DatastoreStatus.DEACTIVATED)) {
            throw new ResourceNotReadyException(id.toString(), DatastoreEntity.class);
        }
    }

    private static void validateCanEdit(DatastoreStatus status, UUID id) throws ResourceNotReadyException {
        if (status == DatastoreStatus.DISABLED) throw new ResourceNotReadyException(
            id.toString(),
            DatastoreEntity.class
        );
    }
}
