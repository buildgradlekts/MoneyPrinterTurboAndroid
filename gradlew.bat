@echo off
setlocal
set APP_HOME=%~dp0..
set JAR=%APP_HOME%\gradle\wrapper\gradle-wrapper.jar
java -classpath %JAR% org.gradle.wrapper.GradleWrapperMain %*
endlocal
