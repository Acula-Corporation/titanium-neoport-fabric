# Titanium and NeoPort for Fabric 1.21.1

Source code of the two LGPL libraries inside `industrialforegoing-fabric-1.21.1-3.6.40.jar`, an unofficial Fabric port of Industrial Foregoing.

| Folder | What it is | Licence |
| --- | --- | --- |
| `titanium` | Titanium 4.0.57, changed to run on Fabric. Original: https://github.com/InnovativeOnlineIndustries/Titanium | LGPL-3.0, © Hrznstudio and contributors |
| `neoport` | NeoPort 1.0.0, the part of the NeoForge API that the mod and Titanium need, on top of Fabric API. Partly derived from NeoForge: https://github.com/neoforged/NeoForge | LGPL-2.1 |

The licence texts are in each folder.

## Building

Needs Java 21.

```
./gradlew build
```

The Titanium jar is in `titanium/build/libs` and has NeoPort inside. To use a changed version in the mod, replace `META-INF/jars/titanium-fabric-1.21.1-4.0.57.jar` in the mod's jar with it.
