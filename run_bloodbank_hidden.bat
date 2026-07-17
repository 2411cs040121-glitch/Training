@echo off
cd "c:\Users\Sanjay Pabbu\OneDrive\Desktop\Training Project"
set JAVA_HOME=C:\Program Files\sts-5.2.0.RELEASE\plugins\org.eclipse.justj.openjdk.hotspot.jre.full.win32.x86_64_25.0.3.v20260502-0818\jre

:: Kill any existing java processes running on 8080 to prevent port collisions
taskkill /f /im java.exe >nul 2>&1

:: Start Spring Boot in the background
start /b .\maven\apache-maven-3.9.6\bin\mvn.cmd spring-boot:run > app_startup.log 2>&1

:: Wait 15 seconds for Spring Boot to start up (using ping instead of timeout to avoid redirection errors)
ping -n 15 127.0.0.1 > nul

:: Start localtunnel with a fixed subdomain so the link never changes
start /b npx localtunnel --port 8080 --subdomain bloodbanksanjay > tunnel.log 2>&1
