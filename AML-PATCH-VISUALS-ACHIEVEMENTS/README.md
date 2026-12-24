# Parche: Visuales + Logros + Recompensas

**Solo lo nuevo** (puntos 2 y 3). No es el plugin completo del punto 1.

## Contenido

| Carpeta | Qué es |
|---------|--------|
| `java/achievements/` | Logros + recompensas automáticas |
| `java/managers/` | BossBar, números de daño, partículas |
| `java/listeners/` | CombatListener + PlayerListener (enganchan visuales y logros) |
| `config-snippets/` | Trozos de `config.yml` para pegar |
| `wiring/` | Referencia de cómo enganchar en la clase principal y PluginConfig |

## Instalación rápida

1. Copia las carpetas `java/*` dentro de tu `src/main/java/com/aetherium/moblevels/`.
2. Pega los YAML de `config-snippets/` en tu `config.yml`.
3. Asegura el wiring en `AetheriumMobLevels.java` y `PluginConfig.java` (mira `wiring/MERGE.txt`).
4. Compila: `./gradlew clean build`

## Features

- BossBar de vida en combate
- Números de daño flotantes (TextDisplay)
- Colores de nivel custom
- Partículas por rango
- Logros por daño total / kills / elites / bosses
- Recompensas: XP, niveles de XP, comandos de consola, mensajes
