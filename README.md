# GitHub Proxy Application

A lightweight Spring Boot application serving as a proxy to retrieve specific, non-forked repository details for any given GitHub user.

Built strictly according to the provided assignment guidelines, utilizing Java 25, Spring Boot 4, and an un-nested, single-package architecture structure focusing on correct visibility modifiers.

## Features
- Lists all GitHub repositories for a given user that **are not forks**.
- Maps information into a clean structure containing: Repository Name, Owner Login, and a list of all branches with their respective latest commit SHA.
- Provides specialized error handling: returns a clear `404 Not Found` JSON format when looking up a non-existing GitHub user.
- Complies with architectural restrictions: No Webflux (uses modern `RestClient`), no pagination handling, no security layer, and no external layers (flat architecture package layout).

## Tech Stack
- **Java**: 25
- **Framework**: Spring Boot 4 (Web Starter - Tomcat-based synchronous stack)
- **Build Tool**: Gradle (Kotlin DSL - `build.gradle.kts`)
- **Testing**: WireMock (for full integration, mock-free downstream emulation)

## API Specification

### 1. Get User Repositories (Excluding Forks)
**Request:**
```http
GET /api/v1/github/users/octocat/repos
Accept: application/json
