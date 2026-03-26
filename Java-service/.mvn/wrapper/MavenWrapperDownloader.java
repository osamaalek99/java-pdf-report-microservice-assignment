/*
 * Copyright (c) 2019-present, Apache Software Foundation.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.util.Properties;

public class MavenWrapperDownloader {

  private static final String WRAPPER_PROPERTIES_PATH =
      ".mvn/wrapper/maven-wrapper.properties";
  private static final String WRAPPER_JAR_PATH =
      ".mvn/wrapper/maven-wrapper.jar";
  private static final String DEFAULT_WRAPPER_URL =
      "https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.3.2/maven-wrapper-3.3.2.jar";

  public static void main(String[] args) {
    System.out.println("- Downloading Maven Wrapper ...");
    File baseDirectory = new File(args.length > 0 ? args[0] : ".");

    File propertiesFile = new File(baseDirectory, WRAPPER_PROPERTIES_PATH);
    if (!propertiesFile.isFile()) {
      System.err.println("Missing " + WRAPPER_PROPERTIES_PATH);
      System.exit(1);
    }

    Properties properties = new Properties();
    try (InputStream in = new FileInputStream(propertiesFile)) {
      properties.load(in);
    } catch (IOException e) {
      System.err.println("Failed to read " + WRAPPER_PROPERTIES_PATH);
      e.printStackTrace();
      System.exit(1);
    }

    String wrapperUrl = properties.getProperty("wrapperUrl", DEFAULT_WRAPPER_URL);
    File wrapperJarFile = new File(baseDirectory, WRAPPER_JAR_PATH);
    if (!wrapperJarFile.getParentFile().exists() && !wrapperJarFile.getParentFile().mkdirs()) {
      System.err.println("Failed to create wrapper directory: " + wrapperJarFile.getParent());
      System.exit(1);
    }

    try {
      downloadFileFromURL(wrapperUrl, wrapperJarFile);
      System.out.println("Maven Wrapper downloaded to " + wrapperJarFile.getAbsolutePath());
    } catch (Exception e) {
      System.err.println("Failed to download Maven Wrapper from " + wrapperUrl);
      e.printStackTrace();
      System.exit(1);
    }
  }

  private static void downloadFileFromURL(String sourceUrl, File destination) throws Exception {
    URL website = new URL(sourceUrl);
    ReadableByteChannel rbc = Channels.newChannel(website.openStream());
    try (FileOutputStream fos = new FileOutputStream(destination)) {
      fos.getChannel().transferFrom(rbc, 0, Long.MAX_VALUE);
    }
  }
}

