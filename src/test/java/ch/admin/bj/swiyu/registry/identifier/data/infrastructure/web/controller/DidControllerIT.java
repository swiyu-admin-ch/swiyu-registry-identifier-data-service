package ch.admin.bj.swiyu.registry.identifier.data.infrastructure.web.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ch.admin.bj.swiyu.registry.identifier.data.domain.DatastoreStatus;
import ch.admin.bj.swiyu.registry.identifier.data.domain.DidType;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@ActiveProfiles("test")
@AutoConfigureMockMvc
class DidControllerIT {

    private static final String ENTRY_DID_URL = "/api/v1/did/";

    private static final String SETUP_ID = "00000000-0000-0000-0000-000000000000";
    private static final String DISABLED_ID = "00000000-0000-0000-0000-000000000004";
    private static final String DEACTIVATED_ID = "00000000-0000-0000-0000-000000000005";

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbcClient;

    @BeforeEach
    void setUp() {
        insertDatastoreEntity(SETUP_ID, DatastoreStatus.SETUP);
        insertDatastoreEntity(DISABLED_ID, DatastoreStatus.DISABLED);
        insertDatastoreEntity(DEACTIVATED_ID, DatastoreStatus.DEACTIVATED);
    }

    @Test
    void testCheckDid_invalidId_response() throws Exception {
        // GIVEN
        var url = ENTRY_DID_URL + "unknown/did.json";

        // WHEN
        var result = mvc.perform(get(url));

        // THEN
        result.andExpect(status().is4xxClientError());
    }

    @Test
    void testCheckDid_unknownId_response() throws Exception {
        // GIVEN
        var url = ENTRY_DID_URL + UUID.randomUUID() + "/did.json";

        // WHEN
        var result = mvc.perform(get(url));

        // THEN
        result.andExpect(status().isNotFound());
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(
        strings = {
            ENTRY_DID_URL + SETUP_ID + "/did.json", // setup web
            ENTRY_DID_URL + SETUP_ID + "/did.jsonl", // setup tdw
            ENTRY_DID_URL + DISABLED_ID + "/did.json", // disabled
            ENTRY_DID_URL + DEACTIVATED_ID + "/did.json", // deactivated
        }
    )
    void testCheckDid_statusIsTooEarly_response(String url) throws Exception {
        // WHEN
        var result = mvc.perform(get(url));

        // THEN
        result.andExpect(status().isTooEarly());
    }

    @Test
    void testCheckDid_validDidTdw_response() throws Exception {
        // GIVEN
        var id = insertDatastoreEntity(DatastoreStatus.ACTIVE);
        insertDidEntity(id, DidType.DID_TDW, "dummy_json_log");

        // WHEN
        var webResult = mvc.perform(get(ENTRY_DID_URL + id + "/did.json"));

        // THEN
        webResult.andExpect(status().isNotFound());

        // WHEN
        var tdwResult = mvc.perform(get(ENTRY_DID_URL + id + "/did.jsonl"));

        // THEN
        tdwResult
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/jsonl+json"))
            .andExpect(content().string("dummy_json_log"));
    }

    @Test
    void testCheckDid_validDidWeb_response() throws Exception {
        // GIVEN
        var id = insertDatastoreEntity(DatastoreStatus.ACTIVE);
        insertDidEntity(id, DidType.DID_WEB, "{\"json\":\"code\"}");

        // WHEN
        var webResult = mvc.perform(get(ENTRY_DID_URL + id + "/did.json"));

        // THEN
        webResult
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/json"))
            .andExpect(content().string("{\"json\":\"code\"}"));

        // WHEN
        var tdwResult = mvc.perform(get(ENTRY_DID_URL + id + "/did.jsonl"));

        // THEN
        tdwResult.andExpect(status().isNotFound());
    }

    @Test
    void testCheckDid_validDidWebAndDidTdw_response() throws Exception {
        // GIVEN
        var id = insertDatastoreEntity(DatastoreStatus.ACTIVE);
        insertDidEntity(id, DidType.DID_WEB, "{\"json\":\"code\"}");
        insertDidEntity(id, DidType.DID_TDW, "dummy_json_log");

        // WHEN
        var webResult = mvc.perform(get(ENTRY_DID_URL + id + "/did.json"));

        // THEN
        webResult
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/json"))
            .andExpect(content().string("{\"json\":\"code\"}"));

        // WHEN
        var tdwResult = mvc.perform(get(ENTRY_DID_URL + id + "/did.jsonl"));

        // THEN
        tdwResult
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/jsonl+json"))
            .andExpect(content().string("dummy_json_log"));
    }

    private UUID insertDatastoreEntity(DatastoreStatus status) {
        var id = UUID.randomUUID();
        insertDatastoreEntity(id, status);
        return id;
    }

    private void insertDatastoreEntity(String datastoreEntityId, DatastoreStatus status) {
        deleteDatastoreEntity(datastoreEntityId);
        insertDatastoreEntity(UUID.fromString(datastoreEntityId), status);
    }

    private void deleteDatastoreEntity(String id) {
        var uuid = UUID.fromString(id);
        jdbcClient.sql("DELETE FROM did_entity WHERE base_id = :id").param("id", uuid).update();
        jdbcClient.sql("DELETE FROM datastore_entity WHERE id = :id").param("id", uuid).update();
    }

    private void insertDatastoreEntity(UUID id, DatastoreStatus status) {
        jdbcClient
            .sql("INSERT INTO datastore_entity (id, status) VALUES (:id, :status)")
            .param("id", id)
            .param("status", status.name())
            .update();
    }

    private void insertDidEntity(UUID baseId, DidType fileType, String content) {
        jdbcClient
            .sql("INSERT INTO did_entity (base_id, file_type, content) VALUES (:baseId, :fileType, :content)")
            .param("baseId", baseId)
            .param("fileType", fileType.name())
            .param("content", content)
            .update();
    }
}
