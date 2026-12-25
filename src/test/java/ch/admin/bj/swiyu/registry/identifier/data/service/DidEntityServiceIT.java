package ch.admin.bj.swiyu.registry.identifier.data.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ch.admin.bj.swiyu.registry.identifier.data.common.exception.ResourceNotFoundException;
import ch.admin.bj.swiyu.registry.identifier.data.common.exception.ResourceNotReadyException;
import ch.admin.bj.swiyu.registry.identifier.data.domain.DatastoreStatus;
import ch.admin.bj.swiyu.registry.identifier.data.domain.DidType;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest(properties = "spring.sql.init.mode=never")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(DidEntityService.class)
class DidEntityServiceIT {

    @Autowired
    private DidEntityService service;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void getDidWeb_entityWithoutDidRow_throwsNotReady() {
        // GIVEN
        var id = insertDatastoreEntity(DatastoreStatus.SETUP);

        // WHEN / THEN
        assertThatThrownBy(() -> service.getDidWeb(id)).isInstanceOf(ResourceNotReadyException.class);
    }

    @Test
    void getDidWeb_entityWithDidRow_returnsContent() {
        // GIVEN
        var id = insertDatastoreEntity(DatastoreStatus.ACTIVE);
        insertDidEntity(id, DidType.DID_WEB, "{\"json\":\"code\"}");

        // WHEN
        var result = service.getDidWeb(id);

        // THEN
        assertThat(result).isEqualTo("{\"json\":\"code\"}");
    }

    @Test
    void getDidWeb_didRowOfOtherType_throwsNotFound() {
        // GIVEN
        var id = insertDatastoreEntity(DatastoreStatus.ACTIVE);
        insertDidEntity(id, DidType.DID_TDW, "dummy_json_log");

        // WHEN / THEN
        assertThatThrownBy(() -> service.getDidWeb(id)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getDidWeb_unknownId_throwsNotFound() {
        // GIVEN
        var id = UUID.randomUUID();

        // WHEN / THEN
        assertThatThrownBy(() -> service.getDidWeb(id)).isInstanceOf(ResourceNotFoundException.class);
    }

    private UUID insertDatastoreEntity(DatastoreStatus status) {
        var id = UUID.randomUUID();
        jdbcTemplate.update("INSERT INTO datastore_entity (id, status) VALUES (?, ?)", id, status.name());
        return id;
    }

    private void insertDidEntity(UUID baseId, DidType fileType, String content) {
        jdbcTemplate.update(
            "INSERT INTO did_entity (base_id, file_type, content) VALUES (?, ?, ?)",
            baseId,
            fileType.name(),
            content
        );
    }
}
