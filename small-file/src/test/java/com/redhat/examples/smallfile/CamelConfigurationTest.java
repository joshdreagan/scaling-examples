package com.redhat.examples.smallfile;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;

@QuarkusTest
@Execution(ExecutionMode.CONCURRENT)
class CamelConfigurationTest {

  private static final Path TARGET_DIR = Paths.get("./target/data");
  private static final Path DONE_DIR = Paths.get("./target/data/.done");

  @BeforeAll
  static void setUp() throws IOException {
  }

  @BeforeAll
  static void before() throws Exception {
    if (Files.notExists(TARGET_DIR)) {
      Files.createDirectories(TARGET_DIR);
    }
    for (int i = 0; i < 100; i++) {
      Files.writeString(TARGET_DIR.resolve(i + ".tle"), "Hello World");
    }
  }

  @AfterAll
  static void after() throws Exception {
    Files.walkFileTree(TARGET_DIR, new SimpleFileVisitor<Path>() {
      @Override
      public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
        Files.delete(file);
        return FileVisitResult.CONTINUE;
      }

      @Override
      public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
        Files.delete(dir);
        return FileVisitResult.CONTINUE;
      }
    });
  }

  @Test
  void testFilePoller() throws Exception {
    await().atMost(5, TimeUnit.SECONDS).until(() -> Files.exists(DONE_DIR) && Files.list(DONE_DIR).count() == 100);
  }
}