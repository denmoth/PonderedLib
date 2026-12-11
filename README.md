<p align="center"><img src="src/main/resources/pondered_lib.png" alt="Pondered Lib logo" width="200"></p>
<h1 align="center">Pondered Lib</h1>

A library for [Ponder](https://github.com/Creators-of-Create/Ponder) scenes with someone in them.

![A player dresses up, fights off two zombies and celebrates](media/fighting.webp)

The player you see is whoever is watching, skin, cape and all. They can walk, hold and wear things, mine, fight, block,
glide, sneak and cheer. Monsters can come along too.

![A player mines through a wall](media/mining.webp)

There are also things Ponder doesn't have by itself: items that really fall, lightning, pulses that run along wires and
pipes, and a brush to paint your own effects with.

![Lightning strikes a rod, energy runs to a lamp, water pours into a cauldron and items fly out of a chest](media/effects.webp)

All three scenes are in [src/example](src/example/java/com/denmoth/ponderedexample/ExampleScenes.java). To see them in the
game, run `./gradlew runClient` and hold <kbd>W</kbd> over an iron pickaxe, an iron sword or a lightning rod.

## Adding it to your mod

Minecraft 1.21.1, NeoForge.

```groovy
repositories {
    maven { url = 'https://raw.githubusercontent.com/denmoth/PonderedLib/maven' }
    maven { url = 'https://maven.createmod.net' } // Ponder
}

dependencies {
    implementation 'com.denmoth:pondered_lib:0.1.0'
    implementation 'net.createmod.ponder:ponder-neoforge:1.0.82+mc1.21.1'
}
```

And in `neoforge.mods.toml`:

```toml
[[dependencies.yourmod]]
modId = "pondered_lib"
type = "required"
versionRange = "[0.1.0,)"
ordering = "AFTER"
side = "CLIENT"
```

Your players will then need Pondered Lib next to your mod.

## Writing a scene

Start with a class of your own. It's the place for whatever your scenes keep repeating:

```java
class Kit extends SceneKit<Kit> {
    Kit(SceneBuilder s, SceneBuildingUtil u, String id, String title) {
        // your mod's id, then the size of the base plate and the scale
        super("yourmod", s, u, id, title, 5, 1);
    }
}
```

Then register a scene like any other Ponder storyboard:

```java
static void lever(SceneBuilder s, SceneBuildingUtil u) {
    Kit k = new Kit(s, u, "lever", "Pulling levers");
    k.place("minecraft:redstone_lamp", 2, 1, 2).place("minecraft:lever[face=floor]", 2, 1, 1);

    Actor player = Actor.player(k, 0, 1, 1.5, -90);
    k.key(2, 1, 1);
    player.walk(1, 1, 1.5).swing();
    k.toggle(new BlockPos(2, 1, 1)).swap("minecraft:redstone_lamp[lit=true]", 2, 1, 2);
    k.say("Pull it and there will be light");
    player.cheer();
}
```

Blocks are written the way `/setblock` takes them, and ids without a namespace are your mod's. The rest is in
[SceneKit](src/main/java/com/denmoth/ponderedlib/SceneKit.java) (blocks, texts, effects) and
[Actor](src/main/java/com/denmoth/ponderedlib/Actor.java) (players and monsters), one short method each.

## Settings

Not everyone wants to be in every scene, so players can ask to appear only where they are needed, or have Steve stand in. The setting is the same for all mods
made with the library, and each of them gets the Config button for it in the mod list on its own. Your part is to check
`Actor.everywhere()` before bringing in a player the scene could do without.

## Made with it

- [Immersive Engineering: Pondered](https://github.com/denmoth/IE-Pondered)

## License

[MIT](LICENSE)
