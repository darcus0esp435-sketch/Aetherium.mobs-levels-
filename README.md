# AETHERIUM-MOB-LEVELS

Sistema independiente de **niveles**, **estadísticas** y **rangos** para mobs de Minecraft.

- **Minecraft**: 1.21.4  
- **API**: Paper  
- **Java**: 21  

Diseñado para integrarse posteriormente con **AETHERIUM Solo Leveling**.  
Este plugin **no** implementa drops de gemas ni recompensas de loot; solo proporciona nivel, rango y estadísticas del mob.

---

## Características

- Sistema de niveles **híbrido** por especie (rango configurable o nivel fijo)
- Rangos: `NORMAL`, `ELITE`, `CHAMPION`, `BOSS`, `WORLD_BOSS`
- Escalado configurable de vida, daño, defensa, velocidad y XP
- Persistencia con `PersistentDataContainer` (sobrevive a chunk unload/reload y reinicios)
- Visualización de nombre configurable
- API pública lista para AETHERIUM Solo Leveling
- Eventos públicos (`MobLevelAssignEvent`, `MobStatsApplyEvent`)
- Comandos administrativos
- Completamente configurable desde `config.yml`

---

## Instalación

1. Compila el proyecto o descarga el JAR de Actions.
2. Coloca `AETHERIUM-MOB-LEVELS-1.0.0.jar` en la carpeta `plugins/` de tu servidor Paper 1.21.4.
3. Reinicia el servidor.
4. Edita `plugins/AETHERIUM-MOB-LEVELS/config.yml` según tus necesidades.
5. Usa `/aml reload` para aplicar cambios.

---

## Comandos

| Comando | Descripción | Permiso |
|---------|-------------|---------|
| `/aml reload` | Recarga la configuración | `aetherium.moblevels.admin` |
| `/aml check` / `/aml info` | Muestra nivel y rango del mob en la mira | `aetherium.moblevels.check` |
| `/aml setlevel <n>` | Establece el nivel del mob en la mira | `aetherium.moblevels.admin` |
| `/aml setrank <rank>` | Establece el rango del mob en la mira | `aetherium.moblevels.admin` |

---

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

### Eventos

- `MobLevelAssignEvent` — se dispara antes de asignar nivel/rango (cancellable, permite modificar valores).
- `MobStatsApplyEvent` — informativo, después de aplicar estadísticas.

---

## Compilación

```bash
./gradlew build
```

El JAR se genera en `build/libs/AETHERIUM-MOB-LEVELS-1.0.0.jar`.

Requisitos:
- JDK 21
- Conexión a internet (para descargar Paper API)

---

## Estructura del proyecto

```
src/main/java/com/aetherium/moblevels/
├── AetheriumMobLevels.java          # Main
├── api/
│   ├── MobLevelAPI.java             # API pública
│   └── events/
│       ├── MobLevelAssignEvent.java
│       └── MobStatsApplyEvent.java
├── commands/
│   └── AMLCommand.java
├── config/
│   ├── PluginConfig.java
│   ├── RankConfig.java
│   └── SpeciesConfig.java
├── data/
│   ├── MobProfile.java
│   └── MobRank.java
├── listeners/
│   └── EntityListener.java
├── managers/
│   ├── LevelManager.java
│   └── StatManager.java
└── util/
    └── Keys.java
```

---

## Integración con AETHERIUM Solo Leveling

Este plugin expone únicamente información del mob (nivel, rango, multiplicadores de XP y stats).  
**No implementa drops ni probabilidades de gemas.**  

El plugin Solo Leveling debe escuchar los eventos o consultar la API para decidir recompensas.

Repositorio relacionado: [AETHERIUM-solo-leveling](https://github.com/darcus0esp435-sketch/AETHERIUM-solo-leveling)

---

## Licencia

Proyecto privado / AETHERIUM. Todos los derechos reservados.
