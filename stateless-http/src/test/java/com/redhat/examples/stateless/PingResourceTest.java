package com.redhat.examples.stateless;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.net.InetAddress;

import static io.restassured.RestAssured.given;

@QuarkusTest
class PingResourceTest {

  @Test
  void testPingEndpoint() throws Exception {
    String ip = InetAddress.getLocalHost().getHostAddress();
    // @formatter:off
    given()
      .when().get("/ping")
      .then()
        .log().all()
        .statusCode(200)
    ;
    // @formatter:on
  }
}