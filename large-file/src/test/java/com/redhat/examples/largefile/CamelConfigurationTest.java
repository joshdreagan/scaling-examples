package com.redhat.examples.largefile;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;

@QuarkusTest
class CamelConfigurationTest {

  private static final Path SOURCE = Paths.get("./src/test/data/test.zip");
  private static final Path TARGET = Paths.get("./target/data/test.zip");
  private static final Path DONE = Paths.get("./target/data/.done/test.zip");

  @BeforeEach
  void beforeEach() throws Exception {
    Files.deleteIfExists(DONE);
    Files.deleteIfExists(DONE);
  }

  @Test
  void testZipFile() throws Exception {
    if (!Files.exists(TARGET)) {
      Files.copy(SOURCE, TARGET);
    }
    await().atMost(5, TimeUnit.SECONDS).until(() -> Files.exists(DONE));
  }
}