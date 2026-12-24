# AETHERIUM-MOB-LEVELS

Sistema independiente de **niveles**, **estadísticas**, **rangos**, **efectos visuales**, **logros** y **recompensas** para mobs de Minecraft.

- **Versión**: 1.1.0
- **Minecraft**: 1.21.4
- **API**: Paper
- **Java**: 21

Diseñado para integrarse con **AETHERIUM Solo Leveling**. Este plugin proporciona nivel, rango y estadísticas del mob; no implementa drops ni probabilidades de gemas.

## Características

- Niveles configurables por especie y niveles fijos opcionales.
- Rangos: NORMAL, ELITE, CHAMPION, BOSS y WORLD_BOSS.
- Escalado de vida, daño, defensa, velocidad y XP.
- Persistencia de nivel/rango en PersistentDataContainer.
- Nombres y colores de nivel configurables.
- BossBar de vida para mobs de rangos configurados.
- Indicadores flotantes de daño y daño crítico.
- Partículas ambientales para rangos altos.
- Logros por daño total, golpe individual, daño por rango y eliminaciones.
- Recompensas automáticas de experiencia, niveles de experiencia, mensajes y comandos.
- Datos de logros guardados por jugador.
- API pública y eventos para integraciones externas.

## Instalación

1. Descarga el artefacto **AETHERIUM-MOB-LEVELS-1.1.0** desde GitHub Actions.
2. Coloca el archivo AETHERIUM-MOB-LEVELS-1.1.0.jar en la carpeta plugins/ de Paper 1.21.4.
3. Reinicia el servidor.
4. Ajusta plugins/AETHERIUM-MOB-LEVELS/config.yml.
5. Usa /aml reload para recargar la configuración.

## Comandos

| Comando | Descripción | Permiso |
|---|---|---|
| /aml reload | Recarga la configuración | aetherium.moblevels.admin |
| /aml check / /aml info | Muestra nivel y rango del mob en la mira | aetherium.moblevels.check |
| /aml setlevel <n> | Establece el nivel del mob en la mira | aetherium.moblevels.admin |
| /aml setrank <rank> | Establece el rango del mob en la mira | aetherium.moblevels.admin |

## Configuración

Los efectos visuales y los logros se configuran desde config.yml. Las recompensas de cada logro admiten comandos de consola, comandos del jugador, mensajes, experiencia y niveles de experiencia. Revisa el archivo de configuración generado por el plugin antes de activar recompensas que ejecuten comandos.

## API para otros plugins

```java
import com.aetherium.moblevels.api.MobLevelAPI;
import com.aetherium.moblevels.data.MobProfile;
import com.aetherium.moblevels.data.MobRank;

MobLevelAPI api = MobLevelAPI.get();
if (api != null && api.hasLevel(entity)) {
    int level = api.getLevel(entity);
    MobRank rank = api.getRank(entity);
    MobProfile profile = api.getProfile(entity);
    double xpMult = api.getXpMultiplier(entity);
    boolean boss = api.isBoss(entity);
}
```

Eventos:
- MobLevelAssignEvent: antes de asignar nivel/rango; permite cancelar o modificar valores.
- MobStatsApplyEvent: después de aplicar estadísticas.

## Compilación

```bash
./gradlew clean test build
```

El JAR se genera en build/libs/AETHERIUM-MOB-LEVELS-1.1.0.jar.

Requisitos: JDK 21 y conexión a internet para descargar Paper API.

## Integración con AETHERIUM Solo Leveling

Este plugin no implementa drops ni recompensas de gemas. AETHERIUM Solo Leveling debe consultar la API o escuchar los eventos para decidir recompensas.

Repositorio relacionado: https://github.com/darcus0esp435-sketch/AETHERIUM-solo-leveling

## Licencia

Proyecto privado / AETHERIUM. Todos los derechos reservados.
