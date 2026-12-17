package at.ac.tuwien.fundify.bootstrap.e2e;


import static at.ac.tuwien.fundify.adapters.in.rest.constants.FundingEntityMethodPath.BY_ID;
import static at.ac.tuwien.fundify.adapters.in.rest.constants.FundingEntityMethodPath.PATH_PARAM_ID;
import static io.restassured.RestAssured.given;

import at.ac.tuwien.fundify.adapters.in.rest.dto.TranslatedTextWebModel;
import at.ac.tuwien.fundify.adapters.in.rest.dto.UniversityCreateWebModel;
import at.ac.tuwien.fundify.adapters.in.rest.dto.UniversityWebModel;
import at.ac.tuwien.fundify.adapters.in.rest.dto.enums.ELanguageWebModel;
import at.ac.tuwien.fundify.adapters.in.rest.dto.enums.ETranslationWebModel;
import at.ac.tuwien.fundify.adapters.in.rest.resources.UniversityResource;
import at.ac.tuwien.fundify.adapters.out.persistence.mongo.annotating.UniversityMongoEntity;
import at.ac.tuwien.fundify.bootstrap.utils.users.WithAdminUser;
import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;
import java.util.List;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.hamcrest.Matchers;

@QuarkusTest
@TestHTTPEndpoint(UniversityResource.class)
@TestSecurity(authorizationEnabled = false)
class UniversityTest {

    @BeforeEach
    void setUp() {
        UniversityMongoEntity.deleteAll();
    }

    @Test
    void whenListUniversities_thenReturnsUniversitiesList() {
        // Setup data
        UniversityMongoEntity university1 = new UniversityMongoEntity();
        university1.acronym = "University A";
        university1.persist();

        UniversityMongoEntity university2 = new UniversityMongoEntity();
        university2.acronym = "University B";
        university2.persist();

        // Test listing universities
        List<UniversityWebModel> universities = given()
                .when()
                .get()
                .then()
                .statusCode(200)
                .extract()
                .body().jsonPath().getList(".", UniversityWebModel.class);

        Assertions.assertEquals(2, universities.size());
        Assertions.assertTrue(universities.stream().anyMatch(u -> u.acronym().equals("University A")));
        Assertions.assertTrue(universities.stream().anyMatch(u -> u.acronym().equals("University B")));
    }

    @Test
    void givenUniversityId_whenGetUniversity_thenReturnsUniversityDetails() {
        // Setup data
        UniversityMongoEntity university = new UniversityMongoEntity();
        university.acronym = "University C";
        university.persist();
        String universityId = university.id.toHexString();

        // Test getting specific university details
        UniversityWebModel responseUniversity = given()
                .pathParam(PATH_PARAM_ID, universityId)
                .when()
                .get(BY_ID)
                .then()
                .statusCode(200)
                .extract()
                .as(UniversityWebModel.class);

        Assertions.assertNotNull(responseUniversity);
        Assertions.assertEquals("University C", responseUniversity.acronym());
    }

    @Test
    void givenInvalidUniversityId_whenGetUniversity_thenReturnsNotFound() {
        final String invalidId = new ObjectId().toHexString();

        // Test getting university with invalid ID
        given()
                .pathParam(PATH_PARAM_ID, invalidId)
                .when()
                .get(BY_ID)
                .then()
                .statusCode(404);
    }

    @Test
    @WithAdminUser
    void givenInvalidRisId_whenAddUniversity_thenReturnsBadRequest() {
        given()
                .contentType(ContentType.JSON)
                .body(generateUniversityCreateWebModel("JKU"))
                .when()
                .post()
                .then()
                .statusCode(400)
                .body("code", Matchers.equalTo("INVALID_RIS_ID"));

        Assertions.assertEquals(0, UniversityMongoEntity.count());
    }

    @Test
    @WithAdminUser
    void givenBlankRisId_whenAddUniversity_thenCreatesUniversityWithoutRisId() {
        UniversityWebModel response = given()
                .contentType(ContentType.JSON)
                .body(generateUniversityCreateWebModel(" "))
                .when()
                .post()
                .then()
                .statusCode(200)
                .extract()
                .as(UniversityWebModel.class);

        Assertions.assertNotNull(response.id());
        Assertions.assertNull(response.risId());
    }

    @Test
    @WithAdminUser
    void givenValidRisId_whenAddUniversity_thenCreatesUniversityWithRisId() {
        UniversityWebModel response = given()
                .contentType(ContentType.JSON)
                .body(generateUniversityCreateWebModel("ris:UE:orgunit:9999"))
                .when()
                .post()
                .then()
                .statusCode(200)
                .extract()
                .as(UniversityWebModel.class);

        Assertions.assertEquals("ris:UE:orgunit:9999", response.risId());
    }

    private UniversityCreateWebModel generateUniversityCreateWebModel(String risId) {
        return new UniversityCreateWebModel(
                risId,
                List.of(new TranslatedTextWebModel("Johannes Kepler Universität Linz",
                        ELanguageWebModel.GERMAN, ETranslationWebModel.ORIGINAL)),
                "JKU",
                null,
                "https://www.jku.at",
                null,
                null,
                null,
                null
        );
    }
}
