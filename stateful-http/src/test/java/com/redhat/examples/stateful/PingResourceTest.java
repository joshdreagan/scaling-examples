package com.redhat.examples.stateful;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.net.InetAddress;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;

@QuarkusTest
class PingResourceTest {

  @Test
  void testPingEndpointNoAuth() throws Exception {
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

  @Test
  void testPingEndpointMultipleRequests() throws Exception {
    String ip = InetAddress.getLocalHost().getHostAddress();
    // @formatter:off
    given()
      .auth().preemptive().basic("gcostanza", "bosco")
      .when().get("/ping")
      .then()
        .log().all()
        .statusCode(200)
    ;

    given()
      .auth().preemptive().basic("gcostanza", "bosco")
      .when().get("/ping")
      .then()
        .log().all()
        .statusCode(200)
    ;
    // @formatter:on
  }
}