# Retro Commands for b1.7.3
 + it works on servers
 + it has an extensible API.
 + No dependencies required

## 0.8.0: this is now RetroAPI's command system
Commands moved into [RetroAPI](https://github.com/matthewperiut/RetroAPI). From 0.8.0 this mod is that
same command system (Brigadier, suggestions, selectors, server sync) on its own, for people who want
commands without the rest of RetroAPI.

 + **With RetroAPI installed, Retro Commands is not loaded.** RetroAPI provides the `retrocommands`
   mod id itself, so Fabric Loader picks RetroAPI and leaves this jar alone. Having both is harmless.
 + **Mods written against the old API keep working** with either one: `com.periut.retrocommands.api`
   (`Command`, `CommandRegistry`, `SummonRegistry`, `PosParse`) and `SharedCommandSource` are still
   there, and `isModLoaded("retrocommands")` is true under both.
 + `/gamemode`, `/fly`, `/noclip` and `/gamerule` drive RetroAPI systems and only exist with RetroAPI.
 + New commands should use `com.periut.retroapi.commands.api.CommandRegistrationCallback`.

Everything under `src/main/java` is copied from RetroAPI by `./sync-from-retroapi.sh <retroapi checkout>`;
`src/shim/java` holds the small stand-ins for the parts of RetroAPI that code only touches.

## Optional Dependencies
 + To change dimension with /tp, install STAPI (or use RetroAPI)

## Help
+ Use `/help` in-game

## API
Note: Please make Retro Commands optional!!

build.gradle
```gradle
repositories {
    exclusiveContent {
        forRepository {
            maven {
                name = "Modrinth"
                url = "https://api.modrinth.com/maven"
            }
        }
        filter {
            includeGroup "maven.modrinth"
        }
    }
}

dependencies {
    def retroCommandsJar = configurations.detachedConfiguration(
      dependencies.create("maven.modrinth:retrocommands:${project.properties['retrocommands_version']}")
    )
    retroCommandsJar.transitive = false
    modLocalRuntime files(zipTree(retroCommandsJar.singleFile).matching { include 'META-INF/jars/*.jar' }.files)
}
```
or build.gradle.kts if that's your tempo
```gradle
repositories {
    exclusiveContent {
         forRepository {
                 maven("https://api.modrinth.com/maven")
         }
         filter {
                 includeGroup("maven.modrinth")
         }
    }
}

dependencies {
        val retroCommandsJar = configurations.detachedConfiguration(
            dependencies.create("maven.modrinth:retrocommands:${project.properties["retrocommands_version"]}")
          ).apply { isTransitive = false }
          modLocalRuntime(files(zipTree(retroCommandsJar.singleFile).matching { include("META-INF/jars/*.jar") }.files))
    }
}
```

fabric.mod.json
```json
  "suggests": {
    "retrocommands": "*"
  },
```

in your mods initialization
```java
public static void init_of_some_sort()
{
    if (FabricLoader.getInstance().isModLoaded("retrocommands")){
        MyModsCommands.add();
    }
}
```

implement `com.periut.retrocommands.api.Command` and pass it to `CommandRegistry.add`  

register with `api.com.periut.retrocommands.CommandRegistry`  
`CommandRegistry.add(new Command())`  

new Command() replaced with your custom command.  

### Add your own summon command for your entities

Use `api.com.periut.retrocommands.SummonRegistry`  
SummonRegistry.add(...)  


Examples from `util.com.periut.retrocommands.VanillaMobs`
```java
SummonRegistry.add(Creeper.class, (world, pos, param) -> {
    Creeper creeper = new Creeper(world);

    if (param.length > 5)
        if (!param[5].isEmpty())
            if (param[5].charAt(0) != '0')
                ((EntityAccessor) creeper).getDataTracker().setInt(17, (byte) 1);

    return creeper;
}, "{charged (0 or 1)}");

SummonRegistry.add(Sheep.class, (world, pos, param) -> {
    int color = Integer.parseInt(param[5]);
    int has_wool = 1;
    if (param.length > 6)
        has_wool = Integer.parseInt(param[6]);
    Sheep sheep = new Sheep(world);
    sheep.setSheared(has_wool == 0);
    sheep.setColour(color);
    return sheep;
}, "{wool color meta} {has wool (0/1)} ");
```

# Configuration
**Cryonic Config** is required for this feature.  
__This file generates when using a command for the first time__  
To disable commands go to `{mc_dir}/config/retrocommands.json` and in the json under "disabledCommands", set the value to commands you want to disable separated by commas  
Examples:
```json
{
  "disabledCommands": "help,give,hat"
}
```
```json
{
  "disabledCommands": "hat"
}
```
