package at.ac.tuwien.fundify.bootstrap.e2e;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

/**
 * Guards the security information Swagger UI relies on: an OIDC scheme (so the Authorize dialog
 * offers the client credentials flow) and a global requirement (so the token is sent with every
 * call). Quarkus would otherwise pick the scheme type depending on extension order.
 */
@QuarkusTest
class OpenApiDocumentTest {

  @Test
  void openApiDocument_declaresOidcSecuritySchemeAndGlobalRequirement() {
    given()
        .queryParam("format", "json")
        .when()
        .get("/api/openapi")
        .then()
        .statusCode(200)
        .body("components.securitySchemes.SecurityScheme.type", equalTo("openIdConnect"))
        .body("components.securitySchemes.SecurityScheme.openIdConnectUrl",
            endsWith("/.well-known/openid-configuration"))
        .body("security[0]", hasKey("SecurityScheme"));
  }
}
