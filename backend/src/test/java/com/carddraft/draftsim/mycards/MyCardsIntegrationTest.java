package com.carddraft.draftsim.mycards;

import java.util.UUID;

import com.carddraft.draftsim.mycards.repository.OwnedCardRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(MyCardsLocal.class)
@TestPropertySource("classpath:test-db.properties")
@Sql(scripts = "/mycards-fixture.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
class MyCardsIntegrationTest {

    private static final String FIRST = "10000000-0000-4000-8000-000000000001";
    private static final String SECOND = "10000000-0000-4000-8000-000000000002";
    private static final String COPY_ONE = "20000000-0000-4000-8000-000000000001";
    private static final String COPY_TWO = "20000000-0000-4000-8000-000000000002";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private OwnedCardRepository repository;

    @Test
    void anonymousRequestIsUnauthorized() throws Exception {
        mvc.perform(get("/mycards").accept(APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void anotherUsersPasswordDoesNotAuthenticate() throws Exception {
        mvc.perform(get("/mycards").with(httpBasic("test2", "password123")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void accountWithoutAHashCannotSignIn() throws Exception {
        mvc.perform(get("/mycards").with(httpBasic("nohash", "password123")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listsOnlyMyUnsoldCopiesWithCardDetails() throws Exception {
        mvc.perform(get("/mycards").with(httpBasic("test1", "password123")))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].ownerId", contains(FIRST, FIRST, FIRST)))
                .andExpect(jsonPath("$[*].name", contains("Shock", "Shock", "Fabled Passage")))
                .andExpect(jsonPath("$[0].cardId").value(11))
                .andExpect(jsonPath("$[0].imageUrl").value("https://example.com/shock.jpg"))
                .andExpect(jsonPath("$[0].rarity").value("common"))
                .andExpect(jsonPath("$[0].cardType").value("Instant"))
                .andExpect(jsonPath("$[0].sellValue").value(5))
                .andExpect(jsonPath("$[0].acquiredAt").value("2026-04-04T12:00:00Z"))
                .andExpect(jsonPath("$[2].imageUrl", nullValue()))
                .andExpect(jsonPath("$[0].passwordHash").doesNotExist());
    }

    @Test
    void twoCopiesOfTheSameCardCanBeIdentifiedSeparately() throws Exception {
        mvc.perform(get("/mycards").with(httpBasic("test1", "password123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].cardId", contains(11, 11, 12)))
                .andExpect(jsonPath("$[0].ownedCardId").value(COPY_ONE))
                .andExpect(jsonPath("$[1].ownedCardId").value(COPY_TWO));
    }

    @Test
    void switchingUsersDoesNotReuseThePreviousIdentity() throws Exception {
        mvc.perform(get("/mycards").with(httpBasic("test1", "password123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].ownerId", contains(FIRST, FIRST, FIRST)));

        mvc.perform(get("/mycards").with(httpBasic("test2", "otherPassword")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].ownerId").value(SECOND))
                .andExpect(jsonPath("$[0].name").value("Opt"));
    }

    @Test
    void queryParametersCannotSelectAnotherAccount() throws Exception {
        mvc.perform(get("/mycards").with(httpBasic("test2", "otherPassword"))
                        .param("username", "test1").param("userId", FIRST))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].ownerId", contains(SECOND)));
    }

    @Test
    void allCardsSoldReturnsEmptyArray() throws Exception {
        mvc.perform(get("/mycards").with(httpBasic("sold", "password123")))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void newUserReturnsEmptyArray() throws Exception {
        mvc.perform(get("/mycards").with(httpBasic("empty", "password123")))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void entityCanReadTheSameTableAsTheNativeQuery() {
        // A native projection can succeed even if a mapped @Column is misspelled.
        assertThat(repository.findById(UUID.fromString(COPY_ONE))).isPresent();
    }
}
