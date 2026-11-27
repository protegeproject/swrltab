package org.swrltab.ui;

import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class PackagedApplicationIT
{
  @Test public void distributionRunsRulesAndSavedQueriesWithoutTheMavenClasspath() throws Exception
  {
    Path directory = Path.of(System.getProperty("application.directory"));
    Path jar = directory.resolve(System.getProperty("application.jar"));
    assertTrue(Files.isRegularFile(jar));
    try (var files = Files.list(directory.resolve("lib"))) {
      var names = files.map(path -> path.getFileName().toString()).collect(java.util.stream.Collectors.toList());
      assertTrue(names.stream().anyMatch(name -> name.startsWith("owlapi-distribution-5.")));
      assertFalse(names.stream().anyMatch(name -> name.startsWith("owlapi-osgidistribution-")
        || name.startsWith("checker-1.") || name.startsWith("jdk8-")));
    }
    Path output = Path.of("target", "packaged-application.log").toAbsolutePath();
    String testClasses = Path.of(PackagedApplicationProbe.class.getProtectionDomain()
      .getCodeSource().getLocation().toURI()).toString();
    Process process = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
      "-Djava.awt.headless=true", "-cp", jar.toAbsolutePath() + java.io.File.pathSeparator + testClasses,
      PackagedApplicationProbe.class.getName()).redirectErrorStream(true).redirectOutput(output.toFile()).start();
    try {
      assertTrue("Packaged application timed out: " + output, process.waitFor(60, TimeUnit.SECONDS));
      assertEquals(Files.readString(output), 0, process.exitValue());
      assertTrue(Files.readString(output).contains("PACKAGED APPLICATION PASS"));
    } finally {
      process.destroyForcibly();
    }
  }
}
