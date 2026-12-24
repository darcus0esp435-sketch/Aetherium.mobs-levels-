# Prompt para ChatGPT / Claude / Grok

Copia y pega esto en ChatGPT para que revise el repo y cree/ajuste el GitHub Action.

---

## PROMPT

```
Repositorio: https://github.com/darcus0esp435-sketch/Aetherium.mobs-levels-

Es un plugin de Minecraft Paper 1.21.4 llamado AETHERIUM-MOB-LEVELS, Java 21, Gradle (Kotlin DSL).

Objetivo:
1) Revisa la estructura del proyecto (build.gradle.kts, settings.gradle.kts, gradle.properties, src/, plugin.yml, config.yml).
2) Crea o corrige el archivo .github/workflows/build.yml para:
   - Trigger en push a main/master y workflow_dispatch
   - JDK 21 (Temurin)
   - Ejecutar ./gradlew clean build --no-daemon
   - Subir el JAR de build/libs/AETHERIUM-MOB-LEVELS-*.jar como artifact
3) Si el repo solo tiene un ZIP, indica cómo descomprimir el proyecto en la raíz del repo (no dejar el código solo dentro del zip).
4) No cambies la lógica del plugin; solo CI/build.
5) Devuélveme el YAML completo del workflow listo para pegar en .github/workflows/build.yml

Dependencias esperadas:
- compileOnly: io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT
- tests: JUnit 5

El artifact final debe llamarse algo como AETHERIUM-MOB-LEVELS-1.0.0.jar
```

---

## Qué debe existir en el repo (raíz)

```
.github/workflows/build.yml
build.gradle.kts
settings.gradle.kts
gradle.properties
gradlew
gradlew.bat
gradle/wrapper/...
src/main/java/...
src/main/resources/plugin.yml
src/main/resources/config.yml
src/test/java/...
README.md
```

**Importante:** el código debe estar en la raíz del repo, no solo como `AETHERIUM-MOB-LEVELS.zip`.
