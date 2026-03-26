@ECHO OFF
SETLOCAL

SET "BASE_DIR=%~dp0"
SET "MAVEN_PROJECTBASEDIR=%BASE_DIR%"

SET "WRAPPER_DIR=%BASE_DIR%\.mvn\wrapper"
SET "WRAPPER_JAR=%WRAPPER_DIR%\maven-wrapper.jar"
SET "WRAPPER_PROPERTIES=%WRAPPER_DIR%\maven-wrapper.properties"
SET "DOWNLOADER_SRC=%WRAPPER_DIR%\MavenWrapperDownloader.java"

IF NOT EXIST "%WRAPPER_PROPERTIES%" (
  ECHO Missing %WRAPPER_PROPERTIES%
  EXIT /B 1
)

IF NOT EXIST "%WRAPPER_JAR%" (
  ECHO Maven Wrapper jar not found, downloading...
  IF NOT EXIST "%DOWNLOADER_SRC%" (
    ECHO Missing %DOWNLOADER_SRC%
    EXIT /B 1
  )
  javac "%DOWNLOADER_SRC%"
  java -cp "%WRAPPER_DIR%" MavenWrapperDownloader "%BASE_DIR%"
)

java -Dmaven.multiModuleProjectDirectory="%MAVEN_PROJECTBASEDIR%" -classpath "%WRAPPER_JAR%" org.apache.maven.wrapper.MavenWrapperMain %*
